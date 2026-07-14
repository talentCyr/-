package com.example.epp.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * JWT 工具类
 * 用于生成和解析 JWT Token
 */
@Component
public class JwtUtils {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private Long expiration;

    /**
     * 获取签名密钥
     */
    private SecretKey getSigningKey() {
        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * 生成用户 Token
     * @param userId 用户 ID
     * @return JWT Token
     */
    public String generateToken(Long userId) {
        return Jwts.builder()
                .setSubject(String.valueOf(userId))           // ✅ 0.11.x API
                .claim("userType", "user")
                .setIssuedAt(new Date())                      // ✅ 0.11.x API
                .setExpiration(new Date(System.currentTimeMillis() + expiration))  // ✅ 0.11.x API
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)  // ✅ 0.11.x API
                .compact();
    }

    /**
     * 生成管理员 Token
     * @param adminId 管理员 ID
     * @return JWT Token
     */
    public String generateAdminToken(Long adminId) {
        return Jwts.builder()
                .setSubject(String.valueOf(adminId))          // ✅ 0.11.x API
                .claim("userType", "admin")
                .setIssuedAt(new Date())                      // ✅ 0.11.x API
                .setExpiration(new Date(System.currentTimeMillis() + expiration))  // ✅ 0.11.x API
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)  // ✅ 0.11.x API
                .compact();
    }

    /**
     * 从 Token 中获取用户/管理员 ID
     * @param token JWT Token
     * @return 用户/管理员 ID
     */
    public Long getUserIdFromToken(String token) {
        try {
            Claims claims = Jwts.parser()
                    .setSigningKey(getSigningKey())           // ✅ 0.11.x API（不是 verifyWith）
                    .parseClaimsJws(token)                    // ✅ 0.11.x API（不是 parseSignedClaims）
                    .getBody();                               // ✅ 0.11.x API（不是 getPayload，不需要 build）

            String subject = claims.getSubject();
            System.out.println("🔑 Token 中的 subject: " + subject);

            // ✅ 处理字符串类型的 subject
            if (subject != null) {
                try {
                    return Long.parseLong(subject);
                } catch (NumberFormatException e) {
                    System.out.println("❌ subject 不是有效的数字：" + subject);
                    return null;
                }
            }
            return null;
        } catch (Exception e) {
            System.out.println("❌ 解析 Token 失败：" + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }


    /**
     * 从 Token 中获取用户类型
     * @param token JWT Token
     * @return 用户类型（user/admin）
     */
    public String getUserTypeFromToken(String token) {
        try {
            Claims claims = Jwts.parser()
                    .setSigningKey(getSigningKey())           // ✅ 0.11.x API
                    .parseClaimsJws(token)                    // ✅ 0.11.x API
                    .getBody();                               // ✅ 0.11.x API
            return claims.get("userType", String.class);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 验证 Token 是否有效
     * @param token JWT Token
     * @return 是否有效
     */
    public boolean validateToken(String token) {
        try {
            Jwts.parser()
                    .setSigningKey(getSigningKey())           // ✅ 0.11.x API
                    .parseClaimsJws(token);                   // ✅ 0.11.x API
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
