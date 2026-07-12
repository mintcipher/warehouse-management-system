package com.example.materialsystem.vo;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LoginVO {
    // 返回给前端：令牌、用户名、角色信息
    private String token;
    private String username;
    private String role;
    private Long userId;
}