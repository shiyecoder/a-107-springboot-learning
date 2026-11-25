package com.learning.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 讨论帖子实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("discussion")
public class Discussion extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 帖子ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 关联课程ID */
    private Long courseId;

    /** 发帖用户ID */
    private Long userId;

    /** 帖子标题 */
    private String title;

    /** 帖子内容 */
    private String content;

    /** 浏览次数 */
    private Integer viewCount;

    /** 回复数量 */
    private Integer replyCount;

    /** 点赞数量 */
    private Integer likeCount;

    /** 是否置顶（0否 1是） */
    private Integer isTop;

    /** 是否精华（0否 1是） */
    private Integer isEssence;

    /** 状态（0隐藏 1正常） */
    private Integer status;

    /** 课程名称（非数据库字段） */
    @TableField(exist = false)
    private String courseName;

    /** 用户昵称（非数据库字段） */
    @TableField(exist = false)
    private String nickname;

    /** 用户头像（非数据库字段） */
    @TableField(exist = false)
    private String avatar;
}








