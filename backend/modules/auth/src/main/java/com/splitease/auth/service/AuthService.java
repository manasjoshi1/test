package com.splitease.auth.service;

import com.splitease.auth.dto.AuthResponse;
import com.splitease.auth.dto.LoginRequest;
import com.splitease.auth.dto.RegisterRequest;
import com.splitease.users.dto.UserDto;

import java.util.UUID;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
    UserDto getCurrentUser(UUID userId);
}
