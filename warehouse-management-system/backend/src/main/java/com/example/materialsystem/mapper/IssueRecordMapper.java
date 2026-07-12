package com.example.materialsystem.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.materialsystem.entity.IssueRecord;
import org.apache.ibatis.annotations.Mapper;

/**
 * 领用记录 Mapper 接口
 */
@Mapper
public interface IssueRecordMapper extends BaseMapper<IssueRecord> {
    // 可以在这里添加自定义查询，例如“查询某人的所有领用记录”
}