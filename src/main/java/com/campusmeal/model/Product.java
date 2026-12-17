package com.campusmeal.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 菜品表 */
@Data
@TableName("product")
public class Product {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    /** 主食 / 饮品 / 小食 / 甜品 */
    private String category;

    private BigDecimal price;

    /** 库存（今日限量） */
    private Integer stock;

    private String imageUrl;

    private String description;

    /** ON 上架 / OFF 下架 */
    private String status;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    /** 聚合查询得到的销量，不是 product 表字段 */
    @TableField(exist = false)
    private Long sales;
}
