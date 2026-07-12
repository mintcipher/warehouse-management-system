package com.example.materialsystem.service;

import com.example.materialsystem.entity.Permission;

import java.util.List;
import java.util.Set;

/**
 * 权限服务接口
 */
public interface PermissionService {
    
    /**
     * 根据用户ID获取权限列表
     */
    List<Permission> getPermissionsByUserId(Long userId);
    
    /**
     * 根据用户ID获取权限标识集合
     */
    Set<String> getPermissionCodesByUserId(Long userId);
    
    /**
     * 根据用户ID获取菜单权限列表（用于前端动态菜单）
     */
    List<Permission> getMenuPermissionsByUserId(Long userId);
    
    /**
     * 检查用户是否拥有指定权限
     */
    boolean hasPermission(Long userId, String permissionCode);
}
