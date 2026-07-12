package com.example.materialsystem.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.materialsystem.annotation.RequireRole;
import com.example.materialsystem.common.Result;
import com.example.materialsystem.dto.PurchaseOrderDTO;
import com.example.materialsystem.entity.PurchaseOrder;
import com.example.materialsystem.service.PurchaseOrderService;
import com.example.materialsystem.vo.PurchaseOrderVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/purchase")
public class PurchaseController {

    @Autowired
    private PurchaseOrderService purchaseOrderService;

    // 分页查询:所有登录用户都可以访问
    @PostMapping("/page")
    public Result<Page<PurchaseOrderVO>> page(@RequestBody Page<PurchaseOrder> page) {
        return Result.success(purchaseOrderService.pageWithDetails(page));
    }

    // 创建采购单：ADMIN或BUYER
    @PostMapping("/create")
    @RequireRole({"ADMIN","BUYER"})
    public Result<Boolean> create(@RequestBody PurchaseOrderDTO dto) {
        PurchaseOrder order = new PurchaseOrder();
        BeanUtils.copyProperties(dto, order);
        return Result.success(purchaseOrderService.createOrder(order));
    }

    // 审核采购单（仅 ADMIN）
    @PutMapping("/approve/{id}")
    @RequireRole({"ADMIN"})
    public Result<Boolean> approve(@PathVariable Long id) {
        return Result.success(purchaseOrderService.approve(id));
    }

    // 入库确认（仅 ADMIN 和 STORE_KEEPER）
    @PutMapping("/receive/{id}")
    @RequireRole({"ADMIN","WAREHOUSE_ADMIN"})
    public Result<Boolean> receive(@PathVariable Long id) {
        return Result.success(purchaseOrderService.receive(id));
    }

    // 取消采购单（仅 ADMIN）
    @PutMapping("/cancel/{id}")
    @RequireRole({"ADMIN"})
    public Result<Boolean> cancel(@PathVariable Long id) {
        return Result.success(purchaseOrderService.cancel(id));
    }

    // 根据ID查询详情:所有登录用户都可访问
    @GetMapping("/get/{id}")
    public Result<PurchaseOrderVO> getById(@PathVariable Long id) {
        return Result.success(purchaseOrderService.getDetailById(id));
    }

    // 删除采购单（仅 ADMIN）
    @DeleteMapping("/delete/{id}")
    @RequireRole({"ADMIN"})
    public Result<Boolean> delete(@PathVariable Long id) {
        return Result.success(purchaseOrderService.removeById(id));
    }
}