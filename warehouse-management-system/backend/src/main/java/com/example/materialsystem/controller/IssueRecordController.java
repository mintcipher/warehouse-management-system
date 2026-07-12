package com.example.materialsystem.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.materialsystem.common.Result;
import com.example.materialsystem.entity.IssueRecord;
import com.example.materialsystem.service.IIssueRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/issue")
public class IssueRecordController {

    @Autowired
    private IIssueRecordService issueRecordService;

    @Autowired
    private HttpServletRequest request;

    @PostMapping("/page")
    public Result<IPage<IssueRecord>> page(@RequestBody Map<String, Object> params) {
        int current = params.get("current") != null ? (int) params.get("current") : 1;
        int size = params.get("size") != null ? (int) params.get("size") : 10;
        String keyword = params.get("keyword") != null ? params.get("keyword").toString() : null;
        
        IPage<IssueRecord> page;
        if (keyword != null && !keyword.isEmpty()) {
            page = issueRecordService.page(current, size, keyword);
        } else {
            page = issueRecordService.page(current, size);
        }
        return Result.success(page);
    }

    @PostMapping("/create")
    public Result<IssueRecord> create(@RequestBody IssueRecord record) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.fail("未获取到当前登录用户信息");
        }

        boolean success = issueRecordService.submitApply(
                userId,
                record.getMaterialId(),
                record.getCount(),
                record.getReason(),
                record.getType()
        );
        if (!success) {
            return Result.fail("提交申请失败");
        }

        record.setUserId(userId);
        return Result.success(record);
    }

    @PutMapping("/approve/{id}")
    public Result<Boolean> approve(@PathVariable Long id) {
        boolean result = issueRecordService.approveIssue(id);
        return Result.success(result);
    }

    @PutMapping("/reject/{id}")
    public Result<Boolean> reject(@PathVariable Long id) {
        boolean result = issueRecordService.rejectIssue(id);
        return Result.success(result);
    }
}