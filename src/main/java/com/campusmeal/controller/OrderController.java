package com.campusmeal.controller;

import com.campusmeal.common.LoginUser;
import com.campusmeal.common.PageVO;
import com.campusmeal.common.Result;
import com.campusmeal.context.UserContext;
import com.campusmeal.model.dto.OrderDTO;
import com.campusmeal.model.vo.IdStatusVO;
import com.campusmeal.model.vo.OrderVO;
import com.campusmeal.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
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

/** 订单接口：仅顾客 USER */
@Tag(name = "订单")
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Operation(summary = "提交订单（购物车下单）")
    @PostMapping
    public Result<IdStatusVO> create(@Valid @RequestBody OrderDTO dto) {
        LoginUser loginUser = UserContext.require("USER");
        return Result.success("下单成功", orderService.create(loginUser, dto));
    }

    @Operation(summary = "我的订单")
    @GetMapping
    public Result<PageVO<OrderVO>> myList(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "5") long size) {
        LoginUser loginUser = UserContext.require("USER");
        return Result.success(orderService.myList(loginUser.getId(), page, size));
    }

    @Operation(summary = "确认取餐")
    @PutMapping("/{id}/confirm")
    public Result<Void> confirm(@PathVariable Long id) {
        LoginUser loginUser = UserContext.require("USER");
        orderService.confirm(loginUser, id);
        return Result.success("已确认取餐", null);
    }
}
