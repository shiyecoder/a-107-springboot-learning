package com.learning.controller;

import com.learning.common.PageResult;
import com.learning.common.Result;
import com.learning.entity.Question;
import com.learning.security.SecurityUtils;
import com.learning.service.QuestionService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Api(tags = "题库管理")
@RestController
@RequestMapping("/exam/question")
@RequiredArgsConstructor
public class QuestionController {

    private final QuestionService questionService;

    @ApiOperation("分页查询试题列表")
    @GetMapping("/list")
    public Result<PageResult<Question>> list(Question question,
                                             @RequestParam(defaultValue = "1") Integer pageNum,
                                             @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(questionService.selectQuestionPage(question, pageNum, pageSize));
    }

    @ApiOperation("获取试题详情")
    @GetMapping("/{id}")
    public Result<Question> getInfo(@PathVariable Long id) {
        return Result.success(questionService.getById(id));
    }

    @ApiOperation("新增试题")
    @PostMapping
    public Result<Void> add(@RequestBody Question question) {
        question.setCreateBy(SecurityUtils.getUserId());
        questionService.insertQuestion(question);
        return Result.success();
    }

    @ApiOperation("修改试题")
    @PutMapping
    public Result<Void> edit(@RequestBody Question question) {
        questionService.updateQuestion(question);
        return Result.success();
    }

    @ApiOperation("删除试题")
    @DeleteMapping("/{id}")
    public Result<Void> remove(@PathVariable Long id) {
        questionService.deleteQuestion(id);
        return Result.success();
    }

    @ApiOperation("批量删除试题")
    @DeleteMapping("/batch")
    public Result<Void> batchRemove(@RequestBody Long[] ids) {
        questionService.batchDeleteQuestion(ids);
        return Result.success();
    }
}




