package com.campusmeal.context;

import com.campusmeal.common.LoginUser;
import com.campusmeal.exception.BusinessException;

/**
 * 请求级上下文：拦截器把令牌里的当前用户放进来，业务代码从这里取。
 * 请求结束后由拦截器清理，避免线程复用串号。
 */
public class UserContext {

    private static final ThreadLocal<LoginUser> HOLDER = new ThreadLocal<>();

    public static void set(LoginUser loginUser) {
        HOLDER.set(loginUser);
    }

    public static LoginUser get() {
        return HOLDER.get();
    }

    public static void clear() {
        HOLDER.remove();
    }

    /** 要求已登录，返回当前用户；拦截器已兜底，这里是双保险 */
    public static LoginUser require() {
        LoginUser loginUser = get();
        if (loginUser == null) {
            throw new BusinessException(401, "未登录或令牌无效");
        }
        return loginUser;
    }

    /** 要求当前用户具备指定角色（USER/ADMIN），否则 403 */
    public static LoginUser require(String role) {
        LoginUser loginUser = require();
        if (!role.equals(loginUser.getRole())) {
            throw new BusinessException(403, "无权限");
        }
        return loginUser;
    }
}
