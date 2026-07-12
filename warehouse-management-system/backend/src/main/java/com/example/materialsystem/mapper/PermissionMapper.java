package com.example.materialsystem.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.materialsystem.entity.Permission;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface PermissionMapper extends BaseMapper<Permission> {
    
    /**
     * 根据用户ID查询权限列表
     * 使用子查询方式，避免多表JOIN导致的数据丢失
     */
    @Select("SELECT DISTINCT p.* FROM permission p " +
            "WHERE p.id IN (" +
            "    SELECT rp.permission_id FROM role_permission rp " +
            "    WHERE rp.role_id IN (" +
            "        SELECT ur.role_id FROM user_role ur WHERE ur.user_id = #{userId}" +
            "    )" +
            ") " +
            "ORDER BY p.parent_id, p.sort")
    List<Permission> getPermissionsByUserId(@Param("userId") Long userId);
    
    /**
     * 根据角色ID查询权限列表
     */
    @Select("SELECT p.* FROM permission p " +
            "INNER JOIN role_permission rp ON p.id = rp.permission_id " +
            "WHERE rp.role_id = #{roleId} " +
            "ORDER BY p.parent_id, p.sort")
    List<Permission> getPermissionsByRoleId(@Param("roleId") Long roleId);
}
