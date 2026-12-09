package com.campusmeal.util;

import com.campusmeal.common.LoginUser;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * JWT 工具：登录成功后签发令牌，拦截器验证令牌并取出当前用户。
 */
@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private Long expiration;

    /** 把 yml 中的密钥字符串转成 JJWT 签名需要的 SecretKey，签发与验证必须用同一把 */
    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    /** 登录成功后生成令牌：subject 存用户 id，claims 存用户名与角色 */
    public String generateToken(LoginUser loginUser) {
        Date now = new Date();
        Date expirationDate = new Date(now.getTime() + expiration);
        return Jwts.builder()
                .subject(loginUser.getId().toString())
                .claim("username", loginUser.getUsername())
                .claim("role", loginUser.getRole())
                .issuedAt(now)
                .expiration(expirationDate)
                .signWith(getSigningKey())
                .compact();
    }

    /** 验证令牌并取出当前用户；无效（格式错、被篡改、过期）返回 null */
    public LoginUser parseToken(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            return new LoginUser(
                    Long.parseLong(claims.getSubject()),
                    (String) claims.get("username"),
                    (String) claims.get("role"));
        } catch (Exception e) {
            return null;
        }
    }
}
