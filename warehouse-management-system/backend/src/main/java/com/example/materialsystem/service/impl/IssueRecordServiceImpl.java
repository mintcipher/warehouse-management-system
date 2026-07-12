package com.example.materialsystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.materialsystem.entity.IssueRecord;
import com.example.materialsystem.entity.Stock;
import com.example.materialsystem.entity.User;
import com.example.materialsystem.mapper.IssueRecordMapper;
import com.example.materialsystem.mapper.UserMapper;
import com.example.materialsystem.service.IIssueRecordService;
import com.example.materialsystem.service.StockService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class IssueRecordServiceImpl extends ServiceImpl<IssueRecordMapper, IssueRecord> implements IIssueRecordService {

    private static final int STATUS_APPLYING = 0;
    private static final int STATUS_DONE = 1;
    private static final int STATUS_REJECTED = 2;

    private static final String TYPE_IN = "IN";
    private static final String TYPE_OUT = "OUT";

    @Autowired
    private StockService stockService;

    @Autowired
    private UserMapper userMapper;

    @Override
    public IPage<IssueRecord> page(int current, int size) {
        IPage<IssueRecord> page = new Page<>(current, size);
        LambdaQueryWrapper<IssueRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(IssueRecord::getCreateTime);

        IPage<IssueRecord> result = baseMapper.selectPage(page, wrapper);
        fillUserName(result.getRecords());

        return result;
    }

    @Override
    public IPage<IssueRecord> page(int current, int size, String keyword) {
        IPage<IssueRecord> page = new Page<>(current, size);
        LambdaQueryWrapper<IssueRecord> wrapper = new LambdaQueryWrapper<>();

        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(IssueRecord::getReason, keyword);
        }

        wrapper.orderByDesc(IssueRecord::getCreateTime);

        IPage<IssueRecord> result = baseMapper.selectPage(page, wrapper);
        fillUserName(result.getRecords());

        return result;
    }

    private void fillUserName(List<IssueRecord> records) {
        for (IssueRecord record : records) {
            if (record.getUserId() != null) {
                User user = userMapper.selectById(record.getUserId());
                if (user != null) {
                    String name = user.getNickname();
                    if (name == null || name.isEmpty()) {
                        name = user.getUsername();
                    }
                    record.setUserName(name);
                } else {
                    record.setUserName("用户" + record.getUserId());
                }
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean submitIssue(Long userId, Long materialId, Integer count, String reason) {
        return submitApply(userId, materialId, count, reason, TYPE_OUT);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean submitApply(Long userId, Long materialId, Integer count, String reason, String type) {
        validateApplyArgs(userId, materialId, count, type);

        IssueRecord issueRecord = new IssueRecord();
        issueRecord.setUserId(userId);
        issueRecord.setMaterialId(materialId);
        issueRecord.setCount(count);
        issueRecord.setType(type);
        issueRecord.setStatus(STATUS_APPLYING);
        issueRecord.setReason(reason);

        return this.save(issueRecord);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean approveIssue(Long issueId) {
        IssueRecord issueRecord = getAndValidatePendingIssue(issueId);

        boolean success;
        if (TYPE_OUT.equals(issueRecord.getType())) {
            success = stockService.deductStock(issueRecord.getMaterialId(), issueRecord.getCount());
        } else {
            success = stockService.increaseStock(issueRecord.getMaterialId(), issueRecord.getCount());
        }

        if (!success) {
            throw new RuntimeException(TYPE_OUT.equals(issueRecord.getType()) ? "库存扣减失败" : "库存增加失败");
        }

        issueRecord.setStatus(STATUS_DONE);
        return this.updateById(issueRecord);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean rejectIssue(Long issueId) {
        IssueRecord issueRecord = getAndValidatePendingIssue(issueId);
        issueRecord.setStatus(STATUS_REJECTED);
        return this.updateById(issueRecord);
    }

    private IssueRecord getAndValidatePendingIssue(Long issueId) {
        if (issueId == null) {
            throw new RuntimeException("申请记录ID不能为空");
        }

        IssueRecord issueRecord = this.getById(issueId);
        if (issueRecord == null) {
            throw new RuntimeException("申请记录不存在");
        }
        if (issueRecord.getStatus() == null || issueRecord.getStatus() != STATUS_APPLYING) {
            throw new RuntimeException("当前申请记录不是申请中状态，不能操作");
        }
        return issueRecord;
    }

    private void validateApplyArgs(Long userId, Long materialId, Integer count, String type) {
        if (userId == null) {
            throw new RuntimeException("申请人ID不能为空");
        }
        if (materialId == null) {
            throw new RuntimeException("物料ID不能为空");
        }
        if (count == null || count <= 0) {
            throw new RuntimeException("申请数量必须大于0");
        }
        if (type == null || (!TYPE_IN.equals(type) && !TYPE_OUT.equals(type))) {
            throw new RuntimeException("申请类型必须是 IN 或 OUT");
        }

        if (TYPE_OUT.equals(type)) {
            Stock stock = stockService.getByMaterialId(materialId);
            if (stock == null || stock.getQuantity() == null || stock.getQuantity() < count) {
                throw new RuntimeException("库存不足，当前库存: " + (stock != null && stock.getQuantity() != null ? stock.getQuantity() : 0));
            }
        }
    }
}