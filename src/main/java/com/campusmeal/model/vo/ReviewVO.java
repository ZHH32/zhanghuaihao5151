package com.campusmeal.model.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** 菜品评价 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReviewVO {
    private Long id;
    private String nickname;
    private Integer rating;
    private String content;
    private LocalDateTime createTime;
}
