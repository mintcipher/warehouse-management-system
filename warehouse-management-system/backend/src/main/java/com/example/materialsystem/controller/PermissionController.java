package com.example.materialsystem.controller;

import com.example.materialsystem.common.Result;
import com.example.materialsystem.entity.Permission;
import com.example.materialsystem.service.PermissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Set;

/**
 * 权限控制器
 */
@RestController
@RequestMapping("/api/permission")
public class PermissionController {
    
    @Autowired
    private PermissionService permissionService;
    
    /**
     * 获取当前用户的权限列表
     */
    @GetMapping("/my-permissions")
    public Result<List<Permission>> getMyPermissions(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String role = (String) request.getAttribute("role");
        
        System.out.println("[PermissionController] /my-permissions 被调用");
        System.out.println("[PermissionController] userId: " + userId);
        System.out.println("[PermissionController] role: " + role);
        
        if (userId == null) {
            System.out.println("[PermissionController] userId为null，返回失败");
            return Result.fail("未登录");
        }
        
        List<Permission> permissions = permissionService.getPermissionsByUserId(userId);
        System.out.println("[PermissionController] 返回权限数: " + permissions.size());
        
        return Result.success(permissions);
    }
    
    /**
     * 获取当前用户的权限标识集合
     */
    @GetMapping("/my-codes")
    public Result<Set<String>> getMyPermissionCodes(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.fail("未登录");
        }
        
        Set<String> codes = permissionService.getPermissionCodesByUserId(userId);
        return Result.success(codes);
    }
    
    /**
     * 获取当前用户的菜单权限（用于前端动态菜单）
     */
    @GetMapping("/my-menus")
    public Result<List<Permission>> getMyMenus(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String role = (String) request.getAttribute("role");
        
        System.out.println("[PermissionController] /my-menus 被调用");
        System.out.println("[PermissionController] userId: " + userId);
        System.out.println("[PermissionController] role: " + role);
        
        if (userId == null) {
            System.out.println("[PermissionController] userId为null，返回失败");
            return Result.fail("未登录");
        }
        
        List<Permission> menus = permissionService.getMenuPermissionsByUserId(userId);
        System.out.println("[PermissionController] 返回菜单数: " + menus.size());
        
        return Result.success(menus);
    }
}
