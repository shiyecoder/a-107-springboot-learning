package com.learning.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 课程视频实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("course_video")
public class CourseVideo extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 视频ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 课程ID */
    private Long courseId;

    /** 章节ID */
    private Long chapterId;

    /** 视频标题 */
    private String title;

    /** 视频地址 */
    private String videoUrl;

    /** 视频时长（秒） */
    private Integer duration;

    /** 排序 */
    private Integer sort;

    /** 是否免费试看（0否 1是） */
    private Integer isFree;

    /** 播放次数 */
    private Integer viewCount;
}








