package com.learning.controller;

import com.learning.common.Result;
import com.learning.entity.CourseCategory;
import com.learning.service.CourseCategoryService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "课程分类管理")
@RestController
@RequestMapping("/course/category")
@RequiredArgsConstructor
public class CourseCategoryController {

    private final CourseCategoryService categoryService;

    @ApiOperation("获取分类列表")
    @GetMapping("/list")
    public Result<List<CourseCategory>> list() {
        return Result.success(categoryService.selectCategoryList());
    }

    @ApiOperation("获取分类树")
    @GetMapping("/tree")
    public Result<List<CourseCategory>> tree() {
        return Result.success(categoryService.selectCategoryTree());
    }

    @ApiOperation("新增分类")
    @PostMapping
    public Result<Void> add(@RequestBody CourseCategory category) {
        categoryService.insertCategory(category);
        return Result.success();
    }

    @ApiOperation("修改分类")
    @PutMapping
    public Result<Void> edit(@RequestBody CourseCategory category) {
        categoryService.updateCategory(category);
        return Result.success();
    }

    @ApiOperation("删除分类")
    @DeleteMapping("/{id}")
    public Result<Void> remove(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return Result.success();
    }
}




