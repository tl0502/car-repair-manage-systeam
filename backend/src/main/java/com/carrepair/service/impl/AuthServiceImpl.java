package com.carrepair.service.impl;

import com.carrepair.common.BizException;
import com.carrepair.dto.LoginRequest;
import com.carrepair.dto.LoginResponse;
import com.carrepair.entity.SysUser;
import com.carrepair.mapper.SysUserMapper;
import com.carrepair.security.JwtUtil;
import com.carrepair.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final SysUserMapper sysUserMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Override
    public LoginResponse login(LoginRequest request) {
        SysUser user = sysUserMapper.selectByUsername(request.getUsername());
        if (user == null || user.getStatus() != 1) {
            throw new BizException("user not found or disabled");
        }
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new BizException("invalid username or password");
        }
        String token = jwtUtil.createToken(user.getUsername(), user.getRole(), user.getId());
        return new LoginResponse(token, user.getUsername(), user.getFullName(), user.getRole());
    }
}
