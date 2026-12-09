package com.campusmeal.model.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/** 提交订单请求：购物车里可能有多道菜品 */
@Data
public class OrderDTO {

    @Valid
    @NotEmpty(message = "请至少选择一份菜品")
    private List<OrderItemDTO> items;

    /** DINE 堂食 / TAKE 打包 */
    @NotBlank(message = "请选择就餐方式")
    @Pattern(regexp = "DINE|TAKE", message = "就餐方式不合法")
    private String eatType;

    @Size(max = 100, message = "备注不超过 100 个字符")
    private String remark;
}
