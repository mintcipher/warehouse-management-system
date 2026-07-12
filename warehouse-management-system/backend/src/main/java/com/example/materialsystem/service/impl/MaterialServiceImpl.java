package com.example.materialsystem.service.impl;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.materialsystem.entity.Material;
import com.example.materialsystem.mapper.MaterialMapper;
import com.example.materialsystem.service.MaterialService;
import org.springframework.stereotype.Service;
@Service
public class MaterialServiceImpl extends ServiceImpl<MaterialMapper, Material> implements MaterialService {
}