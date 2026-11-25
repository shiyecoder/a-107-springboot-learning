package com.learning.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 课程资料实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("course_material")
public class CourseMaterial extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 资料ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 课程ID */
    private Long courseId;

    /** 章节ID */
    private Long chapterId;

    /** 资料标题 */
    private String title;

    /** 文件地址 */
    private String fileUrl;

    /** 文件名称 */
    private String fileName;

    /** 文件类型 */
    private String fileType;

    /** 文件大小（字节） */
    private Long fileSize;

    /** 下载次数 */
    private Integer downloadCount;
}








