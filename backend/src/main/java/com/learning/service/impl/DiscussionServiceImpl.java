package com.learning.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.learning.common.PageResult;
import com.learning.entity.Discussion;
import com.learning.mapper.DiscussionMapper;
import com.learning.service.DiscussionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class DiscussionServiceImpl extends ServiceImpl<DiscussionMapper, Discussion> implements DiscussionService {

    private final DiscussionMapper discussionMapper;

    @Override
    public PageResult<Discussion> selectDiscussionPage(Discussion discussion, Integer pageNum, Integer pageSize) {
        Page<Discussion> page = new Page<>(pageNum, pageSize);
        IPage<Discussion> result = discussionMapper.selectDiscussionPage(page, discussion);
        return PageResult.of(result);
    }

    @Override
    public Discussion selectDiscussionById(Long id) {
        return discussionMapper.selectDiscussionById(id);
    }

    @Override
    public boolean insertDiscussion(Discussion discussion) {
        discussion.setViewCount(0);
        discussion.setReplyCount(0);
        discussion.setLikeCount(0);
        discussion.setIsTop(0);
        discussion.setIsEssence(0);
        discussion.setStatus(1);
        discussion.setCreateTime(LocalDateTime.now());
        discussion.setUpdateTime(LocalDateTime.now());
        discussion.setDelFlag(0);
        return save(discussion);
    }

    @Override
    public boolean updateDiscussion(Discussion discussion) {
        discussion.setUpdateTime(LocalDateTime.now());
        return updateById(discussion);
    }

    @Override
    public boolean deleteDiscussion(Long id) {
        return removeById(id);
    }

    @Override
    public void incrementViewCount(Long id) {
        Discussion discussion = getById(id);
        if (discussion != null) {
            discussion.setViewCount(discussion.getViewCount() + 1);
            updateById(discussion);
        }
    }

    @Override
    public boolean setTop(Long id, Integer isTop) {
        Discussion discussion = new Discussion();
        discussion.setId(id);
        discussion.setIsTop(isTop);
        discussion.setUpdateTime(LocalDateTime.now());
        return updateById(discussion);
    }

    @Override
    public boolean setEssence(Long id, Integer isEssence) {
        Discussion discussion = new Discussion();
        discussion.setId(id);
        discussion.setIsEssence(isEssence);
        discussion.setUpdateTime(LocalDateTime.now());
        return updateById(discussion);
    }
}


