package com.campusmeal.model.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** 登录成功返回：令牌 + 用户信息（不含密码） */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginVO {
    private String token;
    private Long id;
    private String username;
    private String nickname;
    private String role;
}
