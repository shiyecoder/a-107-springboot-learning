package com.learning.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.learning.common.PageResult;
import com.learning.entity.CourseMaterial;
import com.learning.mapper.CourseMaterialMapper;
import com.learning.service.CourseMaterialService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CourseMaterialServiceImpl extends ServiceImpl<CourseMaterialMapper, CourseMaterial> implements CourseMaterialService {

    @Override
    public List<CourseMaterial> selectMaterialsByCourseId(Long courseId) {
        return list(new LambdaQueryWrapper<CourseMaterial>()
                .eq(CourseMaterial::getCourseId, courseId)
                .orderByDesc(CourseMaterial::getCreateTime));
    }

    @Override
    public PageResult<CourseMaterial> selectMaterialPage(CourseMaterial material, Integer pageNum, Integer pageSize) {
        Page<CourseMaterial> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<CourseMaterial> wrapper = new LambdaQueryWrapper<>();
        if (material.getCourseId() != null) {
            wrapper.eq(CourseMaterial::getCourseId, material.getCourseId());
        }
        wrapper.orderByDesc(CourseMaterial::getCreateTime);
        page = page(page, wrapper);
        return PageResult.of(page);
    }

    @Override
    public boolean insertMaterial(CourseMaterial material) {
        material.setDownloadCount(0);
        material.setCreateTime(LocalDateTime.now());
        material.setUpdateTime(LocalDateTime.now());
        material.setDelFlag(0);
        return save(material);
    }

    @Override
    public boolean deleteMaterial(Long id) {
        return removeById(id);
    }

    @Override
    public void incrementDownloadCount(Long id) {
        CourseMaterial material = getById(id);
        if (material != null) {
            Integer count = material.getDownloadCount() == null ? 0 : material.getDownloadCount();
            material.setDownloadCount(count + 1);
            updateById(material);
        }
    }
}








