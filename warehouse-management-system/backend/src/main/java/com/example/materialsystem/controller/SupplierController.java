package com.example.materialsystem.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.materialsystem.annotation.RequireRole;
import com.example.materialsystem.common.Result;
import com.example.materialsystem.entity.Supplier;
import com.example.materialsystem.service.SupplierService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/supplier")
public class SupplierController {

    @Autowired
    private SupplierService supplierService;

    // 分页查询：仅ADMIN和BUYER可访问
    @PostMapping("/page")
    @RequireRole({"ADMIN", "BUYER"})
    public Result<Page<Supplier>> page(@RequestBody Page<Supplier> page) {
        return Result.success(supplierService.page(page));
    }

    // 新增供应商：仅ADMIN和BUYER
    @PostMapping("/add")
    @RequireRole({"ADMIN", "BUYER"})
    public Result<Boolean> add(@RequestBody Supplier supplier) {
        // 验证手机号格式
        if (supplier.getPhone() != null && !supplier.getPhone().matches("^1[3-9]\\d{9}$")) {
            return Result.error("请输入正确的手机号码");
        }
        return Result.success(supplierService.save(supplier));
    }

    // 更新供应商：仅ADMIN和BUYER
    @PutMapping("/update")
    @RequireRole({"ADMIN", "BUYER"})
    public Result<Boolean> update(@RequestBody Supplier supplier) {
        // 验证手机号格式
        if (supplier.getPhone() != null && !supplier.getPhone().matches("^1[3-9]\\d{9}$")) {
            return Result.error("请输入正确的手机号码");
        }
        return Result.success(supplierService.updateById(supplier));
    }

    // 删除供应商：ADMIN 或 BUYER
    @DeleteMapping("/delete/{id}")
    @RequireRole({"ADMIN", "BUYER"})
    public Result<Boolean> delete(@PathVariable Long id) {
        return Result.success(supplierService.removeById(id));
    }
}