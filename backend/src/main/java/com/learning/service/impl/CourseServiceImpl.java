package com.learning.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.learning.common.PageResult;
import com.learning.entity.Course;
import com.learning.entity.CourseChapter;
import com.learning.entity.CourseMaterial;
import com.learning.mapper.CourseChapterMapper;
import com.learning.mapper.CourseMaterialMapper;
import com.learning.mapper.CourseMapper;
import com.learning.service.CourseService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CourseServiceImpl extends ServiceImpl<CourseMapper, Course> implements CourseService {

    private final CourseMapper courseMapper;
    private final CourseChapterMapper chapterMapper;
    private final CourseMaterialMapper materialMapper;

    @Override
    public PageResult<Course> selectCoursePage(Course course, Integer pageNum, Integer pageSize) {
        Page<Course> page = new Page<>(pageNum, pageSize);
        IPage<Course> result = courseMapper.selectCoursePage(page, course);
        return PageResult.of(result);
    }

    @Override
    public Course selectCourseById(Long id) {
        Course course = courseMapper.selectCourseById(id);
        if (course != null) {
            List<CourseChapter> chapters = chapterMapper.selectChaptersByCourseId(id);
            course.setChapters(chapters);
            List<CourseMaterial> materials = materialMapper.selectList(
                    new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<CourseMaterial>()
                            .eq(CourseMaterial::getCourseId, id)
                            .orderByDesc(CourseMaterial::getCreateTime)
            );
            course.setMaterials(materials);
        }
        return course;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean insertCourse(Course course) {
        course.setLearnCount(0);
        course.setStarCount(0);
        course.setTotalHour(0);
        course.setTotalDuration(0);
        course.setStatus(0);
        course.setCreateTime(LocalDateTime.now());
        course.setUpdateTime(LocalDateTime.now());
        course.setDelFlag(0);
        return save(course);
    }

    @Override
    public boolean updateCourse(Course course) {
        course.setUpdateTime(LocalDateTime.now());
        return updateById(course);
    }

    @Override
    public boolean deleteCourse(Long id) {
        return removeById(id);
    }

    @Override
    public boolean publishCourse(Long id) {
        Course course = new Course();
        course.setId(id);
        course.setStatus(1);
        course.setPublishTime(LocalDateTime.now());
        course.setUpdateTime(LocalDateTime.now());
        return updateById(course);
    }

    @Override
    public boolean offlineCourse(Long id) {
        Course course = new Course();
        course.setId(id);
        course.setStatus(2);
        course.setUpdateTime(LocalDateTime.now());
        return updateById(course);
    }
}


