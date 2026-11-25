package com.learning.controller;

import com.learning.common.Result;
import com.learning.entity.CourseVideo;
import com.learning.service.CourseVideoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "课程视频管理")
@RestController
@RequestMapping("/course/video")
@RequiredArgsConstructor
public class CourseVideoController {

    private final CourseVideoService videoService;

    @ApiOperation("获取章节视频列表")
    @GetMapping("/list/{chapterId}")
    public Result<List<CourseVideo>> list(@PathVariable Long chapterId) {
        return Result.success(videoService.selectVideosByChapterId(chapterId));
    }

    @ApiOperation("获取视频详情")
    @GetMapping("/{id}")
    public Result<CourseVideo> getInfo(@PathVariable Long id) {
        videoService.incrementViewCount(id);
        return Result.success(videoService.getById(id));
    }

    @ApiOperation("新增视频")
    @PostMapping
    public Result<Void> add(@RequestBody CourseVideo video) {
        videoService.insertVideo(video);
        return Result.success();
    }

    @ApiOperation("修改视频")
    @PutMapping
    public Result<Void> edit(@RequestBody CourseVideo video) {
        videoService.updateVideo(video);
        return Result.success();
    }

    @ApiOperation("删除视频")
    @DeleteMapping("/{id}")
    public Result<Void> remove(@PathVariable Long id) {
        videoService.deleteVideo(id);
        return Result.success();
    }
}




