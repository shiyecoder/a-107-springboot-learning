package com.learning.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.learning.entity.CourseChapter;

import java.util.List;

/**
 * 课程章节Service接口
 */
public interface CourseChapterService extends IService<CourseChapter> {

    /**
     * 根据课程ID查询章节列表
     */
    List<CourseChapter> selectChaptersByCourseId(Long courseId);

    /**
     * 新增章节
     */
    boolean insertChapter(CourseChapter chapter);

    /**
     * 修改章节
     */
    boolean updateChapter(CourseChapter chapter);

    /**
     * 删除章节
     */
    boolean deleteChapter(Long id);
}








