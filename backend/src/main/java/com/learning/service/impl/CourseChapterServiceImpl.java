package com.learning.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.learning.entity.CourseChapter;
import com.learning.mapper.CourseChapterMapper;
import com.learning.service.CourseChapterService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CourseChapterServiceImpl extends ServiceImpl<CourseChapterMapper, CourseChapter> implements CourseChapterService {

    private final CourseChapterMapper chapterMapper;

    @Override
    public List<CourseChapter> selectChaptersByCourseId(Long courseId) {
        return chapterMapper.selectChaptersByCourseId(courseId);
    }

    @Override
    public boolean insertChapter(CourseChapter chapter) {
        chapter.setCreateTime(LocalDateTime.now());
        chapter.setUpdateTime(LocalDateTime.now());
        chapter.setDelFlag(0);
        return save(chapter);
    }

    @Override
    public boolean updateChapter(CourseChapter chapter) {
        chapter.setUpdateTime(LocalDateTime.now());
        return updateById(chapter);
    }

    @Override
    public boolean deleteChapter(Long id) {
        return removeById(id);
    }
}








