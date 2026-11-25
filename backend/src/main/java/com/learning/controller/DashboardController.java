package com.learning.controller;

import com.learning.common.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 控制台统计接口
 * 需要登录即可访问（前端路由已做角色控制）
 */
@Api(tags = "控制台统计")
@RestController
@RequestMapping("/dashboard")
public class DashboardController {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * 获取基础统计数据
     */
    @ApiOperation("基础统计数据")
    @GetMapping("/stats")
    public Result<Map<String, Object>> getStats() {
        Map<String, Object> stats = new HashMap<>();
        
        // 用户统计
        Integer userCount = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM sys_user WHERE del_flag = 0", Integer.class);
        stats.put("userCount", userCount != null ? userCount : 0);
        
        // 课程统计
        Integer courseCount = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM course WHERE del_flag = 0", Integer.class);
        stats.put("courseCount", courseCount != null ? courseCount : 0);
        
        // 考试统计
        Integer examCount = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM exam WHERE del_flag = 0", Integer.class);
        stats.put("examCount", examCount != null ? examCount : 0);
        
        // 帖子统计
        Integer discussionCount = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM discussion WHERE del_flag = 0", Integer.class);
        stats.put("discussionCount", discussionCount != null ? discussionCount : 0);
        
        // 题目统计
        Integer questionCount = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM question WHERE del_flag = 0", Integer.class);
        stats.put("questionCount", questionCount != null ? questionCount : 0);
        
        // 今日新增用户
        Integer todayUserCount = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM sys_user WHERE del_flag = 0 AND DATE(create_time) = CURDATE()", Integer.class);
        stats.put("todayUserCount", todayUserCount != null ? todayUserCount : 0);
        
        // 今日学习记录数
        Integer todayLearnCount = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM learn_record WHERE DATE(create_time) = CURDATE()", Integer.class);
        stats.put("todayLearnCount", todayLearnCount != null ? todayLearnCount : 0);
        
        // 今日考试次数
        Integer todayExamCount = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM exam_record WHERE DATE(create_time) = CURDATE()", Integer.class);
        stats.put("todayExamCount", todayExamCount != null ? todayExamCount : 0);
        
        return Result.success(stats);
    }

    /**
     * 用户角色分布
     */
    @ApiOperation("用户角色分布")
    @GetMapping("/user-role-distribution")
    public Result<List<Map<String, Object>>> getUserRoleDistribution() {
        String sql = "SELECT r.role_name as name, COUNT(ur.user_id) as value " +
                     "FROM sys_role r " +
                     "LEFT JOIN sys_user_role ur ON r.id = ur.role_id " +
                     "LEFT JOIN sys_user u ON ur.user_id = u.id AND u.del_flag = 0 " +
                     "WHERE r.del_flag = 0 " +
                     "GROUP BY r.id, r.role_name";
        List<Map<String, Object>> result = jdbcTemplate.queryForList(sql);
        return Result.success(result);
    }

    /**
     * 课程分类统计
     */
    @ApiOperation("课程分类统计")
    @GetMapping("/course-category-stats")
    public Result<List<Map<String, Object>>> getCourseCategoryStats() {
        String sql = "SELECT cc.name as name, COUNT(c.id) as value " +
                     "FROM course_category cc " +
                     "LEFT JOIN course c ON cc.id = c.category_id AND c.del_flag = 0 " +
                     "WHERE cc.del_flag = 0 " +
                     "GROUP BY cc.id, cc.name " +
                     "ORDER BY value DESC";
        List<Map<String, Object>> result = jdbcTemplate.queryForList(sql);
        return Result.success(result);
    }

    /**
     * 近7天用户注册趋势
     */
    @ApiOperation("近7天用户注册趋势")
    @GetMapping("/user-register-trend")
    public Result<Map<String, Object>> getUserRegisterTrend() {
        List<String> dates = new ArrayList<>();
        List<Integer> counts = new ArrayList<>();
        
        LocalDate today = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd");
        
        for (int i = 6; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            dates.add(date.format(formatter));
            
            String sql = "SELECT COUNT(*) FROM sys_user WHERE del_flag = 0 AND DATE(create_time) = ?";
            Integer count = jdbcTemplate.queryForObject(sql, Integer.class, java.sql.Date.valueOf(date));
            counts.add(count != null ? count : 0);
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("dates", dates);
        result.put("counts", counts);
        return Result.success(result);
    }

    /**
     * 近7天学习记录趋势
     */
    @ApiOperation("近7天学习记录趋势")
    @GetMapping("/learn-trend")
    public Result<Map<String, Object>> getLearnTrend() {
        List<String> dates = new ArrayList<>();
        List<Integer> learnCounts = new ArrayList<>();
        List<Integer> examCounts = new ArrayList<>();
        
        LocalDate today = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd");
        
        for (int i = 6; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            dates.add(date.format(formatter));
            
            // 学习记录
            String learnSql = "SELECT COUNT(*) FROM learn_record WHERE DATE(create_time) = ?";
            Integer learnCount = jdbcTemplate.queryForObject(learnSql, Integer.class, java.sql.Date.valueOf(date));
            learnCounts.add(learnCount != null ? learnCount : 0);
            
            // 考试记录
            String examSql = "SELECT COUNT(*) FROM exam_record WHERE DATE(create_time) = ?";
            Integer examCount = jdbcTemplate.queryForObject(examSql, Integer.class, java.sql.Date.valueOf(date));
            examCounts.add(examCount != null ? examCount : 0);
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("dates", dates);
        result.put("learnCounts", learnCounts);
        result.put("examCounts", examCounts);
        return Result.success(result);
    }

    /**
     * 题目类型分布
     */
    @ApiOperation("题目类型分布")
    @GetMapping("/question-type-stats")
    public Result<List<Map<String, Object>>> getQuestionTypeStats() {
        String sql = "SELECT " +
                     "CASE question_type " +
                     "  WHEN 1 THEN '单选题' " +
                     "  WHEN 2 THEN '多选题' " +
                     "  WHEN 3 THEN '判断题' " +
                     "  WHEN 4 THEN '填空题' " +
                     "  WHEN 5 THEN '简答题' " +
                     "  ELSE '其他' " +
                     "END as name, " +
                     "COUNT(*) as value " +
                     "FROM question WHERE del_flag = 0 " +
                     "GROUP BY question_type";
        List<Map<String, Object>> result = jdbcTemplate.queryForList(sql);
        return Result.success(result);
    }

    /**
     * 考试成绩分布
     */
    @ApiOperation("考试成绩分布")
    @GetMapping("/exam-score-distribution")
    public Result<List<Map<String, Object>>> getExamScoreDistribution() {
        String sql = "SELECT name, COUNT(*) as value FROM (" +
                     "  SELECT " +
                     "    CASE " +
                     "      WHEN score < 60 THEN '不及格(<60)' " +
                     "      WHEN score >= 60 AND score < 70 THEN '及格(60-69)' " +
                     "      WHEN score >= 70 AND score < 80 THEN '中等(70-79)' " +
                     "      WHEN score >= 80 AND score < 90 THEN '良好(80-89)' " +
                     "      ELSE '优秀(90+)' " +
                     "    END as name, " +
                     "    CASE " +
                     "      WHEN score < 60 THEN 1 " +
                     "      WHEN score >= 60 AND score < 70 THEN 2 " +
                     "      WHEN score >= 70 AND score < 80 THEN 3 " +
                     "      WHEN score >= 80 AND score < 90 THEN 4 " +
                     "      ELSE 5 " +
                     "    END as sort_order " +
                     "  FROM exam_record WHERE score IS NOT NULL" +
                     ") t GROUP BY name, sort_order ORDER BY sort_order";
        List<Map<String, Object>> result = jdbcTemplate.queryForList(sql);
        return Result.success(result);
    }

    /**
     * 热门课程TOP10
     */
    @ApiOperation("热门课程TOP10")
    @GetMapping("/hot-courses")
    public Result<List<Map<String, Object>>> getHotCourses() {
        String sql = "SELECT c.title as name, " +
                     "COALESCE(c.learn_count, 0) as learnCount, " +
                     "COALESCE(c.star_count, 0) as collectCount " +
                     "FROM course c " +
                     "WHERE c.del_flag = 0 AND c.status = 1 " +
                     "ORDER BY c.learn_count DESC " +
                     "LIMIT 10";
        List<Map<String, Object>> result = jdbcTemplate.queryForList(sql);
        return Result.success(result);
    }

    /**
     * 最近活跃用户
     */
    @ApiOperation("最近活跃用户")
    @GetMapping("/active-users")
    public Result<List<Map<String, Object>>> getActiveUsers() {
        String sql = "SELECT u.nickname as name, u.avatar, " +
                     "COUNT(DISTINCT lr.id) as learnCount, " +
                     "COUNT(DISTINCT er.id) as examCount " +
                     "FROM sys_user u " +
                     "LEFT JOIN learn_record lr ON u.id = lr.user_id AND lr.create_time >= DATE_SUB(NOW(), INTERVAL 7 DAY) " +
                     "LEFT JOIN exam_record er ON u.id = er.user_id AND er.create_time >= DATE_SUB(NOW(), INTERVAL 7 DAY) " +
                     "WHERE u.del_flag = 0 " +
                     "GROUP BY u.id, u.nickname, u.avatar " +
                     "HAVING learnCount > 0 OR examCount > 0 " +
                     "ORDER BY (learnCount + examCount) DESC " +
                     "LIMIT 10";
        List<Map<String, Object>> result = jdbcTemplate.queryForList(sql);
        return Result.success(result);
    }
}
