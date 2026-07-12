package com.example.materialsystem.interceptor;

import com.example.materialsystem.annotation.RequirePermission;
import com.example.materialsystem.annotation.RequireRole;
import com.example.materialsystem.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.lang.reflect.Method;

@Component
public class JwtAuthInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String method = request.getMethod();
        String path = request.getRequestURI();
        System.out.println("========== JWT拦截器调试信息 ==========");
        System.out.println("请求方法: " + method);
        System.out.println("请求路径: " + path);
        System.out.println("Handler类型: " + (handler != null ? handler.getClass().getName() : "null"));
        
        // 放行 OPTIONS 请求（CORS 预检请求）
        if ("OPTIONS".equals(method)) {
            System.out.println("✅ OPTIONS请求，直接放行");
            System.out.println("====================================\n");
            return true;
        }

        // 如果不是方法映射，直接放行
        if (!(handler instanceof HandlerMethod)) {
            System.out.println("✅ 非方法映射，直接放行");
            System.out.println("====================================\n");
            return true;
        }

        HandlerMethod handlerMethod = (HandlerMethod) handler;
        Method methodObj = handlerMethod.getMethod();
        System.out.println("处理方法: " + methodObj.getName());

        // 1. 检查是否需要登录（公开接口跳过 token 校验）
        if (isPublicPath(path)) {
            System.out.println("✅ 公开路径，跳过Token验证");
            System.out.println("====================================\n");
            return true;
        }

        // 2. 获取 token
        String token = request.getHeader("Authorization");
        System.out.println("Authorization头: " + (token != null ? token.substring(0, Math.min(20, token.length())) + "..." : "null"));
        
        if (token == null || token.isEmpty()) {
            System.out.println("❌ Token为空，返回401");
            System.out.println("====================================\n");
            response.setStatus(401);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"msg\":\"未登录\",\"data\":null}");
            return false;
        }

        // 去掉 "Bearer " 前缀
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
            System.out.println("去除Bearer前缀后的Token长度: " + token.length());
        }

        String role;
        Long userId;
        try {
            // 验证 token 是否过期
            if (jwtUtil.isTokenExpired(token)) {
                System.out.println("❌ Token已过期，返回401");
                System.out.println("====================================\n");
                response.setStatus(401);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":401,\"msg\":\"登录已过期\",\"data\":null}");
                return false;
            }
            
            // 解析token获取userId和role
            userId = jwtUtil.getUserId(token);
            role = jwtUtil.getUserRole(token);
            
            System.out.println("🔍 Token解析结果:");
            System.out.println("   - UserId: " + userId);
            System.out.println("   - Role: " + role);
            System.out.println("   - Role是否为null: " + (role == null));
            System.out.println("   - Role是否为空字符串: " + (role != null && role.isEmpty()));
            
            // 设置到request属性中
            request.setAttribute("userId", userId);
            request.setAttribute("role", role);
            
            if (role == null || role.isEmpty()) {
                System.out.println("⚠️ 警告: Token中未包含角色信息！");
            } else {
                System.out.println("✅ Token验证成功");
            }
        } catch (Exception e) {
            System.out.println("❌ Token解析失败: " + e.getMessage());
            e.printStackTrace();
            System.out.println("====================================\n");
            response.setStatus(401);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"msg\":\"无效的token\",\"data\":null}");
            return false;
        }

        // 3. 检查角色权限（ADMIN 拥有所有权限，其他角色也放行所有接口）
        RequireRole requireRole = methodObj.getAnnotation(RequireRole.class);
        if (requireRole != null) {
            String[] allowedRoles = requireRole.value();
            System.out.println("需要角色权限: " + String.join(",", allowedRoles));
            System.out.println("当前用户角色: " + role);
            
            // ADMIN 超级管理员拥有所有权限
            if ("ADMIN".equals(role)) {
                System.out.println("✅ ADMIN 超级管理员，直接放行");
            } else if (!hasRole(role, allowedRoles)) {
                // 非 ADMIN 用户，检查是否有对应角色权限
                System.out.println("❌ 权限不足，返回403");
                System.out.println("====================================\n");
                response.setStatus(403);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":403,\"msg\":\"权限不足\",\"data\":null}");
                return false;
            }
        }

        System.out.println("✅ 拦截器验证通过，允许访问");
        System.out.println("====================================\n");
        return true;
    }

    // 公开路径（不需要 token）
    private boolean isPublicPath(String path) {
        return path.equals("/api/auth/login")
                || path.equals("/api/auth/register")
                || path.equals("/api/auth/logout")
                || path.equals("/api/auth/refresh")
                || path.startsWith("/uploads/");
    }

    // 检查角色
    private boolean hasRole(String currentRole, String[] allowedRoles) {
        // 超级管理员拥有所有权限
        if ("ADMIN".equals(currentRole)) {
            return true;
        }
        
        if (allowedRoles.length == 0) {
            return true;
        }
        for (String role : allowedRoles) {
            if (role.equals(currentRole)) {
                return true;
            }
        }
        return false;
    }

    // 检查权限（简单实现，可扩展）
    private boolean hasPermissions(String role, String[] requiredPermissions) {
        // 管理员拥有所有权限
        if ("ADMIN".equals(role)) {
            return true;
        }
        // 根据角色映射权限（可改成从数据库读取）
        // 这里简单示例，实际可以从数据库或缓存中获取
        return true;
    }
}