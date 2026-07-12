package com.example.materialsystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.materialsystem.entity.Stock;
import com.example.materialsystem.mapper.StockMapper;
import com.example.materialsystem.service.StockFlowService;
import com.example.materialsystem.service.StockService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class StockServiceImpl extends ServiceImpl<StockMapper, Stock> implements StockService {

    @Autowired
    private StockFlowService stockFlowService;

    @Override
    public boolean increaseStock(Long materialId, Integer count) {
        if (materialId == null || count == null || count <= 0) {
            return false;
        }
        
        Stock stock = getByMaterialId(materialId);
        Integer beforeQuantity = (stock != null) ? stock.getQuantity() : 0;
        Integer afterQuantity = beforeQuantity + count;
        
        if (stock == null) {
            // 如果库存记录不存在，创建新记录
            stock = new Stock();
            stock.setMaterialId(materialId);
            stock.setQuantity(afterQuantity);
            save(stock);
        } else {
            // 增加库存
            stock.setQuantity(afterQuantity);
            updateById(stock);
        }
        
        // 记录入库流水
        stockFlowService.recordFlow(
            materialId, "IN", count, beforeQuantity, afterQuantity,
            null, "系统", null, "采购入库"
        );
        
        return true;
    }

    @Override
    public boolean deductStock(Long materialId, Integer count) {
        if (materialId == null || count == null || count <= 0) {
            return false;
        }
        
        Stock stock = getByMaterialId(materialId);
        if (stock == null) {
            throw new RuntimeException("物料库存记录不存在");
        }
        
        // 使用原子操作扣减库存，防止并发问题
        int affectedRows = getBaseMapper().deductStockAtomic(materialId, count);
        if (affectedRows == 0) {
            throw new RuntimeException("库存不足，当前库存：" + stock.getQuantity());
        }
        
        // 重新查询获取最新库存
        Stock updatedStock = getByMaterialId(materialId);
        Integer beforeQuantity = stock.getQuantity();
        Integer afterQuantity = updatedStock.getQuantity();
        
        // 记录出库流水
        stockFlowService.recordFlow(
            materialId, "OUT", count, beforeQuantity, afterQuantity,
            null, "系统", null, "领用出库"
        );
        
        return true;
    }

    // 必须补上这个缺失的方法，消除抽象类报错
    @Override
    public Stock getByMaterialId(Long materialId) {
        LambdaQueryWrapper<Stock> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Stock::getMaterialId, materialId);
        return getOne(wrapper);
    }
}