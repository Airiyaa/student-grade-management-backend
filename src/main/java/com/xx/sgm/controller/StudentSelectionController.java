package com.xx.sgm.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xx.sgm.common.ApiResponse;
import com.xx.sgm.common.ResponseCode;
import com.xx.sgm.entity.ClassStudent;
import com.xx.sgm.entity.TeachingClass;
import com.xx.sgm.entity.User;
import com.xx.sgm.mapper.ClassStudentMapper;
import com.xx.sgm.mapper.TeachingClassMapper;
import com.xx.sgm.mapper.UserMapper;
import com.xx.sgm.util.SecurityUtil;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/student/selections")
public class StudentSelectionController {

    private final ClassStudentMapper classStudentMapper;
    private final TeachingClassMapper teachingClassMapper;
    private final UserMapper userMapper;

    public StudentSelectionController(ClassStudentMapper classStudentMapper, TeachingClassMapper teachingClassMapper, UserMapper userMapper) {
        this.classStudentMapper = classStudentMapper;
        this.teachingClassMapper = teachingClassMapper;
        this.userMapper = userMapper;
    }

    @GetMapping("/my")
    @PreAuthorize("hasAuthority('STUDENT')")
    public ApiResponse<List<TeachingClass>> getMySelections() {
        String username = SecurityUtil.getCurrentUsername();
        if (username == null) {
            return ApiResponse.fail(ResponseCode.UNAUTHORIZED);
        }
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getUsername, username));
        if (user == null) {
            return ApiResponse.fail(ResponseCode.NOT_FOUND, "用户不存在");
        }
        List<ClassStudent> selections = classStudentMapper.selectList(
                new LambdaQueryWrapper<ClassStudent>().eq(ClassStudent::getStudentId, user.getId()));
        List<Long> classIds = selections.stream()
                .map(ClassStudent::getClassId)
                .collect(Collectors.toList());
        if (classIds.isEmpty()) {
            return ApiResponse.ok(List.of());
        }
        List<TeachingClass> classes = teachingClassMapper.selectBatchIds(classIds);
        return ApiResponse.ok(classes);
    }
}
