package com.example.materialsystem.dto;
import  lombok.Data;
import  java.math.BigDecimal;
@Data
public class PurchaseOrderDTO {
    private Long supplierId;
    private Long materialId;
    private Integer quantity;
    private BigDecimal price;
    private String remark;
}
