package com.example.materialsystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.materialsystem.entity.StockFlow;
import com.example.materialsystem.mapper.StockFlowMapper;
import com.example.materialsystem.service.StockFlowService;
import org.springframework.stereotype.Service;

@Service
public class StockFlowServiceImpl extends ServiceImpl<StockFlowMapper, StockFlow> implements StockFlowService {

    @Override
    public Page<StockFlow> pageByMaterialId(Long materialId, Page<StockFlow> page) {
        LambdaQueryWrapper<StockFlow> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StockFlow::getMaterialId, materialId)
               .orderByDesc(StockFlow::getCreateTime);
        return this.page(page, wrapper);
    }

    @Override
    public Page<StockFlow> pageAll(Page<StockFlow> page) {
        LambdaQueryWrapper<StockFlow> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(StockFlow::getCreateTime);
        return this.page(page, wrapper);
    }

    @Override
    public void recordFlow(Long materialId, String type, Integer quantity, 
                          Integer beforeQuantity, Integer afterQuantity,
                          Long operatorId, String operatorName, 
                          String orderNo, String remark) {
        StockFlow flow = new StockFlow();
        flow.setMaterialId(materialId);
        flow.setType(type);
        flow.setQuantity(quantity);
        flow.setBeforeQuantity(beforeQuantity);
        flow.setAfterQuantity(afterQuantity);
        flow.setOperatorId(operatorId);
        flow.setOperatorName(operatorName);
        flow.setOrderNo(orderNo);
        flow.setRemark(remark);
        this.save(flow);
    }
}