package com.campusmeal.controller;

import com.campusmeal.common.PageVO;
import com.campusmeal.common.Result;
import com.campusmeal.model.vo.ProductDetailVO;
import com.campusmeal.model.vo.ProductListVO;
import com.campusmeal.model.vo.ReviewVO;
import com.campusmeal.service.ProductService;
import com.campusmeal.service.ReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** 菜品接口：游客可访问（列表与详情走 Redis 缓存） */
@Tag(name = "菜品")
@RestController
@RequestMapping("/api/products")
public class ProductController {

    @Autowired
    private ProductService productService;

    @Autowired
    private ReviewService reviewService;

    @Operation(summary = "菜品列表：keyword 关键词、category 分类、sort=priceAsc 价格升序")
    @GetMapping
    public Result<PageVO<ProductListVO>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String sort,
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "8") long size) {
        return Result.success(productService.list(keyword, category, sort, page, size));
    }

    @Operation(summary = "菜品详情")
    @GetMapping("/{id}")
    public Result<ProductDetailVO> detail(@PathVariable Long id) {
        return Result.success(productService.detail(id));
    }

    @Operation(summary = "菜品评价列表")
    @GetMapping("/{id}/reviews")
    public Result<PageVO<ReviewVO>> reviews(@PathVariable Long id,
                                            @RequestParam(defaultValue = "1") long page,
                                            @RequestParam(defaultValue = "10") long size) {
        return Result.success(reviewService.listByProduct(id, page, size));
    }
}
