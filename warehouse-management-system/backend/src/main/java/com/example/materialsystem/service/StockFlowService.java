package com.example.materialsystem.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.materialsystem.entity.StockFlow;

public interface StockFlowService extends IService<StockFlow> {
    
    /**
     * 分页查询库存流水（按物料ID）
     */
    Page<StockFlow> pageByMaterialId(Long materialId, Page<StockFlow> page);
    
    /**
     * 分页查询所有库存流水（不分物料）
     */
    Page<StockFlow> pageAll(Page<StockFlow> page);
    
    /**
     * 记录库存变动流水
     */
    void recordFlow(Long materialId, String type, Integer quantity, 
                    Integer beforeQuantity, Integer afterQuantity,
                    Long operatorId, String operatorName, 
                    String orderNo, String remark);
}