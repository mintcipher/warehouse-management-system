package com.example.materialsystem.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.materialsystem.common.Result;
import com.example.materialsystem.entity.Stock;
import com.example.materialsystem.entity.StockFlow;
import com.example.materialsystem.service.StockFlowService;
import com.example.materialsystem.service.StockService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 库存控制器
 */
@RestController
@RequestMapping("/api/stock")
public class StockController {

    @Autowired
    private StockService stockService;

    @Autowired
    private StockFlowService stockFlowService;

    /**
     * 分页查询库存
     */
    @PostMapping("/page")
    public Result<Page<Stock>> page(@RequestBody Page<Stock> page) {
        return Result.success(stockService.page(page));
    }

    /**
     * 查询所有库存
     */
    @GetMapping("/list")
    public Result<Object> list() {
        return Result.success(stockService.list());
    }

    /**
     * 根据物料ID查询库存
     */
    @GetMapping("/{materialId}")
    public Result<Stock> getByMaterialId(@PathVariable Long materialId) {
        return Result.success(stockService.getByMaterialId(materialId));
    }

    /**
     * 分页查询库存流水（按物料ID）
     */
    @PostMapping("/flow/page")
    public Result<Page<StockFlow>> getFlowPage(@RequestBody Page<StockFlow> page, @RequestParam Long materialId) {
        return Result.success(stockFlowService.pageByMaterialId(materialId, page));
    }

    /**
     * 分页查询所有库存流水（不分物料）
     */
    @PostMapping("/flow/all")
    public Result<Page<StockFlow>> getFlowAll(@RequestBody Page<StockFlow> page) {
        return Result.success(stockFlowService.pageAll(page));
    }
}