package com.example.materialsystem.interceptor;

import com.example.materialsystem.annotation.RequirePermission;
import com.example.materialsystem.common.Result;
import com.example.materialsystem.service.PermissionService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Set;

/**
 * 权限校验拦截器
 */
@Component
public class PermissionInterceptor implements HandlerInterceptor {
    
    @Autowired
    private PermissionService permissionService;
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 只处理方法级别的请求
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }
        
        HandlerMethod handlerMethod = (HandlerMethod) handler;
        Method method = handlerMethod.getMethod();
        
        // 检查方法或类上是否有@RequirePermission注解
        RequirePermission requirePermission = method.getAnnotation(RequirePermission.class);
        if (requirePermission == null) {
            requirePermission = handlerMethod.getBeanType().getAnnotation(RequirePermission.class);
        }
        
        // 没有权限注解，直接放行
        if (requirePermission == null) {
            return true;
        }
        
        // 获取当前用户ID（由JWT拦截器设置）
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write(objectMapper.writeValueAsString(new Result<>(401, "未登录或登录已过期", null)));
            return false;
        }
        
        // 获取用户的所有权限
        Set<String> userPermissions = permissionService.getPermissionCodesByUserId(userId);
        
        // 获取需要的权限
        String[] requiredPermissions = requirePermission.value();
        if (requiredPermissions == null || requiredPermissions.length == 0) {
            // 没有指定权限要求，放行
            return true;
        }
        
        // 根据逻辑关系判断是否有权限
        boolean hasPermission;
        if (requirePermission.logical() == RequirePermission.Logical.AND) {
            // AND逻辑：需要拥有所有权限
            hasPermission = Arrays.stream(requiredPermissions).allMatch(userPermissions::contains);
        } else {
            // OR逻辑：拥有任一权限即可
            hasPermission = Arrays.stream(requiredPermissions).anyMatch(userPermissions::contains);
        }
        
        if (!hasPermission) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write(objectMapper.writeValueAsString(new Result<>(403, "权限不足，无法访问", null)));
            return false;
        }
        
        return true;
    }
}
