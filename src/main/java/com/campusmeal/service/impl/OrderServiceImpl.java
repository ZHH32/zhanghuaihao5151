package com.campusmeal.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campusmeal.common.CacheConstants;
import com.campusmeal.common.LoginUser;
import com.campusmeal.common.PageVO;
import com.campusmeal.exception.BusinessException;
import com.campusmeal.mapper.OrderItemMapper;
import com.campusmeal.mapper.OrderMapper;
import com.campusmeal.mapper.ProductMapper;
import com.campusmeal.mapper.ReviewMapper;
import com.campusmeal.model.Order;
import com.campusmeal.model.OrderItem;
import com.campusmeal.model.Product;
import com.campusmeal.model.Review;
import com.campusmeal.model.dto.OrderDTO;
import com.campusmeal.model.dto.OrderItemDTO;
import com.campusmeal.model.vo.IdStatusVO;
import com.campusmeal.model.vo.OrderItemVO;
import com.campusmeal.model.vo.OrderVO;
import com.campusmeal.service.OrderService;
import com.campusmeal.util.RedisUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.function.Function;
import java.util.stream.Collectors;

/** 订单业务：顾客下单/查看/确认取餐，商家接单。订单不缓存（写多且实时） */
@Slf4j
@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private OrderItemMapper orderItemMapper;

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private ReviewMapper reviewMapper;

    @Autowired
    private RedisUtil redisUtil;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public IdStatusVO create(LoginUser loginUser, OrderDTO dto) {
        // 校验每个菜品：必须存在且上架；记录价格快照并检查库存
        BigDecimal total = BigDecimal.ZERO;
        List<OrderItem> items = new ArrayList<>();
        for (OrderItemDTO itemDTO : dto.getItems()) {
            Product product = productMapper.selectById(itemDTO.getProductId());
            if (product == null || !"ON".equals(product.getStatus())) {
                throw new BusinessException(400, "菜品「" + itemDTO.getProductId() + "」不存在或已下架");
            }
            if (product.getStock() < itemDTO.getQuantity()) {
                throw new BusinessException(400, "菜品「" + product.getName() + "」库存不足");
            }
            // 扣库存；下单成功后菜品缓存会失效，前端看到的库存是最新的
            product.setStock(product.getStock() - itemDTO.getQuantity());
            productMapper.updateById(product);

            OrderItem item = new OrderItem();
            item.setProductId(product.getId());
            item.setProductName(product.getName());
            item.setPrice(product.getPrice());
            item.setQuantity(itemDTO.getQuantity());
            items.add(item);
            total = total.add(product.getPrice()
                    .multiply(BigDecimal.valueOf(itemDTO.getQuantity())));
        }

        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setUserId(loginUser.getId());
        order.setTotalPrice(total);
        order.setEatType(dto.getEatType());
        order.setRemark(dto.getRemark());
        order.setStatus("PENDING");
        order.setCreateTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        orderMapper.insert(order);

        for (OrderItem item : items) {
            item.setOrderId(order.getId());
            orderItemMapper.insert(item);
        }

        // 库存变了，菜品列表/详情缓存里存着旧库存，全部失效
        evictProductCaches();
        log.info("订单提交成功：orderId={}, orderNo={}, userId={}, 份数={}, 总价={}",
                order.getId(), order.getOrderNo(), loginUser.getId(),
                items.stream().mapToInt(OrderItem::getQuantity).sum(), total);
        return new IdStatusVO(order.getId(), order.getStatus());
    }

    @Override
    public PageVO<OrderVO> myList(Long userId, long page, long size) {
        Page<Order> orderPage = orderMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<Order>()
                        .eq(Order::getUserId, userId)
                        .orderByDesc(Order::getCreateTime));
        List<OrderVO> records = orderPage.getRecords().stream()
                .map(this::toVO)
                .toList();
        PageVO<OrderVO> vo = new PageVO<>(records, orderPage.getTotal(), orderPage.getSize(),
                orderPage.getCurrent(), orderPage.getPages());
        // 注意：records 数量与分页对象一致；再把 total 等字段补齐
        vo.setTotal(orderPage.getTotal());
        return vo;
    }

    @Override
    public void confirm(LoginUser loginUser, Long id) {
        Order order = requireOrder(id);
        // 只能确认自己的订单
        if (!Objects.equals(order.getUserId(), loginUser.getId())) {
            throw new BusinessException(403, "只能操作自己的订单");
        }
        if (!"ACCEPTED".equals(order.getStatus())) {
            throw new BusinessException(400, "当前状态不可确认取餐");
        }
        order.setStatus("DONE");
        order.setUpdateTime(LocalDateTime.now());
        orderMapper.updateById(order);
        log.info("订单确认取餐：orderId={}, userId={}", id, loginUser.getId());
    }

    @Override
    public PageVO<OrderVO> adminList(String status, long page, long size) {
        Page<Order> orderPage = orderMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<Order>()
                        .eq(StringUtils.hasText(status), Order::getStatus, status)
                        .orderByDesc(Order::getCreateTime));
        List<OrderVO> records = orderPage.getRecords().stream()
                .map(this::toVO)
                .toList();
        return new PageVO<>(records, orderPage.getTotal(), orderPage.getSize(),
                orderPage.getCurrent(), orderPage.getPages());
    }

    @Override
    public void accept(Long id) {
        Order order = requireOrder(id);
        if (!"PENDING".equals(order.getStatus())) {
            throw new BusinessException(400, "只有待接单的订单可以接单");
        }
        order.setStatus("ACCEPTED");
        order.setUpdateTime(LocalDateTime.now());
        orderMapper.updateById(order);
        log.info("订单接单成功：orderId={}, 商家操作", id);
    }

    // ---------- 私有方法 ----------

    private Order requireOrder(Long id) {
        Order order = orderMapper.selectById(id);
        if (order == null) {
            throw new BusinessException(404, "订单不存在");
        }
        return order;
    }

    private OrderVO toVO(Order order) {
        List<OrderItem> items = orderItemMapper.selectList(new LambdaQueryWrapper<OrderItem>()
                .eq(OrderItem::getOrderId, order.getId()));
        List<OrderItemVO> itemVOs = items.stream()
                .map(i -> new OrderItemVO(i.getProductId(), i.getProductName(), i.getPrice(), i.getQuantity()))
                .toList();
        Long reviewed = reviewMapper.selectCount(new LambdaQueryWrapper<Review>()
                .eq(Review::getOrderId, order.getId()));
        return new OrderVO(order.getId(), order.getOrderNo(), order.getTotalPrice(),
                order.getEatType(), order.getRemark(), order.getStatus(),
                reviewed > 0, order.getCreateTime(), itemVOs);
    }

    /** 订单号：CM + 时间戳 + 4 位随机数，仅展示用 */
    private String generateOrderNo() {
        return "CM" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + String.format("%04d", new Random().nextInt(10000));
    }

    private void evictProductCaches() {
        redisUtil.deleteByPattern(CacheConstants.PRODUCT_LIST_PREFIX + "*");
        redisUtil.deleteByPattern(CacheConstants.PRODUCT_DETAIL_PREFIX + "*");
        redisUtil.deleteByPattern(CacheConstants.RECOMMEND_HOT_PREFIX + "*");
        redisUtil.deleteByPattern(CacheConstants.RECOMMEND_USER_PREFIX + "*");
    }
}
