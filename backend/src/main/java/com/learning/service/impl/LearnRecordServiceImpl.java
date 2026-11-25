package com.learning.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.learning.common.PageResult;
import com.learning.entity.LearnRecord;
import com.learning.mapper.LearnRecordMapper;
import com.learning.service.LearnRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LearnRecordServiceImpl extends ServiceImpl<LearnRecordMapper, LearnRecord> implements LearnRecordService {

    private final LearnRecordMapper recordMapper;

    @Override
    public PageResult<LearnRecord> selectRecordPage(Long userId, Long courseId, Integer pageNum, Integer pageSize) {
        Page<LearnRecord> page = new Page<>(pageNum, pageSize);
        IPage<LearnRecord> result = recordMapper.selectRecordPage(page, userId, courseId);
        return PageResult.of(result);
    }

    @Override
    public boolean updateProgress(Long userId, Long courseId, Long videoId, Integer currentDuration, Integer totalDuration) {
        LearnRecord record = getOne(new LambdaQueryWrapper<LearnRecord>()
                .eq(LearnRecord::getUserId, userId)
                .eq(LearnRecord::getVideoId, videoId));
        
        if (record == null) {
            record = new LearnRecord();
            record.setUserId(userId);
            record.setCourseId(courseId);
            record.setVideoId(videoId);
            record.setCurrentDuration(currentDuration);
            record.setTotalDuration(totalDuration);
            record.setCreateTime(LocalDateTime.now());
        } else {
            record.setCurrentDuration(Math.max(record.getCurrentDuration(), currentDuration));
        }
        
        BigDecimal progress = BigDecimal.valueOf(record.getCurrentDuration())
                .divide(BigDecimal.valueOf(totalDuration), 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100));
        record.setProgress(progress);
        record.setIsComplete(progress.compareTo(BigDecimal.valueOf(90)) >= 0 ? 1 : 0);
        record.setLastStudyTime(LocalDateTime.now());
        record.setUpdateTime(LocalDateTime.now());
        
        return saveOrUpdate(record);
    }

    @Override
    public BigDecimal getCourseProgress(Long userId, Long courseId) {
        List<LearnRecord> records = list(new LambdaQueryWrapper<LearnRecord>()
                .eq(LearnRecord::getUserId, userId)
                .eq(LearnRecord::getCourseId, courseId));
        
        if (records.isEmpty()) {
            return BigDecimal.ZERO;
        }
        
        long completed = records.stream().filter(r -> r.getIsComplete() == 1).count();
        return BigDecimal.valueOf(completed)
                .divide(BigDecimal.valueOf(records.size()), 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100));
    }

    @Override
    public int getLearnCourseCount(Long userId) {
        return (int) count(new LambdaQueryWrapper<LearnRecord>()
                .eq(LearnRecord::getUserId, userId)
                .select(LearnRecord::getCourseId)
                .groupBy(LearnRecord::getCourseId));
    }
}


