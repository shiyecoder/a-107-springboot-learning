package com.learning.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.learning.entity.LearnRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 学习记录Mapper
 */
@Mapper
public interface LearnRecordMapper extends BaseMapper<LearnRecord> {

    /**
     * 分页查询学习记录
     */
    IPage<LearnRecord> selectRecordPage(Page<LearnRecord> page, @Param("userId") Long userId, @Param("courseId") Long courseId);
}








