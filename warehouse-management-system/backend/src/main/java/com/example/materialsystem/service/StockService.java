package com.example.materialsystem.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.materialsystem.entity.Stock;

public interface StockService extends IService<Stock> {

    boolean increaseStock(Long materialId, Integer count);

    boolean deductStock(Long materialId, Integer count);

    // 补上报错提示的缺失方法
    Stock getByMaterialId(Long materialId);
}