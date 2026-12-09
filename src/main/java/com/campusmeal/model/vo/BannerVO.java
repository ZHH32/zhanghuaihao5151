package com.campusmeal.model.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** 轮播图 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BannerVO {
    private Long id;
    private String title;
    private String imageUrl;
    /** 点击跳转的菜品 id，可空 */
    private Long linkUrl;
}
