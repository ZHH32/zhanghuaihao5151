package com.campusmeal.controller;

import com.campusmeal.common.PageVO;
import com.campusmeal.common.Result;
import com.campusmeal.model.vo.ProductDetailVO;
import com.campusmeal.model.vo.ProductListVO;
import com.campusmeal.model.vo.ReviewVO;
import com.campusmeal.service.ProductService;
import com.campusmeal.service.ReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** 菜品接口：游客可访问（列表与详情走 Redis 缓存） */
@Tag(name = "菜品", description = "游客即可浏览的菜品列表、详情和评价")
@RestController
@RequestMapping("/api/products")
public class ProductController {

    @Autowired
    private ProductService productService;

    @Autowired
    private ReviewService reviewService;

    @Operation(summary = "菜品列表", description = "支持关键词搜索、按分类筛选、按价格或上架时间排序，结果走 Redis 缓存")
    @GetMapping
    public Result<PageVO<ProductListVO>> list(
            @Parameter(description = "关键词，匹配菜品名称（可选）") @RequestParam(required = false) String keyword,
            @Parameter(description = "分类：主食 / 饮品 / 小食 / 甜品（可选）") @RequestParam(required = false) String category,
            @Parameter(description = "排序：priceAsc 便宜优先 / priceDesc 贵的优先 / newest 最新上架（可选）") @RequestParam(required = false) String sort,
            @Parameter(description = "页码，从 1 开始") @RequestParam(defaultValue = "1") long page,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "8") long size) {
        return Result.success(productService.list(keyword, category, sort, page, size));
    }

    @Operation(summary = "热销榜", description = "按历史订单已售份数排序，无订单时降级为最新上架；结果走 Redis 缓存")
    @GetMapping("/hot")
    public Result<List<ProductListVO>> hot(
            @Parameter(description = "返回条数，1~20", example = "4") @RequestParam(defaultValue = "4") int limit) {
        return Result.success(productService.hot(limit));
    }

    @Operation(summary = "菜品详情", description = "单个菜品的完整信息")
    @GetMapping("/{id}")
    public Result<ProductDetailVO> detail(
            @Parameter(description = "菜品 id（种子数据可用 1001~1008）", required = true, example = "1001")
            @PathVariable Long id) {
            return Result.success(productService.detail(id));
    }

    @Operation(summary = "菜品评价列表", description = "该菜品下的顾客评价分页")
    @GetMapping("/{id}/reviews")
    public Result<PageVO<ReviewVO>> reviews(
            @Parameter(description = "菜品 id（种子数据可用 1001~1008）", required = true, example = "1001") @PathVariable Long id,
            @Parameter(description = "页码", example = "1") @RequestParam(defaultValue = "1") long page,
            @Parameter(description = "每页数量", example = "10") @RequestParam(defaultValue = "10") long size) {
        return Result.success(reviewService.listByProduct(id, page, size));
    }
}
