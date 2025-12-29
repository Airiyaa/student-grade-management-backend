package com.xx.sgm.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xx.sgm.common.ApiResponse;
import com.xx.sgm.common.PageResponse;
import com.xx.sgm.entity.LoginLog;
import com.xx.sgm.entity.OperationLog;
import com.xx.sgm.mapper.LoginLogMapper;
import com.xx.sgm.mapper.OperationLogMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/logs")
public class LogController {

    private final LoginLogMapper loginLogMapper;
    private final OperationLogMapper operationLogMapper;

    public LogController(LoginLogMapper loginLogMapper, OperationLogMapper operationLogMapper) {
        this.loginLogMapper = loginLogMapper;
        this.operationLogMapper = operationLogMapper;
    }

    @GetMapping("/login")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ApiResponse<PageResponse<LoginLog>> loginLogs(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "20") long size) {
        Page<LoginLog> page = new Page<>(current, size);
        Page<LoginLog> result = loginLogMapper.selectPage(page, new LambdaQueryWrapper<LoginLog>().orderByDesc(LoginLog::getCreateTime));
        return ApiResponse.ok(PageResponse.of(result.getRecords(), result.getTotal(), result.getSize(), result.getCurrent()));
    }

    @GetMapping("/operation")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ApiResponse<PageResponse<OperationLog>> operationLogs(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "20") long size) {
        Page<OperationLog> page = new Page<>(current, size);
        Page<OperationLog> result = operationLogMapper.selectPage(page, new LambdaQueryWrapper<OperationLog>().orderByDesc(OperationLog::getCreateTime));
        return ApiResponse.ok(PageResponse.of(result.getRecords(), result.getTotal(), result.getSize(), result.getCurrent()));
    }
}
