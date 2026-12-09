package com.campusmeal.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/** 评价表：一单一评（order_id 唯一） */
@Data
@TableName("review")
public class Review {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long orderId;

    private Long userId;

    /** 被评菜品，取订单首个菜品 */
    private Long productId;

    /** 1~5 分 */
    private Integer rating;

    private String content;

    private LocalDateTime createTime;
}
