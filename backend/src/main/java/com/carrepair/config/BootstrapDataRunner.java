package com.carrepair.config;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.carrepair.entity.SysUser;
import com.carrepair.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class BootstrapDataRunner implements CommandLineRunner {

    private final SysUserMapper sysUserMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        Long count = sysUserMapper.selectCount(new QueryWrapper<SysUser>());
        if (count != null && count > 0) {
            return;
        }

        List<SysUser> users = List.of(
            buildUser("admin", "管理员", "ADMIN", "Admin@123"),
            buildUser("advisor", "接待员", "SERVICE_ADVISOR", "Advisor@123"),
            buildUser("tech", "维修技师", "TECHNICIAN", "Tech@123"),
            buildUser("cashier", "收银员", "CASHIER", "Cashier@123")
        );

        for (SysUser user : users) {
            sysUserMapper.insert(user);
        }
    }

    private SysUser buildUser(String username, String fullName, String role, String rawPassword) {
        SysUser user = new SysUser();
        user.setUsername(username);
        user.setFullName(fullName);
        user.setRole(role);
        user.setPasswordHash(passwordEncoder.encode(rawPassword));
        user.setStatus(1);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        return user;
    }
}
