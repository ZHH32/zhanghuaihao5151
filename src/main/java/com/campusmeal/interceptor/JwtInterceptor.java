package com.campusmeal.interceptor;

import com.campusmeal.common.LoginUser;
import com.campusmeal.common.Result;
import com.campusmeal.context.UserContext;
import com.campusmeal.util.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 登录拦截器：从 Authorization: Bearer {token} 取令牌并解析当前用户。
 * 游客可访问的路径已在 WebConfig 中排除；HTTP 状态码一律 200，未登录在响应体里返回 code=401。
 */
@Component
public class JwtInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {
        String authHeader = request.getHeader("Authorization");
        // 必须是 Bearer + 空格 + 令牌
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            returnUnauthorized(response);
            return false;
        }
        String token = authHeader.substring(7);
        LoginUser loginUser = jwtUtil.parseToken(token);
        if (loginUser == null) {
            returnUnauthorized(response);
            return false;
        }
        // 验证通过，把当前用户放进本次请求的上下文
        UserContext.set(loginUser);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request,
                                HttpServletResponse response,
                                Object handler, Exception ex) {
        UserContext.clear();
    }

    /** 被拦住时没有 Controller 返回 Result，直接按契约写响应体 */
    private void returnUnauthorized(HttpServletResponse response) throws Exception {
        response.setStatus(200);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(
                objectMapper.writeValueAsString(Result.error(401, "未登录或令牌无效")));
    }
}
