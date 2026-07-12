package com.example.materialsystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 库存流水实体类
 * 对应数据库表：stock_flow
 */
@Data
@TableName("stock_flow")
public class StockFlow implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 物料ID
     */
    private Long materialId;

    /**
     * 类型：IN-入库, OUT-出库
     */
    private String type;

    /**
     * 变动数量
     */
    private Integer quantity;

    /**
     * 变动前库存
     */
    private Integer beforeQuantity;

    /**
     * 变动后库存
     */
    private Integer afterQuantity;

    /**
     * 操作人ID
     */
    private Long operatorId;

    /**
     * 操作人姓名
     */
    private String operatorName;

    /**
     * 关联单据号（采购单号/领用单号）
     */
    private String orderNo;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
