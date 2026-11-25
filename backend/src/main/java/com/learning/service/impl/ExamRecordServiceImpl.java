package com.learning.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.learning.common.PageResult;
import com.learning.common.ResultCode;
import com.learning.entity.Exam;
import com.learning.entity.ExamRecord;
import com.learning.entity.Question;
import com.learning.exception.BusinessException;
import com.learning.mapper.ExamMapper;
import com.learning.mapper.ExamRecordMapper;
import com.learning.mapper.QuestionMapper;
import com.learning.service.ExamRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ExamRecordServiceImpl extends ServiceImpl<ExamRecordMapper, ExamRecord> implements ExamRecordService {

    private final ExamRecordMapper recordMapper;
    private final ExamMapper examMapper;
    private final QuestionMapper questionMapper;

    @Override
    public PageResult<ExamRecord> selectRecordPage(ExamRecord record, Integer pageNum, Integer pageSize) {
        Page<ExamRecord> page = new Page<>(pageNum, pageSize);
        IPage<ExamRecord> result = recordMapper.selectRecordPage(page, record);
        return PageResult.of(result);
    }

    @Override
    public ExamRecord startExam(Long userId, Long examId) {
        if (!canTakeExam(userId, examId)) {
            throw new BusinessException("无法参加此考试");
        }
        
        ExamRecord record = new ExamRecord();
        record.setUserId(userId);
        record.setExamId(examId);
        record.setStartTime(LocalDateTime.now());
        record.setStatus(0);
        record.setCreateTime(LocalDateTime.now());
        record.setUpdateTime(LocalDateTime.now());
        save(record);
        return record;
    }

    @Override
    public ExamRecord submitExam(Long recordId, String userAnswers) {
        ExamRecord record = getById(recordId);
        if (record == null) {
            throw new BusinessException(ResultCode.DATA_NOT_FOUND);
        }
        if (record.getStatus() != 0) {
            throw new BusinessException("考试已提交");
        }
        
        record.setUserAnswers(userAnswers);
        record.setSubmitTime(LocalDateTime.now());
        
        // 自动批改客观题
        int totalScore = calculateScore(record.getExamId(), userAnswers);
        Exam exam = examMapper.selectById(record.getExamId());
        
        record.setScore(totalScore);
        record.setIsPass(totalScore >= exam.getPassScore() ? 1 : 0);
        record.setStatus(2);
        record.setUpdateTime(LocalDateTime.now());
        updateById(record);
        
        return record;
    }

    @Override
    public ExamRecord getRecordDetail(Long recordId) {
        return getById(recordId);
    }

    @Override
    public boolean canTakeExam(Long userId, Long examId) {
        Exam exam = examMapper.selectById(examId);
        if (exam == null || exam.getStatus() != 1) {
            return false;
        }
        
        LocalDateTime now = LocalDateTime.now();
        if (exam.getStartTime() != null && now.isBefore(exam.getStartTime())) {
            return false;
        }
        if (exam.getEndTime() != null && now.isAfter(exam.getEndTime())) {
            return false;
        }
        
        if (exam.getAttemptLimit() > 0) {
            long attempts = count(new LambdaQueryWrapper<ExamRecord>()
                    .eq(ExamRecord::getUserId, userId)
                    .eq(ExamRecord::getExamId, examId)
                    .ne(ExamRecord::getStatus, 0));
            if (attempts >= exam.getAttemptLimit()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public long countCompletedHomeworks(Long userId, Long courseId) {
        Long count = recordMapper.countCompletedHomeworks(userId, courseId);
        return count != null ? count : 0L;
    }

    @Override
    public Map<Long, ExamRecord> getHomeworkCompletionMap(Long userId, Long courseId) {
        List<ExamRecord> records = recordMapper.selectHomeworkCompletionRecords(userId, courseId);
        if (records == null || records.isEmpty()) {
            return Collections.emptyMap();
        }
        return records.stream().collect(Collectors.toMap(ExamRecord::getExamId, Function.identity(), (left, right) -> left));
    }

    private int calculateScore(Long examId, String userAnswers) {
        List<Question> questions = questionMapper.selectQuestionsByExamId(examId);
        Map<String, Object> answers = JSON.parseObject(userAnswers);
        int totalScore = 0;
        
        for (Question question : questions) {
            String userAnswer = answers.get(String.valueOf(question.getId())) != null 
                    ? answers.get(String.valueOf(question.getId())).toString() : "";
            
            if (question.getQuestionType() <= 3) {
                if (question.getAnswer().equalsIgnoreCase(userAnswer.trim())) {
                    totalScore += question.getScore();
                }
            }
        }
        return totalScore;
    }
}


