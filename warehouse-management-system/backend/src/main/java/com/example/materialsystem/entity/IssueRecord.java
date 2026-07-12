package com.example.materialsystem.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("issue_record")
public class IssueRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long materialId;
    private Integer count;
    private Long userId;
    private String reason;
    private String type;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    
    @TableField(exist = false)
    private String userName;
}