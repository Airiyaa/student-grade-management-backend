package com.xx.sgm.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xx.sgm.common.ApiResponse;
import com.xx.sgm.common.ResponseCode;
import com.xx.sgm.dto.EnrollDTO;
import com.xx.sgm.entity.ClassStudent;
import com.xx.sgm.entity.TeachingClass;
import com.xx.sgm.entity.User;
import com.xx.sgm.mapper.ClassStudentMapper;
import com.xx.sgm.mapper.TeachingClassMapper;
import com.xx.sgm.mapper.UserMapper;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/classes")
public class SelectionController {

    private final ClassStudentMapper classStudentMapper;
    private final TeachingClassMapper teachingClassMapper;
    private final UserMapper userMapper;

    public SelectionController(ClassStudentMapper classStudentMapper, TeachingClassMapper teachingClassMapper, UserMapper userMapper) {
        this.classStudentMapper = classStudentMapper;
        this.teachingClassMapper = teachingClassMapper;
        this.userMapper = userMapper;
    }

    @GetMapping("/{id}/students")
    @PreAuthorize("hasAuthority('ADMIN') or hasAuthority('TEACHER')")
    public ApiResponse<List<ClassStudent>> listStudents(@PathVariable Long id) {
        TeachingClass tc = teachingClassMapper.selectById(id);
        if (tc == null) {
            return ApiResponse.fail(ResponseCode.NOT_FOUND, "教学班不存在");
        }
        return ApiResponse.ok(classStudentMapper.selectList(new LambdaQueryWrapper<ClassStudent>().eq(ClassStudent::getClassId, id)));
    }

    @PostMapping("/{id}/enroll")
    @Transactional
    @PreAuthorize("hasAuthority('STUDENT') or hasAuthority('ADMIN')")
    public ApiResponse<Void> enroll(@PathVariable Long id, @Valid @RequestBody EnrollDTO dto) {
        TeachingClass tc = teachingClassMapper.selectById(id);
        if (tc == null) {
            return ApiResponse.fail(ResponseCode.NOT_FOUND, "教学班不存在");
        }
        User student = userMapper.selectById(dto.getStudentId());
        if (student == null) {
            return ApiResponse.fail(ResponseCode.NOT_FOUND, "学生不存在");
        }
        Long count = classStudentMapper.selectCount(new LambdaQueryWrapper<ClassStudent>()
                .eq(ClassStudent::getClassId, id)
                .eq(ClassStudent::getStudentId, dto.getStudentId()));
        if (count != null && count > 0) {
            return ApiResponse.fail(ResponseCode.ALREADY_ENROLLED);
        }
        // 检查是否已选同一课程的其他教学班
        List<ClassStudent> existing = classStudentMapper.selectList(
                new LambdaQueryWrapper<ClassStudent>().eq(ClassStudent::getStudentId, dto.getStudentId()));
        for (ClassStudent cs : existing) {
            TeachingClass existingTc = teachingClassMapper.selectById(cs.getClassId());
            if (existingTc != null && existingTc.getCourseId().equals(tc.getCourseId())) {
                return ApiResponse.fail(ResponseCode.ALREADY_ENROLLED, "已选该课程的其他教学班");
            }
        }
        if (tc.getCurrentCount() >= tc.getCapacity()) {
            return ApiResponse.fail(ResponseCode.CAPACITY_FULL);
        }
        ClassStudent cs = ClassStudent.builder()
                .classId(id)
                .studentId(dto.getStudentId())
                .enrollTime(LocalDateTime.now())
                .build();
        classStudentMapper.insert(cs);
        tc.setCurrentCount(tc.getCurrentCount() + 1);
        teachingClassMapper.updateById(tc);
        return ApiResponse.ok();
    }

    @DeleteMapping("/{id}/enroll")
    @Transactional
    @PreAuthorize("hasAuthority('STUDENT') or hasAuthority('ADMIN')")
    public ApiResponse<Void> drop(@PathVariable Long id, @Valid @RequestBody EnrollDTO dto) {
        TeachingClass tc = teachingClassMapper.selectById(id);
        if (tc == null) {
            return ApiResponse.fail(ResponseCode.NOT_FOUND, "教学班不存在");
        }
        Long deleted = classStudentMapper.selectCount(new LambdaQueryWrapper<ClassStudent>()
                .eq(ClassStudent::getClassId, id)
                .eq(ClassStudent::getStudentId, dto.getStudentId()));
        if (deleted == null || deleted == 0) {
            return ApiResponse.fail(ResponseCode.NOT_FOUND, "未选该班级");
        }
        classStudentMapper.delete(new LambdaQueryWrapper<ClassStudent>()
                .eq(ClassStudent::getClassId, id)
                .eq(ClassStudent::getStudentId, dto.getStudentId()));
        if (tc.getCurrentCount() > 0) {
            tc.setCurrentCount(tc.getCurrentCount() - 1);
            teachingClassMapper.updateById(tc);
        }
        return ApiResponse.ok();
    }
}
