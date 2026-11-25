package com.learning.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.learning.entity.Question;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 试题Mapper
 */
@Mapper
public interface QuestionMapper extends BaseMapper<Question> {

    /**
     * 分页查询试题列表
     */
    IPage<Question> selectQuestionPage(Page<Question> page, @Param("question") Question question);

    /**
     * 根据考试ID查询试题列表
     */
    List<Question> selectQuestionsByExamId(@Param("examId") Long examId);
}








