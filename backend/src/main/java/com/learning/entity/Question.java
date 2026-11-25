package com.learning.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 试题实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("question")
public class Question extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 试题ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属课程ID */
    private Long courseId;

    /** 所属章节ID */
    private Long chapterId;

    /** 题目类型（1单选 2多选 3判断 4填空 5简答） */
    private Integer questionType;

    /** 题目内容 */
    private String title;

    /** 选项（JSON格式） */
    private String options;

    /** 正确答案 */
    private String answer;

    /** 答案解析 */
    private String analysis;

    /** 分值 */
    private Integer score;

    /** 难度（1简单 2中等 3困难） */
    private Integer difficulty;

    /** 创建人ID */
    private Long createBy;

    /** 课程名称（非数据库字段） */
    @TableField(exist = false)
    private String courseName;

    /** 章节名称（非数据库字段） */
    @TableField(exist = false)
    private String chapterName;

    /** 题型名称（非数据库字段） */
    @TableField(exist = false)
    private String questionTypeName;
}








