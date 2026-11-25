package com.learning.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.learning.entity.Exam;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 考试Mapper
 */
@Mapper
public interface ExamMapper extends BaseMapper<Exam> {

    /**
     * 分页查询考试列表
     */
    IPage<Exam> selectExamPage(Page<Exam> page, @Param("exam") Exam exam);

    /**
     * 根据ID查询考试详情
     */
    Exam selectExamById(@Param("id") Long id);
}








