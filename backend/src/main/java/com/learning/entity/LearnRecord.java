package com.learning.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 学习记录实体
 */
@Data
@TableName("learn_record")
public class LearnRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 记录ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 用户ID */
    private Long userId;

    /** 课程ID */
    private Long courseId;

    /** 视频ID */
    private Long videoId;

    /** 当前观看时长（秒） */
    private Integer currentDuration;

    /** 视频总时长（秒） */
    private Integer totalDuration;

    /** 学习进度（百分比） */
    private BigDecimal progress;

    /** 是否完成（0否 1是） */
    private Integer isComplete;

    /** 最后学习时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime lastStudyTime;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    /** 视频标题（非数据库字段） */
    @TableField(exist = false)
    private String videoTitle;

    /** 课程标题（非数据库字段） */
    @TableField(exist = false)
    private String courseTitle;

    /** 课程封面（非数据库字段） */
    @TableField(exist = false)
    private String courseCover;
}








