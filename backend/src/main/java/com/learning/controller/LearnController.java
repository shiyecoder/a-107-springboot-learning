package com.learning.controller;

import com.learning.common.PageResult;
import com.learning.common.Result;
import com.learning.entity.CourseCollection;
import com.learning.entity.LearnRecord;
import com.learning.security.SecurityUtils;
import com.learning.service.CourseCollectionService;
import com.learning.service.LearnRecordService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Api(tags = "学习中心")
@RestController
@RequestMapping("/learn")
@RequiredArgsConstructor
public class LearnController {

    private final LearnRecordService recordService;
    private final CourseCollectionService collectionService;

    @ApiOperation("获取学习记录")
    @GetMapping("/record")
    public Result<PageResult<LearnRecord>> getRecords(@RequestParam(required = false) Long courseId,
                                                      @RequestParam(defaultValue = "1") Integer pageNum,
                                                      @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(recordService.selectRecordPage(SecurityUtils.getUserId(), courseId, pageNum, pageSize));
    }

    @ApiOperation("更新学习进度")
    @PostMapping("/progress")
    public Result<Void> updateProgress(@RequestBody ProgressRequest request) {
        recordService.updateProgress(SecurityUtils.getUserId(), request.getCourseId(), 
                request.getVideoId(), request.getCurrentDuration(), request.getTotalDuration());
        return Result.success();
    }

    @ApiOperation("获取收藏列表")
    @GetMapping("/collection")
    public Result<PageResult<CourseCollection>> getCollections(@RequestParam(defaultValue = "1") Integer pageNum,
                                                               @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(collectionService.selectCollectionPage(SecurityUtils.getUserId(), pageNum, pageSize));
    }

    @ApiOperation("收藏课程")
    @PostMapping("/collect/{courseId}")
    public Result<Void> collect(@PathVariable Long courseId) {
        collectionService.collectCourse(SecurityUtils.getUserId(), courseId);
        return Result.success();
    }

    @ApiOperation("取消收藏")
    @DeleteMapping("/collect/{courseId}")
    public Result<Void> cancelCollect(@PathVariable Long courseId) {
        collectionService.cancelCollect(SecurityUtils.getUserId(), courseId);
        return Result.success();
    }

    @Data
    public static class ProgressRequest {
        private Long courseId;
        private Long videoId;
        private Integer currentDuration;
        private Integer totalDuration;
    }
}








