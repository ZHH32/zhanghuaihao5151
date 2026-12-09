package com.campusmeal.model.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/** 订单里的一项菜品 */
@Data
public class OrderItemDTO {

    @NotNull(message = "菜品 id 不能为空")
    private Long productId;

    @NotNull(message = "数量不能为空")
    @Min(value = 1, message = "数量至少 1 份")
    @Max(value = 50, message = "单笔最多 50 份")
    private Integer quantity;
}
