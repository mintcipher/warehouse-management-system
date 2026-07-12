package com.example.materialsystem.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.materialsystem.common.Result;
import com.example.materialsystem.entity.Role;
import com.example.materialsystem.service.RoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 角色管理控制器
 */
@RestController
@RequestMapping("/api/role")
public class RoleController {

    @Autowired
    private RoleService roleService;

    /**
     * 分页查询角色
     */
    @PostMapping("/page")
    public Result<Page<Role>> page(@RequestBody Page<Role> page) {
        LambdaQueryWrapper<Role> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(Role::getId);
        return Result.success(roleService.page(page, wrapper));
    }

    /**
     * 查询所有角色
     */
    @GetMapping("/list")
    public Result<Object> list() {
        return Result.success(roleService.list());
    }

    /**
     * 新增角色
     */
    @PostMapping("/add")
    public Result<Boolean> add(@RequestBody Role role) {
        return Result.success(roleService.save(role));
    }

    /**
     * 更新角色
     */
    @PutMapping("/update")
    public Result<Boolean> update(@RequestBody Role role) {
        return Result.success(roleService.updateById(role));
    }

    /**
     * 删除角色
     */
    @DeleteMapping("/delete/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        return Result.success(roleService.removeById(id));
    }
}
