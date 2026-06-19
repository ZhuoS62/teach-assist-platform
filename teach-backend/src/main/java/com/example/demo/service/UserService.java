package com.example.demo.service;

import com.example.demo.dto.LoginRequest;
import com.example.demo.dto.LoginResponse;
import com.example.demo.entity.User;

public interface UserService {

    LoginResponse login(LoginRequest request);

    User register(User user);

    User getById(Long id);

    void updateProfile(User user);

    void changePassword(Long userId, String oldPassword, String newPassword);
}
