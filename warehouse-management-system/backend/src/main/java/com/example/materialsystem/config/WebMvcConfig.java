package com.example.materialsystem.config;

import com.example.materialsystem.interceptor.JwtAuthInterceptor;
import com.example.materialsystem.interceptor.PermissionInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Autowired
    private JwtAuthInterceptor jwtAuthInterceptor;
    
    @Autowired
    private PermissionInterceptor permissionInterceptor;

    // 本地存储根路径（建议配置在application.yml，这里先硬编码演示）
    private static final String UPLOAD_PATH = "uploads/";

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 映射URL路径 /uploads/** 到本地的 UPLOAD_PATH 目录
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + System.getProperty("user.dir") + "/" + UPLOAD_PATH);
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // JWT认证拦截器（先执行）
        registry.addInterceptor(jwtAuthInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns(
                        "/api/auth/login",
                        "/api/auth/register"
                );
        
        // 权限校验拦截器（后执行）
        registry.addInterceptor(permissionInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns(
                        "/api/auth/login",
                        "/api/auth/register"
                );
    }
}