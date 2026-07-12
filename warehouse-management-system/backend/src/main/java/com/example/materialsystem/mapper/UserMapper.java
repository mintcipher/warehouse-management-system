package com.example.materialsystem.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.materialsystem.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}