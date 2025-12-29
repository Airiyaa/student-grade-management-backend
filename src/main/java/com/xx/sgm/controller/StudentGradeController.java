package com.xx.sgm.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xx.sgm.common.ApiResponse;
import com.xx.sgm.common.ResponseCode;
import com.xx.sgm.entity.Grade;
import com.xx.sgm.entity.User;
import com.xx.sgm.mapper.GradeMapper;
import com.xx.sgm.mapper.UserMapper;
import com.xx.sgm.util.SecurityUtil;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/student/grades")
public class StudentGradeController {

    private final GradeMapper gradeMapper;
    private final UserMapper userMapper;

    public StudentGradeController(GradeMapper gradeMapper, UserMapper userMapper) {
        this.gradeMapper = gradeMapper;
        this.userMapper = userMapper;
    }

    @GetMapping("/my")
    @PreAuthorize("hasAuthority('STUDENT')")
    public ApiResponse<List<Grade>> getMyGrades() {
        String username = SecurityUtil.getCurrentUsername();
        if (username == null) {
            return ApiResponse.fail(ResponseCode.UNAUTHORIZED);
        }
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getUsername, username));
        if (user == null) {
            return ApiResponse.fail(ResponseCode.NOT_FOUND, "用户不存在");
        }
        List<Grade> grades = gradeMapper.selectList(new LambdaQueryWrapper<Grade>()
                .eq(Grade::getStudentId, user.getId())
                .orderByDesc(Grade::getCreateTime));
        return ApiResponse.ok(grades);
    }

    @GetMapping("/class/{classId}")
    @PreAuthorize("hasAuthority('STUDENT')")
    public ApiResponse<Grade> getMyGradeByClass(@PathVariable Long classId) {
        String username = SecurityUtil.getCurrentUsername();
        if (username == null) {
            return ApiResponse.fail(ResponseCode.UNAUTHORIZED);
        }
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getUsername, username));
        if (user == null) {
            return ApiResponse.fail(ResponseCode.NOT_FOUND, "用户不存在");
        }
        Grade grade = gradeMapper.selectOne(new LambdaQueryWrapper<Grade>()
                .eq(Grade::getStudentId, user.getId())
                .eq(Grade::getClassId, classId)
                .last("LIMIT 1"));
        if (grade == null) {
            return ApiResponse.fail(ResponseCode.NOT_FOUND, "未找到该课程的成绩");
        }
        return ApiResponse.ok(grade);
    }
}
