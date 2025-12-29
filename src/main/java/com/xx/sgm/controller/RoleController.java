package com.xx.sgm.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xx.sgm.common.ApiResponse;
import com.xx.sgm.common.ResponseCode;
import com.xx.sgm.dto.RoleDTO;
import com.xx.sgm.entity.Role;
import com.xx.sgm.entity.RolePermission;
import com.xx.sgm.mapper.RoleMapper;
import com.xx.sgm.mapper.RolePermissionMapper;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/roles")
public class RoleController {

    private final RoleMapper roleMapper;
    private final RolePermissionMapper rolePermissionMapper;

    public RoleController(RoleMapper roleMapper, RolePermissionMapper rolePermissionMapper) {
        this.roleMapper = roleMapper;
        this.rolePermissionMapper = rolePermissionMapper;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public ApiResponse<List<Role>> list() {
        return ApiResponse.ok(roleMapper.selectList(new LambdaQueryWrapper<>()));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public ApiResponse<Void> create(@Valid @RequestBody RoleDTO dto) {
        Role exists = roleMapper.selectOne(new LambdaQueryWrapper<Role>().eq(Role::getCode, dto.getCode()));
        if (exists != null) {
            return ApiResponse.fail(ResponseCode.PARAM_ERROR, "角色编码已存在");
        }
        Role role = Role.builder()
                .name(dto.getName())
                .code(dto.getCode())
                .status(dto.getStatus())
                .build();
        roleMapper.insert(role);
        return ApiResponse.ok();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ApiResponse<Void> update(@PathVariable Long id, @Valid @RequestBody RoleDTO dto) {
        Role role = roleMapper.selectById(id);
        if (role == null) {
            return ApiResponse.fail(ResponseCode.NOT_FOUND, "角色不存在");
        }
        Role exists = roleMapper.selectOne(new LambdaQueryWrapper<Role>()
                .eq(Role::getCode, dto.getCode())
                .ne(Role::getId, id));
        if (exists != null) {
            return ApiResponse.fail(ResponseCode.PARAM_ERROR, "角色编码已存在");
        }
        role.setName(dto.getName());
        role.setCode(dto.getCode());
        role.setStatus(dto.getStatus());
        roleMapper.updateById(role);
        return ApiResponse.ok();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        Role role = roleMapper.selectById(id);
        if (role == null) {
            return ApiResponse.fail(ResponseCode.NOT_FOUND, "角色不存在");
        }
        roleMapper.deleteById(id);
        rolePermissionMapper.delete(new LambdaQueryWrapper<RolePermission>().eq(RolePermission::getRoleId, id));
        return ApiResponse.ok();
    }

    @PostMapping("/{id}/permissions")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ApiResponse<Void> bindPermissions(@PathVariable Long id, @RequestBody List<Long> permIds) {
        Role role = roleMapper.selectById(id);
        if (role == null) {
            return ApiResponse.fail(ResponseCode.NOT_FOUND, "角色不存在");
        }
        rolePermissionMapper.delete(new LambdaQueryWrapper<RolePermission>().eq(RolePermission::getRoleId, id));
        for (Long pid : permIds) {
            RolePermission rp = RolePermission.builder().roleId(id).permId(pid).build();
            rolePermissionMapper.insert(rp);
        }
        return ApiResponse.ok();
    }
}
