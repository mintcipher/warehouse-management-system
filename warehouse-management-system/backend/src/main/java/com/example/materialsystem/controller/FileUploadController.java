package com.example.materialsystem.controller;
import com.example.materialsystem.common.Result;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

@RestController
public class FileUploadController {

    // 本地存储路径（建议抽成配置）
    private final String UPLOAD_DIR = System.getProperty("user.dir") + "/uploads/";

    @PostMapping("/upload/photo")
    public Result<String> uploadPhoto(@RequestParam("file") MultipartFile file) throws IOException {
        // 1. 校验文件（类型、大小）
        if (file.isEmpty() || !file.getContentType().startsWith("image/")) {
            return Result.fail("文件为空或不是图片");
        }
        
        // 2. 校验文件大小（5MB）
        if (file.getSize() > 5 * 1024 * 1024) {
            return Result.fail("图片大小不能超过5MB");
        }

        // 3. 生成唯一文件名（避免重复）
        String originalFilename = file.getOriginalFilename();
        String suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
        String newFileName = UUID.randomUUID().toString() + suffix;

        // 4. 创建目录（按日期分目录，可选）
        File dir = new File(UPLOAD_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        // 5. 保存文件到本地
        File destFile = new File(dir, newFileName);
        file.transferTo(destFile);

        // 6. 生成可访问的URL（返回相对路径，前端根据环境拼接）
        String photoUrl = "/uploads/" + newFileName;

        return Result.success(photoUrl);
    }
}