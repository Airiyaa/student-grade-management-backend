package com.xx.sgm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xx.sgm.common.BizException;
import com.xx.sgm.dto.AuthRequest;
import com.xx.sgm.dto.AuthResponse;
import com.xx.sgm.entity.LoginLog;
import com.xx.sgm.entity.User;
import com.xx.sgm.mapper.LoginLogMapper;
import com.xx.sgm.mapper.UserMapper;
import com.xx.sgm.security.JwtUtil;
import com.xx.sgm.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;
import java.util.Collections;

@Service
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;
    private final LoginLogMapper loginLogMapper;

    public AuthServiceImpl(AuthenticationManager authenticationManager, JwtUtil jwtUtil, PasswordEncoder passwordEncoder, UserMapper userMapper, LoginLogMapper loginLogMapper) {
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.passwordEncoder = passwordEncoder;
        this.userMapper = userMapper;
        this.loginLogMapper = loginLogMapper;
    }

    @Override
    public AuthResponse login(AuthRequest request) {
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getUsername, request.getUsername()));
        Long userId = user != null ? user.getId() : null;
        String ip = getClientIp();
        String userAgent = getUserAgent();

        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
            SecurityContextHolder.getContext().setAuthentication(authentication);
            var authorities = authentication.getAuthorities().stream().map(a -> a.getAuthority()).toList();
            String token = jwtUtil.generateToken(request.getUsername(), authorities);
            
            // 记录成功日志
            LoginLog log = LoginLog.builder()
                    .userId(userId)
                    .ip(ip)
                    .userAgent(userAgent)
                    .status(1)
                    .message("登录成功")
                    .createTime(LocalDateTime.now())
                    .build();
            loginLogMapper.insert(log);
            
            return new AuthResponse(token, 60 * 60 * 2);
        } catch (BadCredentialsException e) {
            // 记录失败日志
            LoginLog log = LoginLog.builder()
                    .userId(userId)
                    .ip(ip)
                    .userAgent(userAgent)
                    .status(0)
                    .message("用户名或密码错误")
                    .createTime(LocalDateTime.now())
                    .build();
            loginLogMapper.insert(log);
            throw e;
        }
    }

    private String getClientIp() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) return null;
        HttpServletRequest request = attributes.getRequest();
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }

    private String getUserAgent() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) return null;
        return attributes.getRequest().getHeader("User-Agent");
    }

    @Override
    public void register(AuthRequest request) {
        User exists = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getUsername, request.getUsername()));
        if (exists != null) {
            throw new BizException(com.xx.sgm.common.ResponseCode.USERNAME_EXISTS);
        }
        User user = User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .status(1)
                .build();
        userMapper.insert(user);
    }
}
