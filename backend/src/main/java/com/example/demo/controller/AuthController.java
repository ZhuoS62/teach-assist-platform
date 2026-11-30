package com.example.demo.controller;

import com.example.demo.annotation.RequireRole;
import com.example.demo.constant.Constants;
import com.example.demo.dto.Result;
import com.example.demo.dto.LoginRequest;
import com.example.demo.dto.LoginResponse;
import com.example.demo.entity.User;
import com.example.demo.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return Result.ok(userService.login(request));
    }

    @PostMapping("/register")
    public Result<User> register(@RequestBody User user) {
        return Result.ok(userService.register(user));
    }

    @GetMapping("/me")
    public Result<User> currentUser(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute(Constants.REQUEST_USER_ID);
        return Result.ok(userService.getById(userId));
    }

    @PutMapping("/password")
    public Result<Void> changePassword(HttpServletRequest request,
                                       @RequestParam String oldPassword,
                                       @RequestParam String newPassword) {
        Long userId = (Long) request.getAttribute(Constants.REQUEST_USER_ID);
        userService.changePassword(userId, oldPassword, newPassword);
        return Result.ok();
    }
}
