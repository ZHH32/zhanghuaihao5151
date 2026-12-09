package com.campusmeal.model.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** 下单成功 / 状态变更返回 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class IdStatusVO {
    private Long id;
    private String status;
}
