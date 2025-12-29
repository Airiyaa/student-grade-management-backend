package com.xx.sgm.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xx.sgm.common.ApiResponse;
import com.xx.sgm.common.ResponseCode;
import com.xx.sgm.dto.ClassStatisticsDTO;
import com.xx.sgm.dto.GradeDistributionDTO;
import com.xx.sgm.entity.Grade;
import com.xx.sgm.entity.TeachingClass;
import com.xx.sgm.mapper.GradeMapper;
import com.xx.sgm.mapper.TeachingClassMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/analytics")
public class AnalyticsController {

    private final GradeMapper gradeMapper;
    private final TeachingClassMapper teachingClassMapper;

    public AnalyticsController(GradeMapper gradeMapper, TeachingClassMapper teachingClassMapper) {
        this.gradeMapper = gradeMapper;
        this.teachingClassMapper = teachingClassMapper;
    }

    @GetMapping("/class/{classId}/summary")
    @PreAuthorize("hasAuthority('ADMIN') or hasAuthority('TEACHER')")
    public ApiResponse<ClassStatisticsDTO> classSummary(@PathVariable Long classId) {
        TeachingClass tc = teachingClassMapper.selectById(classId);
        if (tc == null) {
            return ApiResponse.fail(ResponseCode.NOT_FOUND, "教学班不存在");
        }

        List<Grade> grades = gradeMapper.selectList(
                new LambdaQueryWrapper<Grade>().eq(Grade::getClassId, classId));

        if (grades.isEmpty()) {
            return ApiResponse.ok(new ClassStatisticsDTO(classId, tc.getClassCode(), 0L, null, null, null, 0L, 0.0));
        }

        long total = grades.size();
        BigDecimal sum = grades.stream()
                .filter(g -> g.getComprehensiveScore() != null)
                .map(Grade::getComprehensiveScore)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal avg = total > 0 ? sum.divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP) : null;

        BigDecimal max = grades.stream()
                .filter(g -> g.getComprehensiveScore() != null)
                .map(Grade::getComprehensiveScore)
                .max(BigDecimal::compareTo)
                .orElse(null);

        BigDecimal min = grades.stream()
                .filter(g -> g.getComprehensiveScore() != null)
                .map(Grade::getComprehensiveScore)
                .min(BigDecimal::compareTo)
                .orElse(null);

        long passCount = grades.stream()
                .filter(g -> g.getComprehensiveScore() != null && g.getComprehensiveScore().compareTo(BigDecimal.valueOf(60)) >= 0)
                .count();

        double passRate = total > 0 ? (double) passCount / total * 100 : 0.0;

        ClassStatisticsDTO dto = new ClassStatisticsDTO(classId, tc.getClassCode(), total, avg, max, min, passCount, passRate);
        return ApiResponse.ok(dto);
    }

    @GetMapping("/class/{classId}/distribution")
    @PreAuthorize("hasAuthority('ADMIN') or hasAuthority('TEACHER')")
    public ApiResponse<GradeDistributionDTO> classDistribution(@PathVariable Long classId) {
        TeachingClass tc = teachingClassMapper.selectById(classId);
        if (tc == null) {
            return ApiResponse.fail(ResponseCode.NOT_FOUND, "教学班不存在");
        }

        List<Grade> grades = gradeMapper.selectList(
                new LambdaQueryWrapper<Grade>().eq(Grade::getClassId, classId));

        Map<String, Long> distribution = new HashMap<>();
        distribution.put("A", 0L);
        distribution.put("B", 0L);
        distribution.put("C", 0L);
        distribution.put("D", 0L);
        distribution.put("F", 0L);

        for (Grade g : grades) {
            if (g.getGradeLevel() != null) {
                distribution.put(g.getGradeLevel(), distribution.getOrDefault(g.getGradeLevel(), 0L) + 1);
            }
        }

        GradeDistributionDTO dto = new GradeDistributionDTO(classId, distribution, (long) grades.size());
        return ApiResponse.ok(dto);
    }

    @GetMapping("/student/{studentId}/trend")
    public ApiResponse<List<Grade>> studentTrend(@PathVariable Long studentId) {
        List<Grade> grades = gradeMapper.selectList(
                new LambdaQueryWrapper<Grade>()
                        .eq(Grade::getStudentId, studentId)
                        .orderByDesc(Grade::getCreateTime)
                        .last("LIMIT 10"));
        return ApiResponse.ok(grades);
    }
}
