package com.xx.sgm.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xx.sgm.common.ApiResponse;
import com.xx.sgm.common.ResponseCode;
import com.xx.sgm.dto.GradeDTO;
import com.xx.sgm.dto.GradeUpdateDTO;
import com.xx.sgm.entity.ClassStudent;
import com.xx.sgm.entity.Grade;
import com.xx.sgm.entity.TeachingClass;
import com.xx.sgm.mapper.ClassStudentMapper;
import com.xx.sgm.mapper.GradeMapper;
import com.xx.sgm.mapper.TeachingClassMapper;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/grades")
public class GradeController {

    private final GradeMapper gradeMapper;
    private final ClassStudentMapper classStudentMapper;
    private final TeachingClassMapper teachingClassMapper;

    public GradeController(GradeMapper gradeMapper, ClassStudentMapper classStudentMapper, TeachingClassMapper teachingClassMapper) {
        this.gradeMapper = gradeMapper;
        this.classStudentMapper = classStudentMapper;
        this.teachingClassMapper = teachingClassMapper;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('ADMIN') or hasAuthority('TEACHER')")
    public ApiResponse<List<Grade>> list() {
        return ApiResponse.ok(gradeMapper.selectList(new LambdaQueryWrapper<>()));
    }

    @GetMapping("/{id}")
    public ApiResponse<Grade> detail(@PathVariable Long id) {
        Grade grade = gradeMapper.selectById(id);
        if (grade == null) {
            return ApiResponse.fail(ResponseCode.NOT_FOUND, "成绩记录不存在");
        }
        return ApiResponse.ok(grade);
    }

    @PostMapping
    @Transactional
    @PreAuthorize("hasAuthority('ADMIN') or hasAuthority('TEACHER')")
    public ApiResponse<Void> create(@Valid @RequestBody GradeDTO dto) {
        TeachingClass tc = teachingClassMapper.selectById(dto.getClassId());
        if (tc == null) {
            return ApiResponse.fail(ResponseCode.NOT_FOUND, "教学班不存在");
        }
        Long count = classStudentMapper.selectCount(new LambdaQueryWrapper<ClassStudent>()
                .eq(ClassStudent::getClassId, dto.getClassId())
                .eq(ClassStudent::getStudentId, dto.getStudentId()));
        if (count == null || count == 0) {
            return ApiResponse.fail(ResponseCode.NOT_FOUND, "学生未选该班级");
        }
        Grade grade = buildGrade(dto, null);
        gradeMapper.insert(grade);
        return ApiResponse.ok();
    }

    @PutMapping("/{id}")
    @Transactional
    @PreAuthorize("hasAuthority('ADMIN') or hasAuthority('TEACHER')")
    public ApiResponse<Void> update(@PathVariable Long id, @Valid @RequestBody GradeUpdateDTO dto) {
        Grade exist = gradeMapper.selectById(id);
        if (exist == null) {
            return ApiResponse.fail(ResponseCode.NOT_FOUND, "成绩记录不存在");
        }
        GradeDTO merged = new GradeDTO();
        merged.setStudentId(exist.getStudentId());
        merged.setClassId(exist.getClassId());
        merged.setUsualScore(dto.getUsualScore() != null ? dto.getUsualScore() : toDouble(exist.getUsualScore()));
        merged.setMidtermScore(dto.getMidtermScore() != null ? dto.getMidtermScore() : toDouble(exist.getMidtermScore()));
        merged.setExperimentScore(dto.getExperimentScore() != null ? dto.getExperimentScore() : toDouble(exist.getExperimentScore()));
        merged.setFinalScore(dto.getFinalScore() != null ? dto.getFinalScore() : toDouble(exist.getFinalScore()));
        Grade updated = buildGrade(merged, exist.getId());
        gradeMapper.updateById(updated);
        return ApiResponse.ok();
    }

    @GetMapping("/class/{classId}")
    @PreAuthorize("hasAuthority('ADMIN') or hasAuthority('TEACHER')")
    public ApiResponse<List<Grade>> listByClass(@PathVariable Long classId) {
        TeachingClass tc = teachingClassMapper.selectById(classId);
        if (tc == null) {
            return ApiResponse.fail(ResponseCode.NOT_FOUND, "教学班不存在");
        }
        return ApiResponse.ok(gradeMapper.selectList(new LambdaQueryWrapper<Grade>().eq(Grade::getClassId, classId)));
    }

    private Grade buildGrade(GradeDTO dto, Long id) {
        double comprehensive = calc(dto);
        String level = toLevel(comprehensive);
        return Grade.builder()
                .id(id)
                .studentId(dto.getStudentId())
                .classId(dto.getClassId())
                .usualScore(toBig(dto.getUsualScore()))
                .midtermScore(toBig(dto.getMidtermScore()))
                .experimentScore(toBig(dto.getExperimentScore()))
                .finalScore(toBig(dto.getFinalScore()))
                .comprehensiveScore(BigDecimal.valueOf(comprehensive))
                .gradeLevel(level)
                .build();
    }

    private double calc(GradeDTO dto) {
        double usual = defaultZero(dto.getUsualScore());
        double mid = defaultZero(dto.getMidtermScore());
        double exp = defaultZero(dto.getExperimentScore());
        double fin = defaultZero(dto.getFinalScore());
        return usual * 0.2 + mid * 0.2 + exp * 0.2 + fin * 0.4;
    }

    private String toLevel(double score) {
        if (score >= 90) return "A";
        if (score >= 80) return "B";
        if (score >= 70) return "C";
        if (score >= 60) return "D";
        return "F";
    }

    private BigDecimal toBig(Double v) {
        return v == null ? null : BigDecimal.valueOf(v);
    }

    private double defaultZero(Double v) {
        return v == null ? 0d : v;
    }

    private Double toDouble(BigDecimal v) {
        return v == null ? null : v.doubleValue();
    }
}
