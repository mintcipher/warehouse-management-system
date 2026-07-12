package com.example.materialsystem.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.materialsystem.annotation.RequirePermission;
import com.example.materialsystem.annotation.RequireRole;
import com.example.materialsystem.common.Result;
import com.example.materialsystem.entity.Material;
import com.example.materialsystem.entity.Stock;
import com.example.materialsystem.entity.Supplier;
import com.example.materialsystem.service.MaterialService;
import com.example.materialsystem.service.StockService;
import com.example.materialsystem.service.SupplierService;
import com.example.materialsystem.vo.MaterialVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/material")
public class MaterialController {

    @Autowired
    private MaterialService materialService;
    
    @Autowired
    private SupplierService supplierService;
    
    @Autowired
    private StockService stockService;

    // 本地存储路径
    private final String UPLOAD_DIR = System.getProperty("user.dir") + "/uploads/";

    // 分页查询：所有登录用户都可访问，工程师看不到价格字段
    @PostMapping("/page")
    @RequirePermission({"material:view"})
    public Result<Page<MaterialVO>> page(@RequestBody Page<Material> page, HttpServletRequest request) {
        Page<Material> resultPage = materialService.page(page);
        
        // 转换为VO并填充供应商名称和实际库存
        Page<MaterialVO> voPage = new Page<>();
        BeanUtils.copyProperties(resultPage, voPage, "records");
        
        List<MaterialVO> voList = new ArrayList<>();
        for (Material material : resultPage.getRecords()) {
            MaterialVO vo = new MaterialVO();
            BeanUtils.copyProperties(material, vo);
            
            // 根据supplierId查询供应商名称
            if (material.getSupplierId() != null) {
                Supplier supplier = supplierService.getById(material.getSupplierId());
                if (supplier != null) {
                    vo.setSupplierName(supplier.getName());
                }
            }
            
            // 从 stock 表获取实际库存
            Stock stock = stockService.getByMaterialId(material.getId());
            if (stock != null) {
                vo.setStock(stock.getQuantity());
            } else {
                vo.setStock(0); // 如果没有库存记录，默认为0
            }
            
            voList.add(vo);
        }
        voPage.setRecords(voList);
        
        // 根据用户角色处理价格字段的显示逻辑
        String role = (String) request.getAttribute("role");
        if ("ENGINEER".equals(role)) {
            // 工程师角色不能看到价格，将价格字段设置为null
            for (MaterialVO vo : voPage.getRecords()) {
                vo.setPrice(null);
            }
        }
        
        return Result.success(voPage);
    }

    // 获取物料详情：所有登录用户都可访问
    @GetMapping("/detail/{id}")
    @RequirePermission({"material:view"})
    public Result<MaterialVO> detail(@PathVariable Long id, HttpServletRequest request) {
        Material material = materialService.getById(id);
        if (material == null) {
            return Result.fail("物料不存在");
        }
        
        // 转换为VO并填充供应商名称和实际库存
        MaterialVO vo = new MaterialVO();
        BeanUtils.copyProperties(material, vo);
        
        if (material.getSupplierId() != null) {
            Supplier supplier = supplierService.getById(material.getSupplierId());
            if (supplier != null) {
                vo.setSupplierName(supplier.getName());
            }
        }
        
        // 从 stock 表获取实际库存
        Stock stock = stockService.getByMaterialId(material.getId());
        if (stock != null) {
            vo.setStock(stock.getQuantity());
        } else {
            vo.setStock(0);
        }
        
        // 根据用户角色处理价格字段的显示逻辑
        String role = (String) request.getAttribute("role");
        if ("ENGINEER".equals(role)) {
            // 工程师角色不能看到价格，将价格字段设置为null
            vo.setPrice(null);
        }
        
        return Result.success(vo);
    }

    // 新增物料：ADMIN 或 BUYER
    @PostMapping("/add")
    @RequirePermission({"material:add"})
    public Result<Boolean> add(@RequestBody @Valid Material material) {
        boolean saved = materialService.save(material);
    if (saved) {
        // 自动初始化库存记录（数量为0），让它在库存看板显示
        Stock stock = new Stock();
        stock.setMaterialId(material.getId());
        stock.setQuantity(0);
        stockService.save(stock);
    }
    return Result.success(saved);
    }

    // 更新物料：ADMIN 或 BUYER
    @PutMapping("/update")
    @RequirePermission({"material:edit"})
    public Result<Boolean> update(@RequestBody @Valid Material material) {
        return Result.success(materialService.updateById(material));
    }

    // 删除物料：仅 ADMIN
    @DeleteMapping("/delete/{id}")
    @RequirePermission({"material:delete"})
    public Result<Boolean> delete(@PathVariable Long id) {
        return Result.success(materialService.removeById(id));
    }

    // 物料照片上传：ADMIN 或 BUYER
    @PostMapping("/upload/photo")
    @RequirePermission({"material:edit", "material:add"})
    public Result<String> uploadPhoto(@RequestParam("file") MultipartFile file) throws IOException {
        // 1. 校验文件（类型、大小）
        if (file.isEmpty() || !file.getContentType().startsWith("image/")) {
            return Result.fail("文件为空或不是图片");
        }

        // 2. 生成唯一文件名（避免重复）
        String originalFilename = file.getOriginalFilename();
        String suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
        String newFileName = UUID.randomUUID().toString() + suffix;

        // 3. 创建目录
        File dir = new File(UPLOAD_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        // 4. 保存文件到本地
        File destFile = new File(dir, newFileName);
        file.transferTo(destFile);

        // 5. 生成可访问的URL（返回相对路径，前端根据环境拼接）
        String photoUrl = "/uploads/" + newFileName;

        return Result.success(photoUrl);
    }
}