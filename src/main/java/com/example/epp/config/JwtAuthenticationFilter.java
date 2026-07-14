package com.example.epp.config;

import com.example.epp.utils.JwtUtils;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtils jwtUtils;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String token = getTokenFromRequest(request);

        System.out.println("========================================");
        System.out.println("🔑 请求 URL: " + request.getRequestURI());
        System.out.println("🔑 Authorization Header: " + request.getHeader("Authorization"));
        System.out.println("🔑 提取的 Token: " + (token != null ? token.substring(0, 20) + "..." : "null"));

        if (StringUtils.hasText(token)) {
            try {
                // ✅ 先验证 Token 是否有效
                boolean isValid = jwtUtils.validateToken(token);
                System.out.println("🔑 Token 验证结果：" + (isValid ? "✅ 有效" : "❌ 无效"));

                if (isValid) {
                    Long userId = jwtUtils.getUserIdFromToken(token);
                    String userType = jwtUtils.getUserTypeFromToken(token);

                    System.out.println("✅ Token 解析成功");
                    System.out.println("✅ userId: " + userId + " (类型：" + (userId != null ? userId.getClass().getSimpleName() : "null") + ")");
                    System.out.println("✅ userType: " + userType);

                    if (userId != null) {
                        UsernamePasswordAuthenticationToken authentication =
                                new UsernamePasswordAuthenticationToken(userId, null, new ArrayList<>());
                        SecurityContextHolder.getContext().setAuthentication(authentication);
                        System.out.println("✅ SecurityContext 已设置");
                    } else {
                        System.out.println("❌ userId 为 null，无法设置 SecurityContext");
                    }
                } else {
                    System.out.println("❌ Token 验证失败");
                }
            } catch (Exception e) {
                System.out.println("❌ Token 解析异常：" + e.getMessage());
                e.printStackTrace();
            }
        } else {
            System.out.println("❌ Token 为空");
        }
        System.out.println("========================================");

        filterChain.doFilter(request, response);
    }


    private String getTokenFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}

