package com.dorm.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT工具类
 * <p>
 * 负责令牌的生成与解析。令牌载荷中携带 userId、username、role 三个自定义声明，
 * 签名密钥与有效期从配置文件 jwt.secret / jwt.expiration 注入。
 */
@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secret;          // 签名密钥

    @Value("${jwt.expiration}")
    private Long expiration;        // 令牌有效期（毫秒）

    /**
     * 生成密钥（HMAC-SHA 对称密钥，长度不足会抛异常）
     */
    private SecretKey getSecretKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 生成Token（管理员）
     *
     * @param userId   用户ID
     * @param username 登录名
     * @return 签发好的 JWT 字符串
     */
    public String generateToken(Long userId, String username) {
        return generateToken(userId, username, "admin");
    }

    /**
     * 生成Token（带角色：admin/student）
     *
     * @param userId   用户ID（管理员ID或学生ID）
     * @param username 登录名（管理员用户名或学生学号）
     * @param role     角色标识，学生端接口据此做权限校验
     * @return 签发好的 JWT 字符串
     */
    public String generateToken(Long userId, String username, String role) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("username", username);
        claims.put("role", role);

        return Jwts.builder()
                .claims(claims)
                .subject(username)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSecretKey())
                .compact();
    }

    /**
     * 从Token中获取Claims
     *
     * @param token JWT 字符串
     * @return 解析后的声明集合；签名不合法或已过期时返回 null
     */
    public Claims getClaimsFromToken(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(getSecretKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 从Token中获取用户ID
     *
     * @return 令牌中的 userId 声明；解析失败返回 null
     */
    public Long getUserIdFromToken(String token) {
        Claims claims = getClaimsFromToken(token);
        if (claims != null) {
            return claims.get("userId", Long.class);
        }
        return null;
    }

    /**
     * 从Token中获取用户名（即 subject，管理员用户名或学生学号）
     *
     * @return 用户名；解析失败返回 null
     */
    public String getUsernameFromToken(String token) {
        Claims claims = getClaimsFromToken(token);
        if (claims != null) {
            return claims.getSubject();
        }
        return null;
    }

    /**
     * 从Token中获取角色（历史令牌无 role 声明时默认 admin）
     *
     * @return admin 或 student；解析失败返回 null
     */
    public String getRoleFromToken(String token) {
        Claims claims = getClaimsFromToken(token);
        if (claims != null) {
            String role = claims.get("role", String.class);
            return role != null ? role : "admin";
        }
        return null;
    }

    /**
     * 验证Token是否有效（签名正确且未过期）
     *
     * @param token JWT 字符串
     * @return 有效返回 true，否则返回 false
     */
    public boolean validateToken(String token) {
        try {
            Claims claims = getClaimsFromToken(token);
            return claims != null && !isTokenExpired(claims);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 判断Token是否过期
     */
    private boolean isTokenExpired(Claims claims) {
        Date expiration = claims.getExpiration();
        return expiration.before(new Date());
    }
}

