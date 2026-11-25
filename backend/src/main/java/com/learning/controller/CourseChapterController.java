package com.learning.controller;

import com.learning.common.Result;
import com.learning.entity.CourseChapter;
import com.learning.service.CourseChapterService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "课程章节管理")
@RestController
@RequestMapping("/course/chapter")
@RequiredArgsConstructor
public class CourseChapterController {

    private final CourseChapterService chapterService;

    @ApiOperation("获取课程章节列表")
    @GetMapping("/list/{courseId}")
    public Result<List<CourseChapter>> list(@PathVariable Long courseId) {
        return Result.success(chapterService.selectChaptersByCourseId(courseId));
    }

    @ApiOperation("新增章节")
    @PostMapping
    public Result<Void> add(@RequestBody CourseChapter chapter) {
        chapterService.insertChapter(chapter);
        return Result.success();
    }

    @ApiOperation("修改章节")
    @PutMapping
    public Result<Void> edit(@RequestBody CourseChapter chapter) {
        chapterService.updateChapter(chapter);
        return Result.success();
    }

    @ApiOperation("删除章节")
    @DeleteMapping("/{id}")
    public Result<Void> remove(@PathVariable Long id) {
        chapterService.deleteChapter(id);
        return Result.success();
    }
}




