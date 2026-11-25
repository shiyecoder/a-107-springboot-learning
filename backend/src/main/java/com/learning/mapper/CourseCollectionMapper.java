package com.learning.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.learning.entity.CourseCollection;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 课程收藏Mapper
 */
@Mapper
public interface CourseCollectionMapper extends BaseMapper<CourseCollection> {

    /**
     * 分页查询收藏列表
     */
    IPage<CourseCollection> selectCollectionPage(Page<CourseCollection> page, @Param("userId") Long userId);
}








