package com.campusmeal.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 订单表 */
@Data
@TableName("orders")
public class Order {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 订单号，展示用 */
    private String orderNo;

    private Long userId;

    /** 服务端按下单时价格快照计算的总价 */
    private BigDecimal totalPrice;

    /** DINE 堂食 / TAKE 打包 */
    private String eatType;

    /** 顾客备注（可空） */
    private String remark;

    /** PENDING 待接单 / ACCEPTED 已接单 / DONE 已完成 */
    private String status;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
