package com.example.materialsystem.dto;
import lombok.Data;
import javax.validation.constraints.NotBlank;

@Data
public class LoginDTO {
    // 接收前端传来的账号密码
    @NotBlank(message = "用户名不能为空")
    private String username;
    
    @NotBlank(message = "密码不能为空")
    private String password;
    
    // 注册时可选的角色和昵称
    private String role;
    private String nickname;
    private String phone;
}