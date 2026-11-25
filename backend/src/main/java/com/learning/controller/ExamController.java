package com.learning.controller;

import com.learning.common.PageResult;
import com.learning.common.Result;
import com.learning.entity.Exam;
import com.learning.entity.ExamRecord;
import com.learning.entity.Question;
import com.learning.security.SecurityUtils;
import com.learning.service.ExamRecordService;
import com.learning.service.ExamService;
import com.learning.service.QuestionService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "考试管理")
@RestController
@RequestMapping("/exam")
@RequiredArgsConstructor
public class ExamController {

    private final ExamService examService;
    private final ExamRecordService recordService;
    private final QuestionService questionService;

    @ApiOperation("分页查询考试列表")
    @GetMapping("/list")
    public Result<PageResult<Exam>> list(Exam exam,
                                         @RequestParam(defaultValue = "1") Integer pageNum,
                                         @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(examService.selectExamPage(exam, pageNum, pageSize));
    }

    @ApiOperation("获取考试详情")
    @GetMapping("/{id}")
    public Result<Exam> getInfo(@PathVariable Long id) {
        return Result.success(examService.selectExamById(id));
    }

    @ApiOperation("新增考试")
    @PostMapping
    public Result<Void> add(@RequestBody Exam exam) {
        exam.setCreateBy(SecurityUtils.getUserId());
        examService.insertExam(exam);
        return Result.success();
    }

    @ApiOperation("修改考试")
    @PutMapping
    public Result<Void> edit(@RequestBody Exam exam) {
        examService.updateExam(exam);
        return Result.success();
    }

    @ApiOperation("删除考试")
    @DeleteMapping("/{id}")
    public Result<Void> remove(@PathVariable Long id) {
        examService.deleteExam(id);
        return Result.success();
    }

    @ApiOperation("发布考试")
    @PutMapping("/publish/{id}")
    public Result<Void> publish(@PathVariable Long id) {
        examService.publishExam(id);
        return Result.success();
    }

    @ApiOperation("结束考试")
    @PutMapping("/end/{id}")
    public Result<Void> end(@PathVariable Long id) {
        examService.endExam(id);
        return Result.success();
    }

    @ApiOperation("设置考试题目")
    @PostMapping("/questions")
    public Result<Void> setQuestions(@RequestBody SetQuestionsRequest request) {
        examService.setExamQuestions(request.getExamId(), request.getQuestionIds());
        return Result.success();
    }

    @ApiOperation("开始考试")
    @PostMapping("/start/{examId}")
    public Result<ExamRecord> startExam(@PathVariable Long examId) {
        return Result.success(recordService.startExam(SecurityUtils.getUserId(), examId));
    }

    @ApiOperation("提交考试")
    @PostMapping("/submit")
    public Result<ExamRecord> submitExam(@RequestBody SubmitExamRequest request) {
        return Result.success(recordService.submitExam(request.getRecordId(), request.getUserAnswers()));
    }

    @ApiOperation("获取考试记录")
    @GetMapping("/record")
    public Result<PageResult<ExamRecord>> getRecords(ExamRecord record,
                                                     @RequestParam(defaultValue = "1") Integer pageNum,
                                                     @RequestParam(defaultValue = "10") Integer pageSize) {
        if (!SecurityUtils.isAdmin()) {
            record.setUserId(SecurityUtils.getUserId());
        }
        return Result.success(recordService.selectRecordPage(record, pageNum, pageSize));
    }

    @Data
    public static class SetQuestionsRequest {
        private Long examId;
        private Long[] questionIds;
    }

    @Data
    public static class SubmitExamRequest {
        private Long recordId;
        private String userAnswers;
    }
}




