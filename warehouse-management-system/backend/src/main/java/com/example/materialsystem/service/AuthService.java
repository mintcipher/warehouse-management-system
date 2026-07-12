package com.example.materialsystem.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.materialsystem.util.JwtUtil;
import com.example.materialsystem.entity.Role;
import com.example.materialsystem.entity.User;
import com.example.materialsystem.entity.UserRole;
import com.example.materialsystem.mapper.RoleMapper;
import com.example.materialsystem.mapper.UserMapper;
import com.example.materialsystem.mapper.UserRoleMapper;
import com.example.materialsystem.dto.LoginDTO;
import com.example.materialsystem.vo.LoginVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService extends ServiceImpl<UserMapper, User> {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private UserRoleMapper userRoleMapper;

    @Autowired
    private RoleMapper roleMapper;

    @Autowired
    private JwtUtil jwtUtil;
    
    // BCrypt密码加密器
    private static final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    // 核心登录逻辑（无重复：仅调用 JwtUtil 生成 Token）
    public LoginVO login(LoginDTO loginDTO){
        // 1. 根据账号查询用户
        QueryWrapper<User> userWrapper = new QueryWrapper<>();
        userWrapper.eq("username",loginDTO.getUsername());
        User user = userMapper.selectOne(userWrapper);

        // 2. 校验账号密码合法性
        if(user == null){
            throw new RuntimeException("账号或密码错误");
        }
        
        // 判断密码是否已加密（通过检查是否以$2a$开头）
        boolean isEncoded = user.getPassword().startsWith("$2a$");
        
        // 如果密码已加密，使用BCrypt验证；否则使用明文比对（兼容旧数据）
        boolean passwordMatches;
        if (isEncoded) {
            passwordMatches = passwordEncoder.matches(loginDTO.getPassword(), user.getPassword());
        } else {
            passwordMatches = user.getPassword().equals(loginDTO.getPassword());
        }
        
        if(!passwordMatches){
            throw new RuntimeException("账号或密码错误");
        }

        // 3. 获取用户角色（优先使用 user 表的 role 字段，其次从 user_role 表查询）
        String roleCode = user.getRole();
        
        // 如果 user 表没有 role 字段值，则从 user_role 表查询
        if (roleCode == null || roleCode.isEmpty()) {
            QueryWrapper<UserRole> roleWrapper = new QueryWrapper<>();
            roleWrapper.eq("user_id",user.getId());
            UserRole userRole = userRoleMapper.selectOne(roleWrapper);
            if (userRole != null) {
                Role role = roleMapper.selectById(userRole.getRoleId());
                if (role != null) {
                    roleCode = role.getCode();
                }
            }
        }
        
        // 如果仍然没有角色，抛出异常
        if (roleCode == null || roleCode.isEmpty()) {
            throw new RuntimeException("用户未分配角色，无法登录");
        }

        // 4. 统一调用 JwtUtil 生成 Token（去重核心：唯一 Token 生成入口）
        String token = jwtUtil.generateToken(user.getId(), roleCode);

        // 5. 封装结果返回前端
        return new LoginVO(token, user.getUsername(), roleCode, user.getId());
    }

    @Transactional
    public void register(LoginDTO loginDTO) {
        // 调用完整的注册方法，支持角色和昵称
        String nickname = loginDTO.getNickname() != null ? loginDTO.getNickname() : loginDTO.getUsername();
        String role = loginDTO.getRole() != null ? loginDTO.getRole() : "ENGINEER";
        registerUser(loginDTO, nickname, role);
    }

    /**
     * 注册用户（带昵称和角色）
     */
    @Transactional
    public Boolean registerUser(LoginDTO loginDTO, String nickname, String role) {
        // 1. 检查用户名是否已存在
        QueryWrapper<User> userWrapper = new QueryWrapper<>();
        userWrapper.eq("username", loginDTO.getUsername());
        if (userMapper.selectCount(userWrapper) > 0) {
            throw new RuntimeException("用户名已存在");
        }

        // 2. 创建新用户
        User user = new User();
        user.setUsername(loginDTO.getUsername());
        // 使用BCrypt加密密码
        user.setPassword(passwordEncoder.encode(loginDTO.getPassword()));
        user.setNickname(nickname);
        user.setRole(role != null ? role : "ENGINEER");
        user.setStatus("ACTIVE");
        userMapper.insert(user);

        // 3. 分配角色
        if (role != null) {
            QueryWrapper<Role> roleWrapper = new QueryWrapper<>();
            roleWrapper.eq("code", role);
            Role dbRole = roleMapper.selectOne(roleWrapper);
            if (dbRole != null) {
                UserRole userRole = new UserRole();
                userRole.setUserId(user.getId());
                userRole.setRoleId(dbRole.getId());
                userRoleMapper.insert(userRole);
            }
        }

        return true;
    }
}