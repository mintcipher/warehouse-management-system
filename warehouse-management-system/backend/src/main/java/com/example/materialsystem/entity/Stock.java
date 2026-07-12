package com.example.materialsystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.Version;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 库存实体类
 * 对应数据库表：stock
 */
@Data // Lombok 注解，自动生成 getter/setter/toString
@TableName("stock") // 指定对应的数据库表名
public class Stock implements Serializable {

    private Long id;

    /**
     * 物料ID
     */
    private Long materialId;

    /**
     * 当前库存数量
     */
    private Integer quantity;

    /**
     * 乐观锁版本号
        * 配合 MyBatis-Plus 乐观锁插件使用，用于防止并发修改冲突
     */
        @Version
    private Integer version;

    /**
     * 创建时间
     * 数据库通常会自动处理，这里仅作映射
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}