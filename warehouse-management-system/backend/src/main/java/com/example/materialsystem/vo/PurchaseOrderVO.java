package com.example.materialsystem.vo;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class PurchaseOrderVO {
    private Long id;
    private String orderNo;
    private Long supplierId;
    private String supplierName;     // 供应商名称（联查）
    private String supplierContact;  // 供应商联系人
    private String supplierPhone;    // 供应商电话
    private Long materialId;
    private String materialName;     // 物料名称（联查）
    private String materialSpec;     // 物料规格
    private String unit;             // 单位
    private Integer quantity;
    private BigDecimal price;
    private BigDecimal totalAmount;  // 总金额
    private Integer status;
    private String statusDesc;        // 状态描述
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private LocalDateTime inStockTime; // 入库时间
}
