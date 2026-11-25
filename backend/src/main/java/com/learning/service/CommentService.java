package com.learning.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.learning.entity.Comment;

import java.util.List;

/**
 * 评论Service接口
 */
public interface CommentService extends IService<Comment> {

    /**
     * 根据帖子ID查询评论列表（树形结构）
     */
    List<Comment> selectCommentTree(Long discussionId);

    /**
     * 新增评论
     */
    boolean insertComment(Comment comment);

    /**
     * 删除评论
     */
    boolean deleteComment(Long id);

    /**
     * 点赞评论
     */
    boolean likeComment(Long id);
}








