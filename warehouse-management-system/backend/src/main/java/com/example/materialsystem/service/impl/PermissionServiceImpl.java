package com.example.materialsystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.materialsystem.entity.Permission;
import com.example.materialsystem.entity.Role;
import com.example.materialsystem.entity.UserRole;
import com.example.materialsystem.mapper.PermissionMapper;
import com.example.materialsystem.mapper.RoleMapper;
import com.example.materialsystem.mapper.UserRoleMapper;
import com.example.materialsystem.service.PermissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 权限服务实现类
 */
@Service
public class PermissionServiceImpl implements PermissionService {
    
    @Autowired
    private PermissionMapper permissionMapper;
    
    @Autowired
    private UserRoleMapper userRoleMapper;
    
    @Autowired
    private RoleMapper roleMapper;
    
    @Override
    public List<Permission> getPermissionsByUserId(Long userId) {
        if (userId == null) {
            System.out.println("[PermissionService] userId为null，返回空列表");
            return Collections.emptyList();
        }
        
        System.out.println("[PermissionService] 开始查询用户权限, userId=" + userId);
        
        // 先查询用户的角色
        List<UserRole> userRoles = userRoleMapper.selectList(
            new LambdaQueryWrapper<UserRole>().eq(UserRole::getUserId, userId)
        );
        System.out.println("[PermissionService] 用户角色关联数: " + userRoles.size());
        for (UserRole ur : userRoles) {
            System.out.println("[PermissionService]   - role_id: " + ur.getRoleId());
        }
        
        // 查询权限
        List<Permission> permissions = permissionMapper.getPermissionsByUserId(userId);
        System.out.println("[PermissionService] 查询到权限数: " + permissions.size());
        
        return permissions;
    }
    
    @Override
    public Set<String> getPermissionCodesByUserId(Long userId) {
        List<Permission> permissions = getPermissionsByUserId(userId);
        return permissions.stream()
                .map(Permission::getCode)
                .collect(Collectors.toSet());
    }
    
    @Override
    public List<Permission> getMenuPermissionsByUserId(Long userId) {
        List<Permission> allPermissions = getPermissionsByUserId(userId);
        // 只返回菜单类型的权限
        return allPermissions.stream()
                .filter(p -> "MENU".equals(p.getType()))
                .collect(Collectors.toList());
    }
    
    @Override
    public boolean hasPermission(Long userId, String permissionCode) {
        if (userId == null || permissionCode == null) {
            return false;
        }
        
        Set<String> permissionCodes = getPermissionCodesByUserId(userId);
        return permissionCodes.contains(permissionCode);
    }
}
