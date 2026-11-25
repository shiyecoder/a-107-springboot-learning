package com.learning.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.learning.common.PageResult;
import com.learning.entity.Discussion;

/**
 * 讨论帖子Service接口
 */
public interface DiscussionService extends IService<Discussion> {

    /**
     * 分页查询讨论列表
     */
    PageResult<Discussion> selectDiscussionPage(Discussion discussion, Integer pageNum, Integer pageSize);

    /**
     * 根据ID查询讨论详情
     */
    Discussion selectDiscussionById(Long id);

    /**
     * 新增讨论
     */
    boolean insertDiscussion(Discussion discussion);

    /**
     * 修改讨论
     */
    boolean updateDiscussion(Discussion discussion);

    /**
     * 删除讨论
     */
    boolean deleteDiscussion(Long id);

    /**
     * 增加浏览次数
     */
    void incrementViewCount(Long id);

    /**
     * 设置置顶
     */
    boolean setTop(Long id, Integer isTop);

    /**
     * 设置精华
     */
    boolean setEssence(Long id, Integer isEssence);
}








