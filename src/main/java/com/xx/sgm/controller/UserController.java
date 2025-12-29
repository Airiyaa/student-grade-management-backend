package com.xx.sgm.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xx.sgm.common.ApiResponse;
import com.xx.sgm.common.PageResponse;
import com.xx.sgm.common.ResponseCode;
import com.xx.sgm.converter.UserConverter;
import com.xx.sgm.dto.UserCreateDTO;
import com.xx.sgm.dto.UserUpdateDTO;
import com.xx.sgm.entity.User;
import com.xx.sgm.entity.UserRole;
import com.xx.sgm.mapper.UserMapper;
import com.xx.sgm.mapper.UserRoleMapper;
import com.xx.sgm.vo.UserVO;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserMapper userMapper;
    private final UserRoleMapper userRoleMapper;
    private final PasswordEncoder passwordEncoder;

    public UserController(UserMapper userMapper, UserRoleMapper userRoleMapper, PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.userRoleMapper = userRoleMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public ApiResponse<PageResponse<UserVO>> list(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size) {
        Page<User> page = new Page<>(current, size);
        Page<User> result = userMapper.selectPage(page, new LambdaQueryWrapper<>());
        List<UserVO> vos = result.getRecords().stream()
                .map(UserConverter::toVO)
                .collect(Collectors.toList());
        return ApiResponse.ok(PageResponse.of(vos, result.getTotal(), result.getSize(), result.getCurrent()));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ApiResponse<UserVO> get(@PathVariable Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            return ApiResponse.fail(ResponseCode.NOT_FOUND, "用户不存在");
        }
        return ApiResponse.ok(UserConverter.toVO(user));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public ApiResponse<Void> create(@Valid @RequestBody UserCreateDTO dto) {
        User exists = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getUsername, dto.getUsername()));
        if (exists != null) {
            return ApiResponse.fail(ResponseCode.USERNAME_EXISTS);
        }
        User user = User.builder()
                .username(dto.getUsername())
                .password(passwordEncoder.encode(dto.getPassword()))
                .email(dto.getEmail())
                .realName(dto.getRealName())
                .status(dto.getStatus())
                .build();
        userMapper.insert(user);
        return ApiResponse.ok();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ApiResponse<Void> update(@PathVariable Long id, @Valid @RequestBody UserUpdateDTO dto) {
        User user = userMapper.selectById(id);
        if (user == null) {
            return ApiResponse.fail(ResponseCode.NOT_FOUND, "用户不存在");
        }
        if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(dto.getPassword()));
        }
        user.setEmail(dto.getEmail());
        user.setRealName(dto.getRealName());
        user.setStatus(dto.getStatus());
        userMapper.updateById(user);
        return ApiResponse.ok();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            return ApiResponse.fail(ResponseCode.NOT_FOUND, "用户不存在");
        }
        userMapper.deleteById(id);
        userRoleMapper.delete(new LambdaQueryWrapper<UserRole>().eq(UserRole::getUserId, id));
        return ApiResponse.ok();
    }

    @PostMapping("/{id}/roles")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ApiResponse<Void> bindRoles(@PathVariable Long id, @RequestBody List<Long> roleIds) {
        User user = userMapper.selectById(id);
        if (user == null) {
            return ApiResponse.fail(ResponseCode.NOT_FOUND, "用户不存在");
        }
        userRoleMapper.delete(new LambdaQueryWrapper<UserRole>().eq(UserRole::getUserId, id));
        for (Long roleId : roleIds) {
            UserRole ur = UserRole.builder().userId(id).roleId(roleId).build();
            userRoleMapper.insert(ur);
        }
        return ApiResponse.ok();
    }
}
