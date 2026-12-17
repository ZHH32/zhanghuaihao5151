package com.campusmeal.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campusmeal.common.CacheConstants;
import com.campusmeal.common.PageVO;
import com.campusmeal.exception.BusinessException;
import com.campusmeal.mapper.ProductMapper;
import com.campusmeal.model.Product;
import com.campusmeal.model.dto.ProductDTO;
import com.campusmeal.model.vo.ProductDetailVO;
import com.campusmeal.model.vo.ProductListVO;
import com.campusmeal.service.ProductService;
import com.campusmeal.util.RedisUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

/** 菜品业务：游客浏览（缓存），商家管理（变更后删缓存） */
@Slf4j
@Service
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private RedisUtil redisUtil;

    @Override
    @SuppressWarnings("unchecked")
    public PageVO<ProductListVO> list(String keyword, String category, String sort, long page, long size) {
        String cacheKey = CacheConstants.PRODUCT_LIST_PREFIX + safe(keyword) + ":" + safe(category)
                + ":" + safe(sort) + ":" + page + ":" + size;
        Object cached = redisUtil.get(cacheKey);
        if (cached != null) {
            log.info("缓存命中，不再查数据库：key={}", cacheKey);
            return (PageVO<ProductListVO>) cached;
        }
        log.info("缓存未命中，查询数据库：key={}", cacheKey);

        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<Product>()
                .eq(Product::getStatus, "ON")
                .like(StringUtils.hasText(keyword), Product::getName, keyword)
                .eq(StringUtils.hasText(category), Product::getCategory, category)
                .orderByAsc("priceAsc".equals(sort), Product::getPrice)
                .orderByDesc(!"priceAsc".equals(sort), Product::getCreateTime);
        Page<Product> productPage = productMapper.selectPage(new Page<>(page, size), wrapper);
        PageVO<ProductListVO> vo = PageVO.of(productPage.convert(this::toListVO));
        redisUtil.set(cacheKey, vo, CacheConstants.TTL_SECONDS);
        return vo;
    }

    @Override
    @SuppressWarnings("unchecked")
    public ProductDetailVO detail(Long id) {
        String cacheKey = CacheConstants.PRODUCT_DETAIL_PREFIX + id;
        Object cached = redisUtil.get(cacheKey);
        if (cached != null) {
            log.info("缓存命中，不再查数据库：key={}", cacheKey);
            return (ProductDetailVO) cached;
        }
        log.info("缓存未命中，查询数据库：key={}", cacheKey);

        Product product = productMapper.selectById(id);
        // 游客只能看上架菜品，下架或不存在的按不存在处理
        if (product == null || !"ON".equals(product.getStatus())) {
            throw new BusinessException(404, "菜品不存在或已下架");
        }
        ProductDetailVO vo = toDetailVO(product);
        redisUtil.set(cacheKey, vo, CacheConstants.TTL_SECONDS);
        return vo;
    }

    @Override
    public PageVO<ProductListVO> adminList(long page, long size) {
        Page<Product> productPage = productMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<Product>().orderByDesc(Product::getCreateTime));
        return PageVO.of(productPage.convert(this::toListVO));
    }

    @Override
    public ProductDetailVO create(ProductDTO dto) {
        Product product = new Product();
        applyDto(product, dto);
        product.setStatus("ON");
        product.setCreateTime(LocalDateTime.now());
        product.setUpdateTime(LocalDateTime.now());
        productMapper.insert(product);

        evictProductCaches(product.getId());
        log.info("菜品发布成功：productId={}, name={}, admin 创建", product.getId(), product.getName());
        return toDetailVO(product);
    }

    @Override
    public void update(Long id, ProductDTO dto) {
        Product product = requireProduct(id);
        applyDto(product, dto);
        product.setUpdateTime(LocalDateTime.now());
        productMapper.updateById(product);

        evictProductCaches(id);
        log.info("菜品修改成功：productId={}", id);
    }

    @Override
    public void changeStatus(Long id, String status) {
        Product product = requireProduct(id);
        if (!"ON".equals(status) && !"OFF".equals(status)) {
            throw new BusinessException(400, "状态不合法");
        }
        product.setStatus(status);
        product.setUpdateTime(LocalDateTime.now());
        productMapper.updateById(product);

        evictProductCaches(id);
        log.info("菜品状态变更：productId={}, status={}", id, status);
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<ProductListVO> hot(int limit) {
        int n = normalizeLimit(limit);
        String key = CacheConstants.RECOMMEND_HOT_PREFIX + n;
        Object cached = redisUtil.get(key);
        if (cached != null) {
            return (List<ProductListVO>) cached;
        }
        List<Product> products = productMapper.selectHot(n);
        if (products.isEmpty()) {
            products = latestProducts(n);
        }
        List<ProductListVO> list = products.stream().map(this::toListVO).toList();
        redisUtil.set(key, list, CacheConstants.TTL_SECONDS);
        return list;
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<ProductListVO> recommend(Long userId, int limit) {
        int n = normalizeLimit(limit);
        String key = CacheConstants.RECOMMEND_USER_PREFIX + userId + ":" + n;
        Object cached = redisUtil.get(key);
        if (cached != null) {
            return (List<ProductListVO>) cached;
        }
        List<Product> products = productMapper.selectRecommendedByUser(userId, n);
        List<ProductListVO> list = products.isEmpty()
                ? hot(n)
                : products.stream().map(this::toListVO).toList();
        redisUtil.set(key, list, CacheConstants.TTL_SECONDS);
        return list;
    }

    // ---------- 私有方法 ----------

    private int normalizeLimit(int limit) {
        return limit <= 0 || limit > 20 ? 4 : limit;
    }

    private List<Product> latestProducts(int limit) {
        return productMapper.selectList(new LambdaQueryWrapper<Product>()
                .eq(Product::getStatus, "ON")
                .orderByDesc(Product::getCreateTime)
                .last("LIMIT " + limit));
    }

    private Product requireProduct(Long id) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new BusinessException(404, "菜品不存在");
        }
        return product;
    }

    private void applyDto(Product product, ProductDTO dto) {
        product.setName(dto.getName());
        product.setCategory(dto.getCategory());
        product.setPrice(dto.getPrice());
        product.setStock(dto.getStock());
        product.setDescription(dto.getDescription());
        product.setImageUrl(dto.getImageUrl());
    }

    /** 菜品变更后删除受影响缓存：该菜品详情 + 全部列表缓存 */
    private void evictProductCaches(Long productId) {
        redisUtil.delete(CacheConstants.PRODUCT_DETAIL_PREFIX + productId);
        redisUtil.deleteByPattern(CacheConstants.PRODUCT_LIST_PREFIX + "*");
        redisUtil.deleteByPattern(CacheConstants.RECOMMEND_HOT_PREFIX + "*");
        redisUtil.deleteByPattern(CacheConstants.RECOMMEND_USER_PREFIX + "*");
    }

    private ProductListVO toListVO(Product product) {
        return new ProductListVO(product.getId(), product.getName(), product.getCategory(),
                product.getPrice(), product.getStock(), product.getImageUrl(), product.getStatus(),
                product.getSales() == null ? 0L : product.getSales());
    }

    private ProductDetailVO toDetailVO(Product product) {
        return new ProductDetailVO(product.getId(), product.getName(), product.getCategory(),
                product.getPrice(), product.getStock(), product.getImageUrl(),
                product.getDescription(), product.getStatus());
    }

    private String safe(String value) {
        return StringUtils.hasText(value) ? value : "-";
    }
}
