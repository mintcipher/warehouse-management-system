package com.example.materialsystem.entity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
@Data
@TableName("purchase_order")
public class PurchaseOrder {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String orderNo;//订单编号
    private Long supplierId;//供应商ID
    private Long materialId;//物料ID
    private Integer quantity;//采购数量
    private BigDecimal price;//采购单价
    private  Integer status;//订单状态
    private  String remark;//备注
    @TableField(fill=FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill=FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
