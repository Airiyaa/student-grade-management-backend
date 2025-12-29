package com.xx.sgm.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xx.sgm.common.ApiResponse;
import com.xx.sgm.common.BizException;
import com.xx.sgm.common.ResponseCode;
import com.xx.sgm.converter.UserConverter;
import com.xx.sgm.dto.PasswordChangeDTO;
import com.xx.sgm.entity.User;
import com.xx.sgm.mapper.UserMapper;
import com.xx.sgm.util.SecurityUtil;
import com.xx.sgm.vo.UserVO;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/profile")
public class UserProfileController {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public UserProfileController(UserMapper userMapper, PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<UserVO> getCurrentUser() {
        String username = SecurityUtil.getCurrentUsername();
        if (username == null) {
            return ApiResponse.fail(ResponseCode.UNAUTHORIZED);
        }
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getUsername, username));
        if (user == null) {
            return ApiResponse.fail(ResponseCode.NOT_FOUND, "用户不存在");
        }
        return ApiResponse.ok(UserConverter.toVO(user));
    }

    @PutMapping("/password")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<Void> changePassword(@Valid @RequestBody PasswordChangeDTO dto) {
        String username = SecurityUtil.getCurrentUsername();
        if (username == null) {
            return ApiResponse.fail(ResponseCode.UNAUTHORIZED);
        }
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getUsername, username));
        if (user == null) {
            return ApiResponse.fail(ResponseCode.NOT_FOUND, "用户不存在");
        }
        if (!passwordEncoder.matches(dto.getOldPassword(), user.getPassword())) {
            return ApiResponse.fail(ResponseCode.PARAM_ERROR, "原密码错误");
        }
        user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        userMapper.updateById(user);
        return ApiResponse.ok();
    }
}
