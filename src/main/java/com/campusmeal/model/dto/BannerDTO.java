package com.campusmeal.model.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** 轮播图新增/修改请求（商家） */
@Data
public class BannerDTO {

    @NotBlank(message = "标题不能为空")
    @Size(max = 50, message = "标题不超过 50 个字符")
    private String title;

    @NotBlank(message = "图片地址不能为空")
    @Size(max = 255, message = "图片地址过长")
    private String imageUrl;

    /** 点击跳转的菜品 id，可空 */
    private Long linkUrl;

    @NotNull(message = "排序值不能为空")
    @Min(value = 0, message = "排序值最小 0")
    @Max(value = 9999, message = "排序值过大")
    private Integer sort;

    /** SHOW 显示 / HIDE 隐藏 */
    @Pattern(regexp = "SHOW|HIDE", message = "状态只能是 SHOW 或 HIDE")
    private String status;
}
