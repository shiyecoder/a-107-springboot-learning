package com.learning.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.learning.common.PageResult;
import com.learning.entity.Course;

/**
 * 课程Service接口
 */
public interface CourseService extends IService<Course> {

    /**
     * 分页查询课程列表
     */
    PageResult<Course> selectCoursePage(Course course, Integer pageNum, Integer pageSize);

    /**
     * 根据ID查询课程详情（包含章节和视频）
     */
    Course selectCourseById(Long id);

    /**
     * 新增课程
     */
    boolean insertCourse(Course course);

    /**
     * 修改课程
     */
    boolean updateCourse(Course course);

    /**
     * 删除课程
     */
    boolean deleteCourse(Long id);

    /**
     * 发布课程
     */
    boolean publishCourse(Long id);

    /**
     * 下架课程
     */
    boolean offlineCourse(Long id);
}








