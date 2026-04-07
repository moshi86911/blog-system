package com.example.blog.service;

import com.example.blog.dto.request.LoginRequest;
import com.example.blog.dto.request.RegisterRequest;
import com.example.blog.entity.User;

public interface UserService {

    User register(RegisterRequest request);

    String login(LoginRequest request);

    User getUserById(Long id);

    User getUserByUsername(String username);
}
