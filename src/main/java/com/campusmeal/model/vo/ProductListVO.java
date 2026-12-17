package com.campusmeal.model.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/** 菜品列表项（概要字段，商家管理端用 status 显示上下架状态） */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductListVO {
    private Long id;
    private String name;
    private String category;
    private BigDecimal price;
    private Integer stock;
    private String imageUrl;
    private String status;
    /** 聚合查询得到的已售份数，普通列表为 0 */
    private Long sales;
}
