package com.learning.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.learning.common.PageResult;
import com.learning.entity.LearnRecord;

import java.math.BigDecimal;

/**
 * 学习记录Service接口
 */
public interface LearnRecordService extends IService<LearnRecord> {

    /**
     * 分页查询学习记录
     */
    PageResult<LearnRecord> selectRecordPage(Long userId, Long courseId, Integer pageNum, Integer pageSize);

    /**
     * 更新学习进度
     */
    boolean updateProgress(Long userId, Long courseId, Long videoId, Integer currentDuration, Integer totalDuration);

    /**
     * 获取课程学习进度
     */
    BigDecimal getCourseProgress(Long userId, Long courseId);

    /**
     * 获取用户学习的课程数量
     */
    int getLearnCourseCount(Long userId);
}








