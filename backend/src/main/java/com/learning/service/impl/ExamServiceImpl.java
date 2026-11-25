package com.learning.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.learning.common.PageResult;
import com.learning.entity.Exam;
import com.learning.entity.Question;
import com.learning.mapper.ExamMapper;
import com.learning.mapper.ExamQuestionMapper;
import com.learning.mapper.QuestionMapper;
import com.learning.service.ExamService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ExamServiceImpl extends ServiceImpl<ExamMapper, Exam> implements ExamService {

    private final ExamMapper examMapper;
    private final ExamQuestionMapper examQuestionMapper;
    private final QuestionMapper questionMapper;

    @Override
    public PageResult<Exam> selectExamPage(Exam exam, Integer pageNum, Integer pageSize) {
        Page<Exam> page = new Page<>(pageNum, pageSize);
        IPage<Exam> result = examMapper.selectExamPage(page, exam);
        return PageResult.of(result);
    }

    @Override
    public Exam selectExamById(Long id) {
        Exam exam = examMapper.selectExamById(id);
        if (exam != null) {
            List<Question> questions = questionMapper.selectQuestionsByExamId(id);
            exam.setQuestions(questions);
        }
        return exam;
    }

    @Override
    public boolean insertExam(Exam exam) {
        exam.setStatus(0);
        exam.setCreateTime(LocalDateTime.now());
        exam.setUpdateTime(LocalDateTime.now());
        exam.setDelFlag(0);
        return save(exam);
    }

    @Override
    public boolean updateExam(Exam exam) {
        exam.setUpdateTime(LocalDateTime.now());
        return updateById(exam);
    }

    @Override
    public boolean deleteExam(Long id) {
        examQuestionMapper.deleteByExamId(id);
        return removeById(id);
    }

    @Override
    public boolean publishExam(Long id) {
        Exam exam = new Exam();
        exam.setId(id);
        exam.setStatus(1);
        exam.setUpdateTime(LocalDateTime.now());
        return updateById(exam);
    }

    @Override
    public boolean endExam(Long id) {
        Exam exam = new Exam();
        exam.setId(id);
        exam.setStatus(2);
        exam.setUpdateTime(LocalDateTime.now());
        return updateById(exam);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean setExamQuestions(Long examId, Long[] questionIds) {
        examQuestionMapper.deleteByExamId(examId);
        if (questionIds != null && questionIds.length > 0) {
            examQuestionMapper.batchInsert(examId, questionIds);
        }
        return true;
    }

    @Override
    public List<Exam> selectPublishedHomeworksByCourseId(Long courseId) {
        return list(new LambdaQueryWrapper<Exam>()
                .eq(Exam::getCourseId, courseId)
                .eq(Exam::getExamType, 4)
                .eq(Exam::getStatus, 1)
                .eq(Exam::getDelFlag, 0)
                .orderByDesc(Exam::getCreateTime));
    }

    @Override
    public long countPublishedHomeworks(Long courseId) {
        return count(new LambdaQueryWrapper<Exam>()
                .eq(Exam::getCourseId, courseId)
                .eq(Exam::getExamType, 4)
                .eq(Exam::getStatus, 1)
                .eq(Exam::getDelFlag, 0));
    }
}


