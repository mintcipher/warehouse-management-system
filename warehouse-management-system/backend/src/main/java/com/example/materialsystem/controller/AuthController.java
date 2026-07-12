package com.example.materialsystem.controller;

import com.example.materialsystem.common.Result;
import com.example.materialsystem.util.JwtUtil;
import com.example.materialsystem.dto.LoginDTO;
import com.example.materialsystem.service.AuthService;
import com.example.materialsystem.vo.LoginVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @Autowired
    private JwtUtil jwtUtil;

    // 1. 登录接口（保留原有逻辑，已基于 JwtUtil 生成 Token，无重复）
    @PostMapping("/login")
    public Result login(@RequestBody @Valid LoginDTO loginDTO){
        try {
            LoginVO vo = authService.login(loginDTO);
            return Result.success(vo);
        } catch (RuntimeException e) {
            return Result.unauthorized(e.getMessage());
        }
    }

    // 2. 注册接口
    @PostMapping("/register")
    public Result register(@RequestBody LoginDTO loginDTO) {
        try {
            authService.register(loginDTO);
            return Result.success("注册成功");
        } catch (RuntimeException e) {
            return Result.fail(e.getMessage());
        }
    }

    // 3. 登出接口（前端销毁 Token 即可，后端无需逻辑）
    @PostMapping("/logout")
    public Result logout(){
        return Result.success("登出成功");
    }

    // 4. Token 刷新接口（去重：仅调用 JwtUtil，无重复解析）
    @PostMapping("/refresh")
    public Result refreshToken(@RequestHeader String token){
        try {
            Long userId = jwtUtil.getUserId(token);
            String role = jwtUtil.getUserRole(token);
            String newToken = jwtUtil.generateToken(userId, role);
            return Result.success(newToken);
        } catch (Exception e) {
            return Result.fail("Token刷新失败：" + e.getMessage());
        }
    }
}