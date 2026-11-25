package com.learning.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.learning.entity.ExamRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 考试记录Mapper
 */
@Mapper
public interface ExamRecordMapper extends BaseMapper<ExamRecord> {

    /**
     * 分页查询考试记录
     */
    IPage<ExamRecord> selectRecordPage(Page<ExamRecord> page, @Param("record") ExamRecord record);

    /**
     * 统计用户已完成的课程作业数
     */
    Long countCompletedHomeworks(@Param("userId") Long userId, @Param("courseId") Long courseId);

    /**
     * 查询课程作业完成记录
     */
    List<ExamRecord> selectHomeworkCompletionRecords(@Param("userId") Long userId, @Param("courseId") Long courseId);
}








