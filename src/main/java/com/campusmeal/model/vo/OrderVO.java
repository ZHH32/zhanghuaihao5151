package com.campusmeal.model.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** 订单（含明细与评价状态） */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderVO {
    private Long id;
    private String orderNo;
    private BigDecimal totalPrice;
    /** DINE 堂食 / TAKE 打包 */
    private String eatType;
    private String remark;
    /** PENDING 待接单 / ACCEPTED 已接单 / DONE 已完成 */
    private String status;
    /** 该订单是否已评价（供前端判断是否显示评价按钮） */
    private Boolean reviewed;
    private LocalDateTime createTime;
    private List<OrderItemVO> items;
}
