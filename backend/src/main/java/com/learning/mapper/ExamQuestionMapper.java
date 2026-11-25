package com.learning.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.learning.entity.ExamQuestion;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 考试题目关联Mapper
 */
@Mapper
public interface ExamQuestionMapper extends BaseMapper<ExamQuestion> {

    /**
     * 根据考试ID删除关联
     */
    int deleteByExamId(@Param("examId") Long examId);

    /**
     * 批量插入考试题目关联
     */
    int batchInsert(@Param("examId") Long examId, @Param("questionIds") Long[] questionIds);
}








