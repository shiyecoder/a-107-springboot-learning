package com.learning.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.learning.common.PageResult;
import com.learning.entity.ExamRecord;

import java.util.Map;

/**
 * 考试记录Service接口
 */
public interface ExamRecordService extends IService<ExamRecord> {

    /**
     * 分页查询考试记录
     */
    PageResult<ExamRecord> selectRecordPage(ExamRecord record, Integer pageNum, Integer pageSize);

    /**
     * 开始考试
     */
    ExamRecord startExam(Long userId, Long examId);

    /**
     * 提交考试
     */
    ExamRecord submitExam(Long recordId, String userAnswers);

    /**
     * 获取考试记录详情
     */
    ExamRecord getRecordDetail(Long recordId);

    /**
     * 检查是否可以参加考试
     */
    boolean canTakeExam(Long userId, Long examId);

    /**
     * 统计用户已完成的课程作业数
     */
    long countCompletedHomeworks(Long userId, Long courseId);

    /**
     * 获取课程作业完成状态映射
     */
    Map<Long, ExamRecord> getHomeworkCompletionMap(Long userId, Long courseId);
}








