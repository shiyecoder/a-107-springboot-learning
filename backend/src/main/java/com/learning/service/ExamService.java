package com.learning.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.learning.common.PageResult;
import com.learning.entity.Exam;

import java.util.List;

/**
 * 考试Service接口
 */
public interface ExamService extends IService<Exam> {

    /**
     * 分页查询考试列表
     */
    PageResult<Exam> selectExamPage(Exam exam, Integer pageNum, Integer pageSize);

    /**
     * 根据ID查询考试详情（包含试题）
     */
    Exam selectExamById(Long id);

    /**
     * 新增考试
     */
    boolean insertExam(Exam exam);

    /**
     * 修改考试
     */
    boolean updateExam(Exam exam);

    /**
     * 删除考试
     */
    boolean deleteExam(Long id);

    /**
     * 发布考试
     */
    boolean publishExam(Long id);

    /**
     * 结束考试
     */
    boolean endExam(Long id);

    /**
     * 设置考试题目
     */
    boolean setExamQuestions(Long examId, Long[] questionIds);

    /**
     * 获取课程下已发布的作业列表
     */
    List<Exam> selectPublishedHomeworksByCourseId(Long courseId);

    /**
     * 获取课程下已发布的作业数量
     */
    long countPublishedHomeworks(Long courseId);
}








