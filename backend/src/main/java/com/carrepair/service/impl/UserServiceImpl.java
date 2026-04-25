package com.carrepair.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.carrepair.common.BizException;
import com.carrepair.dto.*;
import com.carrepair.entity.SysUser;
import com.carrepair.mapper.SysUserMapper;
import com.carrepair.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private static final Set<String> ALLOWED_ROLES = Set.of("ADMIN", "SERVICE_ADVISOR", "TECHNICIAN", "CASHIER");

    private final SysUserMapper sysUserMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public List<UserResponse> listUsers() {
        requireOperator();
        return sysUserMapper.selectList(new QueryWrapper<SysUser>().orderByAsc("id"))
            .stream()
            .map(this::toResponse)
            .toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserResponse createUser(UserCreateRequest request) {
        SysUser operator = requireOperator();
        validateRole(request.getRole());
        ensureRoleManageable(operator, null, request.getRole());

        if (sysUserMapper.selectByUsername(request.getUsername()) != null) {
            throw new BizException("username already exists");
        }

        SysUser user = new SysUser();
        user.setUsername(request.getUsername());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setFullName(request.getFullName());
        user.setRole(request.getRole());
        user.setStatus(request.getStatus() == null ? 1 : request.getStatus());
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        sysUserMapper.insert(user);

        return toResponse(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserResponse updateUser(Long id, UserUpdateRequest request) {
        SysUser operator = requireOperator();
        validateRole(request.getRole());

        SysUser target = requireUser(id);
        ensureRoleManageable(operator, target, request.getRole());

        target.setFullName(request.getFullName());
        target.setRole(request.getRole());
        target.setStatus(request.getStatus());
        target.setUpdatedAt(LocalDateTime.now());
        sysUserMapper.updateById(target);
        return toResponse(target);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void resetPassword(Long id, UserResetPasswordRequest request) {
        SysUser operator = requireOperator();
        SysUser target = requireUser(id);
        ensureRoleManageable(operator, target, null);

        target.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        target.setUpdatedAt(LocalDateTime.now());
        sysUserMapper.updateById(target);
    }

    private void validateRole(String role) {
        if (!ALLOWED_ROLES.contains(role)) {
            throw new BizException("invalid role");
        }
    }

    private SysUser requireUser(Long id) {
        SysUser user = sysUserMapper.selectById(id);
        if (user == null) {
            throw new BizException("user not found");
        }
        return user;
    }

    private SysUser requireOperator() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getPrincipal() == null) {
            throw new AccessDeniedException("access denied");
        }

        String username = String.valueOf(authentication.getPrincipal());
        SysUser operator = sysUserMapper.selectByUsername(username);
        if (operator == null || operator.getStatus() != 1) {
            throw new AccessDeniedException("access denied");
        }

        if (!"ADMIN".equals(operator.getRole())) {
            throw new AccessDeniedException("access denied");
        }

        return operator;
    }

    private void ensureRoleManageable(SysUser operator, SysUser target, String assignRole) {
        if ("ADMIN".equals(operator.getRole())) {
            return;
        }

        if (target != null && "ADMIN".equals(target.getRole())) {
            throw new AccessDeniedException("access denied");
        }

        if (assignRole != null && "ADMIN".equals(assignRole)) {
            throw new AccessDeniedException("access denied");
        }
    }

    private UserResponse toResponse(SysUser user) {
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setFullName(user.getFullName());
        response.setRole(user.getRole());
        response.setStatus(user.getStatus());
        response.setCreatedAt(user.getCreatedAt());
        response.setUpdatedAt(user.getUpdatedAt());
        return response;
    }
}
