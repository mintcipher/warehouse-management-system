package com.example.materialsystem.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.materialsystem.entity.IssueRecord;

public interface IIssueRecordService extends IService<IssueRecord> {

    IPage<IssueRecord> page(int current, int size);

    IPage<IssueRecord> page(int current, int size, String keyword);

    boolean submitIssue(Long userId, Long materialId, Integer count, String reason);

    boolean submitApply(Long userId, Long materialId, Integer count, String reason, String type);

    boolean approveIssue(Long issueId);

    boolean rejectIssue(Long issueId);
}