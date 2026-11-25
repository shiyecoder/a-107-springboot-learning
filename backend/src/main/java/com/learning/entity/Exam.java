package com.learning.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 考试实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("exam")
public class Exam extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 考试ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属课程ID */
    private Long courseId;

    /** 考试标题 */
    private String title;

    /** 考试说明 */
    private String description;

    /** 考试类型（1章节测试 2期末考试 3模拟考试） */
    private Integer examType;

    /** 总分 */
    private Integer totalScore;

    /** 及格分数 */
    private Integer passScore;

    /** 考试时长（分钟） */
    private Integer duration;

    /** 开始时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    /** 结束时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

    /** 答题次数限制（0表示不限） */
    private Integer attemptLimit;

    /** 状态（0未发布 1已发布 2已结束） */
    private Integer status;

    /** 创建人ID */
    private Long createBy;

    /** 课程名称（非数据库字段） */
    @TableField(exist = false)
    private String courseName;

    /** 题目数量（非数据库字段） */
    @TableField(exist = false)
    private Integer questionCount;

    /** 题目列表（非数据库字段） */
    @TableField(exist = false)
    private List<Question> questions;

    /** 当前用户是否已完成（非数据库字段） */
    @TableField(exist = false)
    private Integer completed;

    /** 当前用户最近成绩（非数据库字段） */
    @TableField(exist = false)
    private Integer latestScore;

    /** 是否只看已过期（查询参数，非数据库字段） */
    @TableField(exist = false)
    private Integer overdueOnly;

    /** 截止时间排序方向（查询参数，非数据库字段） */
    @TableField(exist = false)
    private String deadlineOrder;
}








