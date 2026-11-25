package com.learning.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.learning.entity.Comment;
import com.learning.entity.Discussion;
import com.learning.mapper.CommentMapper;
import com.learning.mapper.DiscussionMapper;
import com.learning.service.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl extends ServiceImpl<CommentMapper, Comment> implements CommentService {

    private final CommentMapper commentMapper;
    private final DiscussionMapper discussionMapper;

    @Override
    public List<Comment> selectCommentTree(Long discussionId) {
        List<Comment> comments = commentMapper.selectCommentsByDiscussionId(discussionId);
        return buildCommentTree(comments);
    }

    @Override
    public boolean insertComment(Comment comment) {
        comment.setLikeCount(0);
        comment.setStatus(1);
        comment.setCreateTime(LocalDateTime.now());
        comment.setUpdateTime(LocalDateTime.now());
        comment.setDelFlag(0);
        boolean result = save(comment);
        
        if (result) {
            Discussion discussion = discussionMapper.selectById(comment.getDiscussionId());
            if (discussion != null) {
                discussion.setReplyCount(discussion.getReplyCount() + 1);
                discussionMapper.updateById(discussion);
            }
        }
        return result;
    }

    @Override
    public boolean deleteComment(Long id) {
        Comment comment = getById(id);
        if (comment != null) {
            Discussion discussion = discussionMapper.selectById(comment.getDiscussionId());
            if (discussion != null && discussion.getReplyCount() > 0) {
                discussion.setReplyCount(discussion.getReplyCount() - 1);
                discussionMapper.updateById(discussion);
            }
        }
        return removeById(id);
    }

    @Override
    public boolean likeComment(Long id) {
        Comment comment = getById(id);
        if (comment != null) {
            comment.setLikeCount(comment.getLikeCount() + 1);
            return updateById(comment);
        }
        return false;
    }

    private List<Comment> buildCommentTree(List<Comment> comments) {
        Map<Long, List<Comment>> childrenMap = comments.stream()
                .filter(c -> c.getParentId() != null && c.getParentId() != 0)
                .collect(Collectors.groupingBy(Comment::getParentId));
        
        List<Comment> rootComments = comments.stream()
                .filter(c -> c.getParentId() == null || c.getParentId() == 0)
                .collect(Collectors.toList());
        
        for (Comment root : rootComments) {
            root.setChildren(getChildren(root.getId(), childrenMap));
        }
        return rootComments;
    }

    private List<Comment> getChildren(Long parentId, Map<Long, List<Comment>> childrenMap) {
        List<Comment> children = childrenMap.getOrDefault(parentId, new ArrayList<>());
        for (Comment child : children) {
            child.setChildren(getChildren(child.getId(), childrenMap));
        }
        return children;
    }
}








