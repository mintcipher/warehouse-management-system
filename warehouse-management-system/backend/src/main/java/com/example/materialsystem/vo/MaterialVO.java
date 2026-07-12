package com.example.materialsystem.vo;

import com.example.materialsystem.entity.Material;
import lombok.Data;

/**
 * 物料VO - 用于前端展示，包含供应商名称
 */
@Data
public class MaterialVO extends Material {
    private String supplierName;
}
