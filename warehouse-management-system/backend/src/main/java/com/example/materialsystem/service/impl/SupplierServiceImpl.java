package com.example.materialsystem.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.materialsystem.entity.Supplier;
import com.example.materialsystem.mapper.SupplierMapper;
import com.example.materialsystem.service.SupplierService;
import org.springframework.stereotype.Service;
@Service
public class SupplierServiceImpl extends ServiceImpl<SupplierMapper, Supplier> implements SupplierService {
}
