package com.example.materialsystem.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.materialsystem.annotation.RequirePermission;
import com.example.materialsystem.common.Result;
import com.example.materialsystem.dto.LoginDTO;
import com.example.materialsystem.entity.User;
import com.example.materialsystem.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/**
 * 用户管理控制器
 */
@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private AuthService authService;

    @Autowired
    private HttpServletRequest request;

    private static final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    /**
     * 分页查询用户 - 仅ADMIN
     */
    @PostMapping("/page")
    @RequirePermission({"user:view"})
    public Result<Page<User>> page(@RequestBody Page<User> page, @RequestParam(required = false) String keyword) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(User::getUsername, keyword)
                   .or()
                   .like(User::getNickname, keyword);
        }
        wrapper.orderByDesc(User::getCreateTime);
        return Result.success(authService.page(page, wrapper));
    }

    /**
     * 新增用户 - 仅ADMIN
     */
    @PostMapping("/add")
    @RequirePermission({"user:add"})
    public Result<Boolean> add(@RequestBody User user) {
        LoginDTO loginDTO = new LoginDTO();
        loginDTO.setUsername(user.getUsername());
        // 传递明文密码，由 AuthService 统一加密
        loginDTO.setPassword(user.getPassword());
        return Result.success(authService.registerUser(loginDTO, user.getNickname(), user.getRole()));
    }

    /**
     * 更新用户 - 仅ADMIN
     */
    @PutMapping("/update")
    @RequirePermission({"user:edit"})
    public Result<Boolean> update(@RequestBody User user) {
        return Result.success(authService.updateById(user));
    }

    /**
     * 删除用户 - 仅ADMIN
     */
    @DeleteMapping("/delete/{id}")
    @RequirePermission({"user:delete"})
    public Result<Boolean> delete(@PathVariable Long id) {
        User user = authService.getById(id);
        if (user == null) {
            return Result.fail("用户不存在");
        }
        if ("ADMIN".equals(user.getRole())) {
            return Result.fail("超级管理员不能被删除");
        }
        return Result.success(authService.removeById(id));
    }

    /**
     * 重置密码 - 仅ADMIN
     */
    @PutMapping("/resetPwd/{id}")
    @RequirePermission({"user:edit"})
    public Result<Boolean> resetPwd(@PathVariable Long id) {
        User user = authService.getById(id);
        if (user == null) {
            return Result.fail("用户不存在");
        }
        if ("ADMIN".equals(user.getRole())) {
            return Result.fail("超级管理员密码不能被重置");
        }
        // 默认密码 123456
        user.setPassword(passwordEncoder.encode("123456"));
        return Result.success(authService.updateById(user));
    }

    /**
     * 切换用户状态 - 仅ADMIN
     */
    @PutMapping("/toggleStatus/{id}")
    @RequirePermission({"user:edit"})
    public Result<Boolean> toggleStatus(@PathVariable Long id) {
        User user = authService.getById(id);
        if (user == null) {
            return Result.fail("用户不存在");
        }
        if ("ADMIN".equals(user.getRole())) {
            return Result.fail("超级管理员不能被禁用");
        }
        user.setStatus("ACTIVE".equals(user.getStatus()) ? "DISABLED" : "ACTIVE");
        return Result.success(authService.updateById(user));
    }

    /**
     * 获取当前登录用户信息
     */
    @GetMapping("/current")
    public Result<User> getCurrentUser() {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.fail("用户未登录");
        }
        
        User user = authService.getById(userId);
        if (user == null) {
            return Result.fail("用户不存在");
        }
        
        // 不返回密码
        user.setPassword(null);
        return Result.success(user);
    }

    /**
     * 用户修改自己的密码
     */
    @PutMapping("/changePwd")
    public Result<Boolean> changePassword(@RequestBody ChangePwdRequest changePwdRequest) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.fail("用户未登录");
        }
        
        User user = authService.getById(userId);
        if (user == null) {
            return Result.fail("用户不存在");
        }
        
        // 校验旧密码
        String oldPassword = changePwdRequest.getOldPassword();
        String newPassword = changePwdRequest.getNewPassword();
        
        if (!StringUtils.hasText(oldPassword) || !StringUtils.hasText(newPassword)) {
            return Result.fail("旧密码和新密码不能为空");
        }
        
        if (newPassword.length() < 6) {
            return Result.fail("新密码长度不能少于6位");
        }
        
        // 验证旧密码
        boolean passwordMatches;
        if (user.getPassword().startsWith("$2a$")) {
            passwordMatches = passwordEncoder.matches(oldPassword, user.getPassword());
        } else {
            passwordMatches = user.getPassword().equals(oldPassword);
        }
        
        if (!passwordMatches) {
            return Result.fail("旧密码错误");
        }
        
        // 更新新密码
        user.setPassword(passwordEncoder.encode(newPassword));
        authService.updateById(user);
        
        return Result.success(true);
    }

    /**
     * 用户修改个人信息
     */
    @PutMapping("/updateProfile")
    public Result<Boolean> updateProfile(@RequestBody User userUpdate) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.fail("用户未登录");
        }
        
        User user = authService.getById(userId);
        if (user == null) {
            return Result.fail("用户不存在");
        }
        
        // 只允许修改部分字段
        if (StringUtils.hasText(userUpdate.getNickname())) {
            user.setNickname(userUpdate.getNickname());
        }
        if (StringUtils.hasText(userUpdate.getPhone())) {
            user.setPhone(userUpdate.getPhone());
        }
        
        return Result.success(authService.updateById(user));
    }
}

/**
 * 修改密码请求体
 */
class ChangePwdRequest {
    private String oldPassword;
    private String newPassword;
    
    public String getOldPassword() {
        return oldPassword;
    }
    
    public void setOldPassword(String oldPassword) {
        this.oldPassword = oldPassword;
    }
    
    public String getNewPassword() {
        return newPassword;
    }
    
    public void setNewPassword(String newPassword) {
        this.newPassword = newPassword;
    }
}
