package com.campusmeal.model.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** 注册成功返回 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegisterVO {
    private Long id;
    private String username;
    private String nickname;
    private String role;
}
