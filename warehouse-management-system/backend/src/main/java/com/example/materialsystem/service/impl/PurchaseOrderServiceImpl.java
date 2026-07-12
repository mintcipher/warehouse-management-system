package com.example.materialsystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.materialsystem.entity.Material;
import com.example.materialsystem.entity.PurchaseOrder;
import com.example.materialsystem.entity.Stock;
import com.example.materialsystem.entity.Supplier;
import com.example.materialsystem.mapper.PurchaseOrderMapper;
import com.example.materialsystem.service.MaterialService;
import com.example.materialsystem.service.PurchaseOrderService;
import com.example.materialsystem.service.StockService;
import com.example.materialsystem.service.SupplierService;
import com.example.materialsystem.vo.PurchaseOrderVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class PurchaseOrderServiceImpl extends ServiceImpl<PurchaseOrderMapper, PurchaseOrder> implements PurchaseOrderService {

    @Autowired
    private StockService stockService;
    
    @Autowired
    private MaterialService materialService;
    
    @Autowired
    private SupplierService supplierService;

    @Override
    public boolean createOrder(PurchaseOrder order) {
        order.setOrderNo("PO" + System.currentTimeMillis());
        order.setStatus(0);  // 待审核
        return save(order);
    }

    @Override
    public boolean approve(Long id) {
        PurchaseOrder order = getById(id);
        if (order == null || order.getStatus() != 0) {
            return false;
        }
        order.setStatus(1);  // 已审核
        return updateById(order);
    }

    @Override
    @Transactional
    public boolean receive(Long id) {
        PurchaseOrder order = getById(id);
        if (order == null || order.getStatus() != 1) {
            return false;
        }

        // 更新采购单状态
        order.setStatus(2);  // 已入库
        updateById(order);

        // 增加库存（会自动记录流水）
        stockService.increaseStock(order.getMaterialId(), order.getQuantity());

        return true;
    }

    @Override
    public boolean cancel(Long id) {
        PurchaseOrder order = getById(id);
        if (order == null || order.getStatus() != 0) {
            return false;
        }
        order.setStatus(3);  // 已取消
        return updateById(order);
    }
    
    @Override
    public PurchaseOrderVO getDetailById(Long id) {
        PurchaseOrder order = getById(id);
        if (order == null) {
            return null;
        }
        
        PurchaseOrderVO vo = new PurchaseOrderVO();
        BeanUtils.copyProperties(order, vo);
        
        // 查询物料信息
        if (order.getMaterialId() != null) {
            Material material = materialService.getById(order.getMaterialId());
            if (material != null) {
                vo.setMaterialName(material.getName());
                vo.setMaterialSpec(material.getDescription());
                vo.setUnit("个"); // 默认单位，可根据实际情况调整
            }
        }
        
        // 查询供应商信息
        if (order.getSupplierId() != null) {
            Supplier supplier = supplierService.getById(order.getSupplierId());
            if (supplier != null) {
                vo.setSupplierName(supplier.getName());
                vo.setSupplierContact(supplier.getContact());
                vo.setSupplierPhone(supplier.getPhone());
            }
        }
        
        // 计算总金额
        if (order.getPrice() != null && order.getQuantity() != null) {
            vo.setTotalAmount(order.getPrice().multiply(new BigDecimal(order.getQuantity())));
        }
        
        // 设置状态描述
        switch (order.getStatus()) {
            case 0:
                vo.setStatusDesc("待审核");
                break;
            case 1:
                vo.setStatusDesc("已审核");
                break;
            case 2:
                vo.setStatusDesc("已入库");
                break;
            case 3:
                vo.setStatusDesc("已取消");
                break;
            default:
                vo.setStatusDesc("未知");
        }
        
        return vo;
    }
    
    @Override
    public Page<PurchaseOrderVO> pageWithDetails(Page<PurchaseOrder> page) {
        // 先查询采购单分页数据
        Page<PurchaseOrder> orderPage = page(page);
        
        // 转换为 VO 并填充物料和供应商信息
        Page<PurchaseOrderVO> voPage = new Page<>();
        BeanUtils.copyProperties(orderPage, voPage, "records");
        
        List<PurchaseOrderVO> voList = new ArrayList<>();
        for (PurchaseOrder order : orderPage.getRecords()) {
            PurchaseOrderVO vo = new PurchaseOrderVO();
            BeanUtils.copyProperties(order, vo);
            
            // 查询物料信息
            if (order.getMaterialId() != null) {
                Material material = materialService.getById(order.getMaterialId());
                if (material != null) {
                    vo.setMaterialName(material.getName());
                    vo.setMaterialSpec(material.getDescription());
                    vo.setUnit("个"); // 默认单位
                }
            }
            
            // 查询供应商信息
            if (order.getSupplierId() != null) {
                Supplier supplier = supplierService.getById(order.getSupplierId());
                if (supplier != null) {
                    vo.setSupplierName(supplier.getName());
                    vo.setSupplierContact(supplier.getContact());
                    vo.setSupplierPhone(supplier.getPhone());
                }
            }
            
            // 计算总金额
            if (order.getPrice() != null && order.getQuantity() != null) {
                vo.setTotalAmount(order.getPrice().multiply(new BigDecimal(order.getQuantity())));
            }
            
            // 设置状态描述
            switch (order.getStatus()) {
                case 0:
                    vo.setStatusDesc("待审核");
                    break;
                case 1:
                    vo.setStatusDesc("已审核");
                    break;
                case 2:
                    vo.setStatusDesc("已入库");
                    break;
                case 3:
                    vo.setStatusDesc("已取消");
                    break;
                default:
                    vo.setStatusDesc("未知");
            }
            
            voList.add(vo);
        }
        voPage.setRecords(voList);
        
        return voPage;
    }
}