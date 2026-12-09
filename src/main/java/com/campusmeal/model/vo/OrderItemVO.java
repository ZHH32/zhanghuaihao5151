package com.campusmeal.model.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/** 订单明细 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderItemVO {
    private Long productId;
    private String productName;
    private BigDecimal price;
    private Integer quantity;
}
