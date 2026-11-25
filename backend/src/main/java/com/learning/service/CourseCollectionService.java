package com.learning.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.learning.common.PageResult;
import com.learning.entity.CourseCollection;

/**
 * 课程收藏Service接口
 */
public interface CourseCollectionService extends IService<CourseCollection> {

    /**
     * 分页查询收藏列表
     */
    PageResult<CourseCollection> selectCollectionPage(Long userId, Integer pageNum, Integer pageSize);

    /**
     * 收藏课程
     */
    boolean collectCourse(Long userId, Long courseId);

    /**
     * 取消收藏
     */
    boolean cancelCollect(Long userId, Long courseId);

    /**
     * 检查是否已收藏
     */
    boolean isCollected(Long userId, Long courseId);
}








