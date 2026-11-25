package com.learning.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 课程实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("course")
public class Course extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 课程ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 分类ID */
    private Long categoryId;

    /** 教师ID */
    private Long teacherId;

    /** 课程标题 */
    private String title;

    /** 课程封面 */
    private String cover;

    /** 课程简介 */
    private String description;

    /** 学习目标 */
    private String objectives;

    /** 难度等级（1初级 2中级 3高级） */
    private Integer level;

    /** 课程价格 */
    private BigDecimal price;

    /** 是否免费（0否 1是） */
    private Integer isFree;

    /** 总课时 */
    private Integer totalHour;

    /** 总时长（分钟） */
    private Integer totalDuration;

    /** 学习人数 */
    private Integer learnCount;

    /** 收藏人数 */
    private Integer starCount;

    /** 状态（0草稿 1已发布 2已下架） */
    private Integer status;

    /** 发布时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime publishTime;

    /** 分类名称（非数据库字段） */
    @TableField(exist = false)
    private String categoryName;

    /** 教师名称（非数据库字段） */
    @TableField(exist = false)
    private String teacherName;

    /** 章节列表（非数据库字段） */
    @TableField(exist = false)
    private List<CourseChapter> chapters;

    /** 课程资料列表（非数据库字段） */
    @TableField(exist = false)
    private List<CourseMaterial> materials;

    /** 作业数量（非数据库字段） */
    @TableField(exist = false)
    private Long homeworkCount;

    /** 已完成作业数量（非数据库字段） */
    @TableField(exist = false)
    private Long homeworkCompletedCount;

    /** 待完成作业数量（非数据库字段） */
    @TableField(exist = false)
    private Long homeworkPendingCount;

    /** 当前用户ID（查询参数，非数据库字段） */
    @TableField(exist = false)
    private Long currentUserId;

    /** 是否仅看有作业课程（查询参数，非数据库字段） */
    @TableField(exist = false)
    private Integer hasHomework;

    /** 是否仅看待完成作业课程（查询参数，非数据库字段） */
    @TableField(exist = false)
    private Integer pendingHomeworkOnly;
}








