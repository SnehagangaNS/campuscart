package com.campuscart.service;

import com.campuscart.dto.AuthResponse;
import com.campuscart.dto.LoginRequest;
import com.campuscart.dto.RegisterRequest;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
}
