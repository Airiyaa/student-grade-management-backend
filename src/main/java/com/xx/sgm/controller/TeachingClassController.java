package com.xx.sgm.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xx.sgm.common.ApiResponse;
import com.xx.sgm.common.ResponseCode;
import com.xx.sgm.dto.TeachingClassDTO;
import com.xx.sgm.entity.Course;
import com.xx.sgm.entity.TeachingClass;
import com.xx.sgm.entity.User;
import com.xx.sgm.mapper.CourseMapper;
import com.xx.sgm.mapper.TeachingClassMapper;
import com.xx.sgm.mapper.UserMapper;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/classes")
public class TeachingClassController {

    private final TeachingClassMapper teachingClassMapper;
    private final CourseMapper courseMapper;
    private final UserMapper userMapper;

    public TeachingClassController(TeachingClassMapper teachingClassMapper, CourseMapper courseMapper, UserMapper userMapper) {
        this.teachingClassMapper = teachingClassMapper;
        this.courseMapper = courseMapper;
        this.userMapper = userMapper;
    }

    @GetMapping
    public ApiResponse<List<TeachingClass>> list() {
        return ApiResponse.ok(teachingClassMapper.selectList(new LambdaQueryWrapper<>()));
    }

    @GetMapping("/{id}")
    public ApiResponse<TeachingClass> detail(@PathVariable Long id) {
        TeachingClass tc = teachingClassMapper.selectById(id);
        if (tc == null) {
            return ApiResponse.fail(ResponseCode.NOT_FOUND, "教学班不存在");
        }
        return ApiResponse.ok(tc);
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ADMIN') or hasAuthority('TEACHER')")
    public ApiResponse<Void> create(@Valid @RequestBody TeachingClassDTO dto) {
        Course course = courseMapper.selectById(dto.getCourseId());
        if (course == null) {
            return ApiResponse.fail(ResponseCode.NOT_FOUND, "课程不存在");
        }
        User teacher = userMapper.selectById(dto.getTeacherId());
        if (teacher == null) {
            return ApiResponse.fail(ResponseCode.NOT_FOUND, "教师不存在");
        }
        TeachingClass tc = TeachingClass.builder()
                .classCode(dto.getClassCode())
                .courseId(dto.getCourseId())
                .teacherId(dto.getTeacherId())
                .semester(dto.getSemester())
                .capacity(dto.getCapacity())
                .currentCount(0)
                .build();
        teachingClassMapper.insert(tc);
        return ApiResponse.ok();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN') or hasAuthority('TEACHER')")
    public ApiResponse<Void> update(@PathVariable Long id, @Valid @RequestBody TeachingClassDTO dto) {
        TeachingClass tc = teachingClassMapper.selectById(id);
        if (tc == null) {
            return ApiResponse.fail(ResponseCode.NOT_FOUND, "教学班不存在");
        }
        Course course = courseMapper.selectById(dto.getCourseId());
        if (course == null) {
            return ApiResponse.fail(ResponseCode.NOT_FOUND, "课程不存在");
        }
        User teacher = userMapper.selectById(dto.getTeacherId());
        if (teacher == null) {
            return ApiResponse.fail(ResponseCode.NOT_FOUND, "教师不存在");
        }
        tc.setClassCode(dto.getClassCode());
        tc.setCourseId(dto.getCourseId());
        tc.setTeacherId(dto.getTeacherId());
        tc.setSemester(dto.getSemester());
        tc.setCapacity(dto.getCapacity());
        teachingClassMapper.updateById(tc);
        return ApiResponse.ok();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        TeachingClass tc = teachingClassMapper.selectById(id);
        if (tc == null) {
            return ApiResponse.fail(ResponseCode.NOT_FOUND, "教学班不存在");
        }
        teachingClassMapper.deleteById(id);
        return ApiResponse.ok();
    }
}
