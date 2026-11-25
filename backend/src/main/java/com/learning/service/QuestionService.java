package com.learning.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.learning.common.PageResult;
import com.learning.entity.Question;

import java.util.List;

/**
 * 试题Service接口
 */
public interface QuestionService extends IService<Question> {

    /**
     * 分页查询试题列表
     */
    PageResult<Question> selectQuestionPage(Question question, Integer pageNum, Integer pageSize);

    /**
     * 根据考试ID查询试题列表
     */
    List<Question> selectQuestionsByExamId(Long examId);

    /**
     * 新增试题
     */
    boolean insertQuestion(Question question);

    /**
     * 修改试题
     */
    boolean updateQuestion(Question question);

    /**
     * 删除试题
     */
    boolean deleteQuestion(Long id);

    /**
     * 批量删除试题
     */
    boolean batchDeleteQuestion(Long[] ids);
}








