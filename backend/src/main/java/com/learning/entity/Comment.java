package com.learning.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 评论回复实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("comment")
public class Comment extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 评论ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 帖子ID */
    private Long discussionId;

    /** 评论用户ID */
    private Long userId;

    /** 父评论ID */
    private Long parentId;

    /** 回复目标用户ID */
    private Long replyUserId;

    /** 评论内容 */
    private String content;

    /** 点赞数量 */
    private Integer likeCount;

    /** 状态（0隐藏 1正常） */
    private Integer status;

    /** 用户昵称（非数据库字段） */
    @TableField(exist = false)
    private String nickname;

    /** 用户头像（非数据库字段） */
    @TableField(exist = false)
    private String avatar;

    /** 回复目标用户昵称（非数据库字段） */
    @TableField(exist = false)
    private String replyNickname;

    /** 子评论列表（非数据库字段） */
    @TableField(exist = false)
    private List<Comment> children;
}








