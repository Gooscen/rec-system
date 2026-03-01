package com.recommendation.controller;

import com.recommendation.common.Result;
import com.recommendation.dto.LoginRequest;
import com.recommendation.dto.LoginResponse;
import com.recommendation.dto.RegisterRequest;
import com.recommendation.entity.User;
import com.recommendation.service.UserService;
import com.recommendation.utils.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final JwtUtils jwtUtils;

    @PostMapping("/register")
    public Result<LoginResponse> register(@RequestBody RegisterRequest req) {
        if (req.getUsername() == null || req.getUsername().isBlank() || req.getPassword() == null || req.getPassword().isBlank()) {
            return Result.error(400, "用户名和密码不能为空");
        }
        User user = userService.register(req.getUsername().trim(), req.getPassword());
        String token = jwtUtils.generate(user.getUserId(), user.getRole());
        return Result.success(new LoginResponse(token, user.getUserId(), user.getUsername(), user.getRole()));
    }

    @PostMapping("/login")
    public Result<LoginResponse> login(@RequestBody LoginRequest req) {
        if (req.getUsername() == null || req.getUsername().isBlank() || req.getPassword() == null) {
            return Result.error(400, "用户名和密码不能为空");
        }
        User user = userService.getByUsername(req.getUsername().trim());
        if (user == null || user.getStatus() != 1) {
            return Result.error(401, "用户名或密码错误");
        }
        if (!userService.checkPassword(user, req.getPassword())) {
            return Result.error(401, "用户名或密码错误");
        }
        String token = jwtUtils.generate(user.getUserId(), user.getRole());
        return Result.success(new LoginResponse(token, user.getUserId(), user.getUsername(), user.getRole()));
    }
}
