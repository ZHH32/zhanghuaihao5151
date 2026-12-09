package com.campusmeal.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 当前登录用户，从 JWT 令牌解析而来，存放在本次请求的 ThreadLocal 中。
 * 所有需要身份的接口都从这里取身份，不信任前端传入的用户 id。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginUser {
    private Long id;
    private String username;
    /** USER 顾客 / ADMIN 商家 */
    private String role;
}
