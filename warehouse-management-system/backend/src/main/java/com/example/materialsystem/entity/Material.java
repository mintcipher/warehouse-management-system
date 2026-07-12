package com.example.materialsystem.entity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import javax.validation.constraints.DecimalMin;
import java.time.LocalDateTime;

@Data
@TableName("material")
public class Material {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    @NotBlank(message = "物料名称不能为空")
    @Size(max = 100, message = "物料名称不能超过100个字符")
    private String name;
    
    @Size(max = 50, message = "物料编码不能超过50个字符")
    private String code;
    
    @Size(max = 1000, message = "描述不能超过1000个字符")
    private String description;
    
    @NotNull(message = "单价不能为空")
    @DecimalMin(value = "0.0", message = "单价不能为负数")
    private Double price;
    
    private Integer stock;
    
    @Size(max = 255, message = "图片地址不能超过255个字符")
    private String photoUrl;
    
    private Long supplierId;
    
    @TableField(fill=FieldFill.INSERT)
    private LocalDateTime createTime;
}