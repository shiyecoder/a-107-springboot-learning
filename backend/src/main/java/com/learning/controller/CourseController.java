package com.learning.controller;

import com.learning.common.PageResult;
import com.learning.common.Result;
import com.learning.entity.Course;
import com.learning.service.ExamRecordService;
import com.learning.service.ExamService;
import com.learning.security.SecurityUtils;
import com.learning.service.CourseCollectionService;
import com.learning.service.CourseService;
import com.learning.service.LearnRecordService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

@Api(tags = "课程管理")
@RestController
@RequestMapping("/course")
@RequiredArgsConstructor
public class CourseController {

    private final CourseService courseService;
    private final CourseCollectionService collectionService;
    private final LearnRecordService learnRecordService;
    private final ExamService examService;
    private final ExamRecordService examRecordService;

    @ApiOperation("分页查询课程列表")
    @GetMapping("/list")
    public Result<PageResult<Course>> list(Course course,
                                           @RequestParam(defaultValue = "1") Integer pageNum,
                                           @RequestParam(defaultValue = "10") Integer pageSize) {
        course.setCurrentUserId(SecurityUtils.getUserId());
        PageResult<Course> pageResult = courseService.selectCoursePage(course, pageNum, pageSize);
        enrichCourseHomeworkInfo(pageResult.getList(), SecurityUtils.getUserId());
        return Result.success(pageResult);
    }

    @ApiOperation("获取课程详情")
    @GetMapping("/detail/{id}")
    public Result<Map<String, Object>> getDetail(@PathVariable Long id) {
        Course course = courseService.selectCourseById(id);
        Map<String, Object> result = new HashMap<>();
        result.put("course", course);
        long homeworkCount = examService.countPublishedHomeworks(id);
        List<com.learning.entity.Exam> homeworks = examService.selectPublishedHomeworksByCourseId(id);
        result.put("homeworkCount", homeworkCount);
        
        Long userId = SecurityUtils.getUserId();
        if (userId != null) {
            result.put("isCollected", collectionService.isCollected(userId, id));
            result.put("progress", learnRecordService.getCourseProgress(userId, id));
            long completedHomeworkCount = examRecordService.countCompletedHomeworks(userId, id);
            Map<Long, com.learning.entity.ExamRecord> completionMap = examRecordService.getHomeworkCompletionMap(userId, id);
            homeworks.forEach(homework -> {
                com.learning.entity.ExamRecord record = completionMap.get(homework.getId());
                homework.setCompleted(record != null ? 1 : 0);
                homework.setLatestScore(record != null ? record.getScore() : null);
            });
            result.put("homeworks", homeworks);
            result.put("homeworkCompletedCount", completedHomeworkCount);
            result.put("homeworkPendingCount", Math.max(0, homeworkCount - completedHomeworkCount));
        } else {
            result.put("isCollected", false);
            result.put("progress", BigDecimal.ZERO);
            homeworks.forEach(homework -> homework.setCompleted(0));
            result.put("homeworks", homeworks);
            result.put("homeworkCompletedCount", 0);
            result.put("homeworkPendingCount", homeworkCount);
        }
        return Result.success(result);
    }

    @ApiOperation("新增课程")
    @PostMapping
    public Result<Void> add(@RequestBody Course course) {
        course.setTeacherId(SecurityUtils.getUserId());
        courseService.insertCourse(course);
        return Result.success();
    }

    @ApiOperation("修改课程")
    @PutMapping
    public Result<Void> edit(@RequestBody Course course) {
        courseService.updateCourse(course);
        return Result.success();
    }

    @ApiOperation("删除课程")
    @DeleteMapping("/{id}")
    public Result<Void> remove(@PathVariable Long id) {
        courseService.deleteCourse(id);
        return Result.success();
    }

    @ApiOperation("发布课程")
    @PutMapping("/publish/{id}")
    public Result<Void> publish(@PathVariable Long id) {
        courseService.publishCourse(id);
        return Result.success();
    }

    @ApiOperation("下架课程")
    @PutMapping("/offline/{id}")
    public Result<Void> offline(@PathVariable Long id) {
        courseService.offlineCourse(id);
        return Result.success();
    }

    private void enrichCourseHomeworkInfo(List<Course> courses, Long userId) {
        if (courses == null || courses.isEmpty()) {
            return;
        }
        for (Course item : courses) {
            long homeworkCount = examService.countPublishedHomeworks(item.getId());
            item.setHomeworkCount(homeworkCount);
            if (userId != null) {
                long completedCount = examRecordService.countCompletedHomeworks(userId, item.getId());
                item.setHomeworkCompletedCount(completedCount);
                item.setHomeworkPendingCount(Math.max(0, homeworkCount - completedCount));
            } else {
                item.setHomeworkCompletedCount(0L);
                item.setHomeworkPendingCount(homeworkCount);
            }
        }
    }
}



