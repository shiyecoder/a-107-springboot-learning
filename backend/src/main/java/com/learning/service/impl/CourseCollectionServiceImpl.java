package com.learning.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.learning.common.PageResult;
import com.learning.entity.Course;
import com.learning.entity.CourseCollection;
import com.learning.mapper.CourseCollectionMapper;
import com.learning.mapper.CourseMapper;
import com.learning.service.CourseCollectionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class CourseCollectionServiceImpl extends ServiceImpl<CourseCollectionMapper, CourseCollection> implements CourseCollectionService {

    private final CourseCollectionMapper collectionMapper;
    private final CourseMapper courseMapper;

    @Override
    public PageResult<CourseCollection> selectCollectionPage(Long userId, Integer pageNum, Integer pageSize) {
        Page<CourseCollection> page = new Page<>(pageNum, pageSize);
        IPage<CourseCollection> result = collectionMapper.selectCollectionPage(page, userId);
        return PageResult.of(result);
    }

    @Override
    public boolean collectCourse(Long userId, Long courseId) {
        if (isCollected(userId, courseId)) {
            return true;
        }
        CourseCollection collection = new CourseCollection();
        collection.setUserId(userId);
        collection.setCourseId(courseId);
        collection.setCreateTime(LocalDateTime.now());
        boolean result = save(collection);
        if (result) {
            Course course = courseMapper.selectById(courseId);
            if (course != null) {
                course.setStarCount(course.getStarCount() + 1);
                courseMapper.updateById(course);
            }
        }
        return result;
    }

    @Override
    public boolean cancelCollect(Long userId, Long courseId) {
        boolean result = remove(new LambdaQueryWrapper<CourseCollection>()
                .eq(CourseCollection::getUserId, userId)
                .eq(CourseCollection::getCourseId, courseId));
        if (result) {
            Course course = courseMapper.selectById(courseId);
            if (course != null && course.getStarCount() > 0) {
                course.setStarCount(course.getStarCount() - 1);
                courseMapper.updateById(course);
            }
        }
        return result;
    }

    @Override
    public boolean isCollected(Long userId, Long courseId) {
        return count(new LambdaQueryWrapper<CourseCollection>()
                .eq(CourseCollection::getUserId, userId)
                .eq(CourseCollection::getCourseId, courseId)) > 0;
    }
}


