package com.campusmeal.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

/** 订单明细表：记录下单时每个菜品的名称与价格快照 */
@Data
@TableName("order_item")
public class OrderItem {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long orderId;

    private Long productId;

    /** 下单时菜品名称快照，防止菜品改名影响历史订单 */
    private String productName;

    /** 下单时单价快照 */
    private BigDecimal price;

    private Integer quantity;
}
