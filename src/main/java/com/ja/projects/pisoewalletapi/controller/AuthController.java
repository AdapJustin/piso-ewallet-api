package com.ja.projects.pisoewalletapi.controller;

import com.ja.projects.pisoewalletapi.dto.GenericDto;
import com.ja.projects.pisoewalletapi.dto.auth.AuthResponse;
import com.ja.projects.pisoewalletapi.dto.auth.LoginRequest;
import com.ja.projects.pisoewalletapi.dto.auth.LogoutRequest;
import com.ja.projects.pisoewalletapi.dto.auth.LogoutResponse;
import com.ja.projects.pisoewalletapi.dto.auth.RegisterRequest;
import com.ja.projects.pisoewalletapi.service.auth.AuthService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.Authentication;

import java.util.UUID;

@RestController
@RequestMapping("/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public AuthResponse register(@RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/logout")
    public LogoutResponse logout(Authentication authentication,
                                  @RequestBody LogoutRequest request) {
        UUID userId = UUID.fromString(authentication.getName());
        return authService.logout(userId, request);
    }

    @PostMapping("/password-recovery")
    public GenericDto passwordRecovery(@RequestBody GenericDto request) {
        return new GenericDto();
    }

    @PostMapping("/refresh-token")
    public GenericDto refreshToken(@RequestBody GenericDto request) {
        return new GenericDto();
    }
}
