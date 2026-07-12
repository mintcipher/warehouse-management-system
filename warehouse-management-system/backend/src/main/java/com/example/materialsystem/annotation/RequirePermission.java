package com.example.materialsystem.annotation;

import java.lang.annotation.*;

/**
 * 权限校验注解
 * 用于方法级别的权限控制
 */
    @Target({ElementType.METHOD, ElementType.TYPE}) // 可以用于方法或类 
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequirePermission {
    /**
     * 权限标识数组（满足其中一个即可）
     */
    String[] value() default {};
    
    /**
     * 逻辑关系：AND-需要所有权限，OR-满足任一权限
     */
    Logical logical() default Logical.OR;
    
    enum Logical {
        AND, OR
    }
}