package com.learning.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.learning.entity.Discussion;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 讨论帖子Mapper
 */
@Mapper
public interface DiscussionMapper extends BaseMapper<Discussion> {

    /**
     * 分页查询讨论列表
     */
    IPage<Discussion> selectDiscussionPage(Page<Discussion> page, @Param("discussion") Discussion discussion);

    /**
     * 根据ID查询讨论详情
     */
    Discussion selectDiscussionById(@Param("id") Long id);
}








