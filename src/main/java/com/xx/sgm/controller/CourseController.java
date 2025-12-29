package com.xx.sgm.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xx.sgm.common.ApiResponse;
import com.xx.sgm.common.ResponseCode;
import com.xx.sgm.dto.CourseDTO;
import com.xx.sgm.entity.Course;
import com.xx.sgm.mapper.CourseMapper;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/courses")
public class CourseController {

    private final CourseMapper courseMapper;

    public CourseController(CourseMapper courseMapper) {
        this.courseMapper = courseMapper;
    }

    @GetMapping
    public ApiResponse<List<Course>> list() {
        return ApiResponse.ok(courseMapper.selectList(new LambdaQueryWrapper<>()));
    }

    @GetMapping("/{id}")
    public ApiResponse<Course> detail(@PathVariable Long id) {
        Course c = courseMapper.selectById(id);
        if (c == null) {
            return ApiResponse.fail(ResponseCode.NOT_FOUND, "课程不存在");
        }
        return ApiResponse.ok(c);
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public ApiResponse<Void> create(@Valid @RequestBody CourseDTO dto) {
        Course exists = courseMapper.selectOne(new LambdaQueryWrapper<Course>().eq(Course::getCourseCode, dto.getCourseCode()));
        if (exists != null) {
            return ApiResponse.fail(ResponseCode.PARAM_ERROR, "课程编号已存在");
        }
        Course c = Course.builder()
                .courseCode(dto.getCourseCode())
                .courseName(dto.getCourseName())
                .courseType(dto.getCourseType())
                .description(dto.getDescription())
                .credits(dto.getCredits() != null ? BigDecimal.valueOf(dto.getCredits()) : null)
                .build();
        courseMapper.insert(c);
        return ApiResponse.ok();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ApiResponse<Void> update(@PathVariable Long id, @Valid @RequestBody CourseDTO dto) {
        Course c = courseMapper.selectById(id);
        if (c == null) {
            return ApiResponse.fail(ResponseCode.NOT_FOUND, "课程不存在");
        }
        Course exists = courseMapper.selectOne(new LambdaQueryWrapper<Course>()
                .eq(Course::getCourseCode, dto.getCourseCode())
                .ne(Course::getId, id));
        if (exists != null) {
            return ApiResponse.fail(ResponseCode.PARAM_ERROR, "课程编号已存在");
        }
        c.setCourseCode(dto.getCourseCode());
        c.setCourseName(dto.getCourseName());
        c.setCourseType(dto.getCourseType());
        c.setDescription(dto.getDescription());
        c.setCredits(dto.getCredits() != null ? BigDecimal.valueOf(dto.getCredits()) : null);
        courseMapper.updateById(c);
        return ApiResponse.ok();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        Course c = courseMapper.selectById(id);
        if (c == null) {
            return ApiResponse.fail(ResponseCode.NOT_FOUND, "课程不存在");
        }
        courseMapper.deleteById(id);
        return ApiResponse.ok();
    }
}
