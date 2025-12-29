package com.xx.sgm.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xx.sgm.common.ApiResponse;
import com.xx.sgm.common.ResponseCode;
import com.xx.sgm.dto.PermissionDTO;
import com.xx.sgm.entity.Permission;
import com.xx.sgm.mapper.PermissionMapper;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/permissions")
public class PermissionController {

    private final PermissionMapper permissionMapper;

    public PermissionController(PermissionMapper permissionMapper) {
        this.permissionMapper = permissionMapper;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public ApiResponse<List<Permission>> list() {
        return ApiResponse.ok(permissionMapper.selectList(new LambdaQueryWrapper<>()));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public ApiResponse<Void> create(@Valid @RequestBody PermissionDTO dto) {
        Permission exists = permissionMapper.selectOne(new LambdaQueryWrapper<Permission>().eq(Permission::getCode, dto.getCode()));
        if (exists != null) {
            return ApiResponse.fail(ResponseCode.PARAM_ERROR, "权限编码已存在");
        }
        Permission p = Permission.builder()
                .name(dto.getName())
                .code(dto.getCode())
                .type(dto.getType())
                .level(dto.getLevel())
                .status(dto.getStatus())
                .build();
        permissionMapper.insert(p);
        return ApiResponse.ok();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ApiResponse<Void> update(@PathVariable Long id, @Valid @RequestBody PermissionDTO dto) {
        Permission p = permissionMapper.selectById(id);
        if (p == null) {
            return ApiResponse.fail(ResponseCode.NOT_FOUND, "权限不存在");
        }
        Permission exists = permissionMapper.selectOne(new LambdaQueryWrapper<Permission>()
                .eq(Permission::getCode, dto.getCode())
                .ne(Permission::getId, id));
        if (exists != null) {
            return ApiResponse.fail(ResponseCode.PARAM_ERROR, "权限编码已存在");
        }
        p.setName(dto.getName());
        p.setCode(dto.getCode());
        p.setType(dto.getType());
        p.setLevel(dto.getLevel());
        p.setStatus(dto.getStatus());
        permissionMapper.updateById(p);
        return ApiResponse.ok();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        Permission p = permissionMapper.selectById(id);
        if (p == null) {
            return ApiResponse.fail(ResponseCode.NOT_FOUND, "权限不存在");
        }
        permissionMapper.deleteById(id);
        return ApiResponse.ok();
    }
}
