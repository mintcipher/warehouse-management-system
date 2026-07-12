package com.example.materialsystem;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(exclude = {
        org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration.class,
        org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration.class
})
@MapperScan("com.example.materialsystem.mapper") // 必须加这一行
public class MaterialSystemApplication {
    public static void main(String[] args) {
        SpringApplication.run(MaterialSystemApplication.class, args);
    }
}