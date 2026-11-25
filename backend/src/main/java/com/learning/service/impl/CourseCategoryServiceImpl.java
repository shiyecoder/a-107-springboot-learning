package com.learning.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.learning.entity.CourseCategory;
import com.learning.mapper.CourseCategoryMapper;
import com.learning.service.CourseCategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CourseCategoryServiceImpl extends ServiceImpl<CourseCategoryMapper, CourseCategory> implements CourseCategoryService {

    @Override
    public List<CourseCategory> selectCategoryList() {
        return list(new LambdaQueryWrapper<CourseCategory>().orderByAsc(CourseCategory::getSort));
    }

    @Override
    public List<CourseCategory> selectCategoryTree() {
        List<CourseCategory> categories = selectCategoryList();
        return buildCategoryTree(categories);
    }

    @Override
    public boolean insertCategory(CourseCategory category) {
        category.setCreateTime(LocalDateTime.now());
        category.setUpdateTime(LocalDateTime.now());
        category.setDelFlag(0);
        return save(category);
    }

    @Override
    public boolean updateCategory(CourseCategory category) {
        category.setUpdateTime(LocalDateTime.now());
        return updateById(category);
    }

    @Override
    public boolean deleteCategory(Long id) {
        return removeById(id);
    }

    private List<CourseCategory> buildCategoryTree(List<CourseCategory> categories) {
        List<CourseCategory> tree = new ArrayList<>();
        for (CourseCategory category : categories) {
            if (category.getParentId() == 0L) {
                buildChildren(category, categories);
                tree.add(category);
            }
        }
        return tree;
    }

    private void buildChildren(CourseCategory parent, List<CourseCategory> categories) {
        List<CourseCategory> children = categories.stream()
                .filter(c -> c.getParentId().equals(parent.getId()))
                .peek(c -> buildChildren(c, categories))
                .collect(Collectors.toList());
        parent.setChildren(children);
    }
}








