package com.recommendation.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.recommendation.entity.User;
import com.recommendation.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public User getById(String userId) {
        return userMapper.selectById(userId);
    }

    public User getByUsername(String username) {
        return userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getUsername, username));
    }

    public User register(String username, String rawPassword) {
        if (getByUsername(username) != null) {
            throw new RuntimeException("用户名已存在");
        }
        User user = new User();
        user.setUserId("u_" + UUID.randomUUID().toString().replace("-", "").substring(0, 24));
        user.setUsername(username);
        user.setPasswordHash(passwordEncoder.encode(rawPassword));
        user.setRole(0);
        user.setStatus(1);
        userMapper.insert(user);
        return user;
    }

    public boolean checkPassword(User user, String rawPassword) {
        return user != null && passwordEncoder.matches(rawPassword, user.getPasswordHash());
    }

    public Page<User> listAdmin(int page, int size, String keyword) {
        Page<User> p = new Page<>(page, size);
        LambdaQueryWrapper<User> q = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isBlank()) {
            q.like(User::getUsername, keyword);
        }
        q.orderByDesc(User::getCreatedAt);
        return userMapper.selectPage(p, q);
    }

    public boolean updateStatus(String userId, Integer status) {
        User u = userMapper.selectById(userId);
        if (u == null) return false;
        u.setStatus(status);
        return userMapper.updateById(u) > 0;
    }

    public void ensurePasswordsInitialized() {
        User admin = getByUsername("admin");
        if (admin != null) {
            admin.setPasswordHash(passwordEncoder.encode("admin123"));
            userMapper.updateById(admin);
        }
        for (User u : userMapper.selectList(new LambdaQueryWrapper<User>().eq(User::getRole, 0))) {
            if (u != null && !"admin".equals(u.getUsername())) {
                u.setPasswordHash(passwordEncoder.encode("user123"));
                userMapper.updateById(u);
            }
        }
    }
}
