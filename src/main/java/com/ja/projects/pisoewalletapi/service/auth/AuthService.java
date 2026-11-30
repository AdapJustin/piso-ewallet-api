package com.ja.projects.pisoewalletapi.service.auth;

import com.ja.projects.pisoewalletapi.dto.auth.AuthResponse;
import com.ja.projects.pisoewalletapi.dto.auth.LoginRequest;
import com.ja.projects.pisoewalletapi.dto.auth.LogoutRequest;
import com.ja.projects.pisoewalletapi.dto.auth.LogoutResponse;
import com.ja.projects.pisoewalletapi.dto.auth.RegisterRequest;

import java.util.UUID;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
    LogoutResponse logout(UUID userId, LogoutRequest request);
}
