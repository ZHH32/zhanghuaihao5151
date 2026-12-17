package com.campusmeal.controller;

import com.campusmeal.common.LoginUser;
import com.campusmeal.common.Result;
import com.campusmeal.context.UserContext;
import com.campusmeal.model.dto.ReviewDTO;
import com.campusmeal.model.vo.ReviewVO;
import com.campusmeal.service.ReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 评价接口：仅顾客 USER，订单完成后一单一评 */
@Tag(name = "评价", description = "顾客对自己完成的订单发表评价，一单一评")
@SecurityRequirement(name = "Authorization")
@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    @Autowired
    private ReviewService reviewService;

    @Operation(summary = "评价订单", description = "订单状态为 DONE 时可评价，评分 1-5，评价内容 200 字以内")
    @PostMapping
    public Result<ReviewVO> create(
            @Parameter(description = "评价内容：orderId、rating、content")
            @Valid @RequestBody ReviewDTO dto) {
        LoginUser loginUser = UserContext.require("USER");
        return Result.success("评价成功", reviewService.create(loginUser, dto));
    }
}
