package com.campusmeal.controller;

import com.campusmeal.common.LoginUser;
import com.campusmeal.common.PageVO;
import com.campusmeal.common.Result;
import com.campusmeal.context.UserContext;
import com.campusmeal.model.dto.OrderDTO;
import com.campusmeal.model.vo.IdStatusVO;
import com.campusmeal.model.vo.OrderVO;
import com.campusmeal.model.vo.ProductListVO;
import com.campusmeal.service.OrderService;
import com.campusmeal.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** 订单接口：仅顾客 USER */
@Tag(name = "订单", description = "顾客下单、查看自己的订单、确认取餐。需登录 (USER)")
@SecurityRequirement(name = "Authorization")
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private ProductService productService;

    @Operation(summary = "提交订单（购物车下单）", description = "把购物车中选中的菜品一次性提交，返回订单 id")
    @PostMapping
    public Result<IdStatusVO> create(
            @Parameter(description = "下单内容：菜品列表、堂食/打包、备注")
            @Valid @RequestBody OrderDTO dto) {
        LoginUser loginUser = UserContext.require("USER");
        return Result.success("下单成功", orderService.create(loginUser, dto));
    }

    @Operation(summary = "我的订单", description = "当前登录顾客的订单列表，按创建时间倒序")
    @GetMapping
    public Result<PageVO<OrderVO>> myList(
            @Parameter(description = "页码，从 1 开始") @RequestParam(defaultValue = "1") long page,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "5") long size) {
        LoginUser loginUser = UserContext.require("USER");
        return Result.success(orderService.myList(loginUser.getId(), page, size));
    }

    @Operation(summary = "个性化推荐", description = "创新功能：按当前顾客的历史点单偏好推荐菜品，无记录时自动降级为热销榜")
    @GetMapping("/recommend")
    public Result<List<ProductListVO>> recommend(
            @Parameter(description = "返回条数，1~20", example = "4") @RequestParam(defaultValue = "4") int limit) {
        LoginUser loginUser = UserContext.require("USER");
        return Result.success(productService.recommend(loginUser.getId(), limit));
    }

    @Operation(summary = "确认取餐", description = "订单完成 (DONE) 后顾客确认已取餐，结束订单。请先下单并让商家接单，再把返回/查询到的订单 id 填入路径参数")
    @PutMapping("/{id}/confirm")
    public Result<Void> confirm(
            @Parameter(description = "订单 id（下单接口返回的 data.id）", required = true, example = "5000")
            @PathVariable Long id) {
        LoginUser loginUser = UserContext.require("USER");
        orderService.confirm(loginUser, id);
        return Result.success("已确认取餐", null);
    }
}
