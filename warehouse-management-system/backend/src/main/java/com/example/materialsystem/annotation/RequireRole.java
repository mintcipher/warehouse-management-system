package com.example.materialsystem.annotation;

import java.lang.annotation.*;
/**
 * 角色校验注解
 * 用于方法级别的角色控制
 */
@Target({ElementType.METHOD, ElementType.TYPE}) // 可以用于方法或类
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequireRole {
    String[] value() default {};
}