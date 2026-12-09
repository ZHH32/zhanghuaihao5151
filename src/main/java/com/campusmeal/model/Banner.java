package com.campusmeal.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/** 轮播图表 */
@Data
@TableName("banner")
public class Banner {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String title;

    private String imageUrl;

    /** 点击跳转的菜品 id（可空） */
    private Long linkUrl;

    /** 排序值，小的在前 */
    private Integer sort;

    /** SHOW 显示 / HIDE 隐藏 */
    private String status;

    private LocalDateTime createTime;
}
