package com.campusmeal.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campusmeal.common.LoginUser;
import com.campusmeal.common.PageVO;
import com.campusmeal.exception.BusinessException;
import com.campusmeal.mapper.OrderItemMapper;
import com.campusmeal.mapper.OrderMapper;
import com.campusmeal.mapper.ReviewMapper;
import com.campusmeal.mapper.UserMapper;
import com.campusmeal.model.Order;
import com.campusmeal.model.OrderItem;
import com.campusmeal.model.Review;
import com.campusmeal.model.User;
import com.campusmeal.model.dto.ReviewDTO;
import com.campusmeal.model.vo.ReviewVO;
import com.campusmeal.service.ReviewService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** 评价业务：订单完成后一单一评，重复评价 409 */
@Slf4j
@Service
public class ReviewServiceImpl implements ReviewService {

    @Autowired
    private ReviewMapper reviewMapper;

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private OrderItemMapper orderItemMapper;

    @Autowired
    private UserMapper userMapper;

    @Override
    public ReviewVO create(LoginUser loginUser, ReviewDTO dto) {
        Order order = orderMapper.selectById(dto.getOrderId());
        if (order == null) {
            throw new BusinessException(404, "订单不存在");
        }
        // 只能评价自己的订单
        if (!order.getUserId().equals(loginUser.getId())) {
            throw new BusinessException(403, "只能评价自己的订单");
        }
        // 订单完成后才能评价
        if (!"DONE".equals(order.getStatus())) {
            throw new BusinessException(400, "订单完成后才能评价");
        }
        // 一单一评
        Long count = reviewMapper.selectCount(new LambdaQueryWrapper<Review>()
                .eq(Review::getOrderId, dto.getOrderId()));
        if (count > 0) {
            throw new BusinessException(409, "该订单已评价过");
        }
        // 被评菜品取订单里的第一个菜品
        OrderItem firstItem = orderItemMapper.selectOne(new LambdaQueryWrapper<OrderItem>()
                .eq(OrderItem::getOrderId, order.getId())
                .last("LIMIT 1"));

        Review review = new Review();
        review.setOrderId(order.getId());
        review.setUserId(loginUser.getId());
        review.setProductId(firstItem == null ? null : firstItem.getProductId());
        review.setRating(dto.getRating());
        review.setContent(dto.getContent());
        review.setCreateTime(LocalDateTime.now());
        reviewMapper.insert(review);

        log.info("评价成功：reviewId={}, orderId={}, userId={}, rating={}",
                review.getId(), order.getId(), loginUser.getId(), dto.getRating());
        return new ReviewVO(review.getId(), loginUser.getUsername(), review.getRating(),
                review.getContent(), review.getCreateTime());
    }

    @Override
    public PageVO<ReviewVO> listByProduct(Long productId, long page, long size) {
        Page<Review> reviewPage = reviewMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<Review>()
                        .eq(Review::getProductId, productId)
                        .orderByDesc(Review::getCreateTime));
        // 批量取昵称，避免循环查库
        List<Long> userIds = reviewPage.getRecords().stream().map(Review::getUserId).distinct().toList();
        Map<Long, String> nicknameMap = userIds.isEmpty() ? Map.of()
                : userMapper.selectBatchIds(userIds).stream()
                        .collect(Collectors.toMap(User::getId,
                                u -> u.getNickname() == null ? u.getUsername() : u.getNickname()));
        List<ReviewVO> records = reviewPage.getRecords().stream()
                .map(r -> new ReviewVO(r.getId(),
                        nicknameMap.getOrDefault(r.getUserId(), "匿名用户"),
                        r.getRating(), r.getContent(), r.getCreateTime()))
                .toList();
        return new PageVO<>(records, reviewPage.getTotal(), reviewPage.getSize(),
                reviewPage.getCurrent(), reviewPage.getPages());
    }
}
