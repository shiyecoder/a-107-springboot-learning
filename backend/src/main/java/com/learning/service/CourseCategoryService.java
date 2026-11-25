package com.learning.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.learning.entity.CourseCategory;

import java.util.List;

/**
 * 课程分类Service接口
 */
public interface CourseCategoryService extends IService<CourseCategory> {

    /**
     * 查询分类列表
     */
    List<CourseCategory> selectCategoryList();

    /**
     * 查询分类树
     */
    List<CourseCategory> selectCategoryTree();

    /**
     * 新增分类
     */
    boolean insertCategory(CourseCategory category);

    /**
     * 修改分类
     */
    boolean updateCategory(CourseCategory category);

    /**
     * 删除分类
     */
    boolean deleteCategory(Long id);
}








