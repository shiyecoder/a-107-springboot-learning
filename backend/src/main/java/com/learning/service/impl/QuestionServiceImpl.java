package com.learning.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.learning.common.PageResult;
import com.learning.entity.Question;
import com.learning.mapper.QuestionMapper;
import com.learning.service.QuestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Service
@RequiredArgsConstructor
public class QuestionServiceImpl extends ServiceImpl<QuestionMapper, Question> implements QuestionService {

    private final QuestionMapper questionMapper;

    @Override
    public PageResult<Question> selectQuestionPage(Question question, Integer pageNum, Integer pageSize) {
        Page<Question> page = new Page<>(pageNum, pageSize);
        IPage<Question> result = questionMapper.selectQuestionPage(page, question);
        return PageResult.of(result);
    }

    @Override
    public List<Question> selectQuestionsByExamId(Long examId) {
        return questionMapper.selectQuestionsByExamId(examId);
    }

    @Override
    public boolean insertQuestion(Question question) {
        question.setCreateTime(LocalDateTime.now());
        question.setUpdateTime(LocalDateTime.now());
        question.setDelFlag(0);
        return save(question);
    }

    @Override
    public boolean updateQuestion(Question question) {
        question.setUpdateTime(LocalDateTime.now());
        return updateById(question);
    }

    @Override
    public boolean deleteQuestion(Long id) {
        return removeById(id);
    }

    @Override
    public boolean batchDeleteQuestion(Long[] ids) {
        return removeByIds(Arrays.asList(ids));
    }
}


