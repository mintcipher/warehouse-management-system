package com.example.materialsystem.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.materialsystem.entity.Stock;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

public interface StockMapper extends BaseMapper<Stock> {
    // 这里可以自定义复杂查询方法，比如"查询库存不足的物料"
    // 目前基础功能继承 BaseMapper 即可
    
    /**
     * 使用数据库原子操作扣减库存（防止并发问题）
     * @return 影响的行数，如果返回0表示库存不足
     */
    @Update("UPDATE stock SET quantity = quantity - #{count}, version = version + 1 " +
            "WHERE material_id = #{materialId} AND quantity >= #{count}")
    int deductStockAtomic(@Param("materialId") Long materialId, @Param("count") Integer count);
}