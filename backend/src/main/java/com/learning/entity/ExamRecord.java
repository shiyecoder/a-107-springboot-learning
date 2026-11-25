package com.learning.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 考试记录实体
 */
@Data
@TableName("exam_record")
public class ExamRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 记录ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 用户ID */
    private Long userId;

    /** 考试ID */
    private Long examId;

    /** 开始答题时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    /** 提交时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime submitTime;

    /** 用户答案（JSON格式） */
    private String userAnswers;

    /** 得分 */
    private Integer score;

    /** 是否及格（0否 1是） */
    private Integer isPass;

    /** 状态（0答题中 1已提交 2已批改） */
    private Integer status;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    /** 考试标题（非数据库字段） */
    @TableField(exist = false)
    private String examTitle;

    /** 用户名（非数据库字段） */
    @TableField(exist = false)
    private String username;

    /** 类型（非数据库字段） */
    @TableField(exist = false)
    private Integer examType;

    /** 课程名称（非数据库字段） */
    @TableField(exist = false)
    private String courseName;

    /** 搜索关键字（非数据库字段） */
    @TableField(exist = false)
    private String keyword;

    /** 提交开始时间（非数据库字段） */
    @TableField(exist = false)
    private String beginSubmitTime;

    /** 提交结束时间（非数据库字段） */
    @TableField(exist = false)
    private String endSubmitTime;

    /** 排除的类型（非数据库字段） */
    @TableField(exist = false)
    private Integer excludeExamType;
}








