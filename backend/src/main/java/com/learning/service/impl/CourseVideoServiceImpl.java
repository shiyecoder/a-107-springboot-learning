package com.learning.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.learning.entity.CourseVideo;
import com.learning.mapper.CourseVideoMapper;
import com.learning.service.CourseVideoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CourseVideoServiceImpl extends ServiceImpl<CourseVideoMapper, CourseVideo> implements CourseVideoService {

    @Override
    public List<CourseVideo> selectVideosByChapterId(Long chapterId) {
        return list(new LambdaQueryWrapper<CourseVideo>()
                .eq(CourseVideo::getChapterId, chapterId)
                .orderByAsc(CourseVideo::getSort));
    }

    @Override
    public boolean insertVideo(CourseVideo video) {
        video.setViewCount(0);
        video.setCreateTime(LocalDateTime.now());
        video.setUpdateTime(LocalDateTime.now());
        video.setDelFlag(0);
        return save(video);
    }

    @Override
    public boolean updateVideo(CourseVideo video) {
        video.setUpdateTime(LocalDateTime.now());
        return updateById(video);
    }

    @Override
    public boolean deleteVideo(Long id) {
        return removeById(id);
    }

    @Override
    public void incrementViewCount(Long id) {
        CourseVideo video = getById(id);
        if (video != null) {
            video.setViewCount(video.getViewCount() + 1);
            updateById(video);
        }
    }
}








