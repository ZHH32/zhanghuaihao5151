package com.campusmeal.model.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

/** 菜品新增/修改请求（商家） */
@Data
public class ProductDTO {

    @NotBlank(message = "菜品名称不能为空")
    @Size(max = 50, message = "菜品名称不超过 50 个字符")
    private String name;

    @NotBlank(message = "分类不能为空")
    @Pattern(regexp = "主食|饮品|小食|甜品", message = "分类只能是 主食/饮品/小食/甜品")
    private String category;

    @NotNull(message = "价格不能为空")
    @DecimalMin(value = "0.01", message = "价格最低 0.01 元")
    @DecimalMax(value = "9999.99", message = "价格最高 9999.99 元")
    private BigDecimal price;

    @NotNull(message = "库存不能为空")
    @Min(value = 0, message = "库存不能为负数")
    @Max(value = 100000, message = "库存过大")
    private Integer stock;

    @Size(max = 500, message = "描述不超过 500 个字符")
    private String description;

    /** 图片地址，可空；由上传接口返回 */
    @Size(max = 255, message = "图片地址过长")
    private String imageUrl;
}
