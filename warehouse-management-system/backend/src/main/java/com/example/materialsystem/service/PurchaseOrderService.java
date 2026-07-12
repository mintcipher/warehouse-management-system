package com.example.materialsystem.service;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.materialsystem.entity.PurchaseOrder;
import com.example.materialsystem.vo.PurchaseOrderVO;

public interface PurchaseOrderService extends IService<PurchaseOrder> {
    //创建采购单
    boolean createOrder(PurchaseOrder order);

    //审核采购单
    boolean approve(Long id);

    //入库确认（增加库存）
    boolean receive(Long id);

    //取消采购单
    boolean cancel(Long id);
    
    // 获取采购单详情（联查物料、供应商信息）
    PurchaseOrderVO getDetailById(Long id);
    
    // 分页查询采购单（联查物料、供应商信息）
    Page<PurchaseOrderVO> pageWithDetails(Page<PurchaseOrder> page);
}
