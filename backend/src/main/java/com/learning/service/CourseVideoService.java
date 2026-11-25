package com.learning.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.learning.entity.CourseVideo;

import java.util.List;

/**
 * 课程视频Service接口
 */
public interface CourseVideoService extends IService<CourseVideo> {

    /**
     * 根据章节ID查询视频列表
     */
    List<CourseVideo> selectVideosByChapterId(Long chapterId);

    /**
     * 新增视频
     */
    boolean insertVideo(CourseVideo video);

    /**
     * 修改视频
     */
    boolean updateVideo(CourseVideo video);

    /**
     * 删除视频
     */
    boolean deleteVideo(Long id);

    /**
     * 增加播放次数
     */
    void incrementViewCount(Long id);
}








