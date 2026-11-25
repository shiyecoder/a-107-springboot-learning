package com.learning.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.learning.common.PageResult;
import com.learning.entity.CourseMaterial;

import java.util.List;

/**
 * 课程资料Service接口
 */
public interface CourseMaterialService extends IService<CourseMaterial> {

    /**
     * 根据课程ID查询资料列表
     */
    List<CourseMaterial> selectMaterialsByCourseId(Long courseId);

    /**
     * 分页查询资料列表
     */
    PageResult<CourseMaterial> selectMaterialPage(CourseMaterial material, Integer pageNum, Integer pageSize);

    /**
     * 新增资料
     */
    boolean insertMaterial(CourseMaterial material);

    /**
     * 删除资料
     */
    boolean deleteMaterial(Long id);

    /**
     * 增加下载次数
     */
    void incrementDownloadCount(Long id);
}








