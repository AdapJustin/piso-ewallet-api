package com.ja.projects.pisoewalletapi.service.user;

import com.ja.projects.pisoewalletapi.dto.user.UserResponse;

import java.util.UUID;

public interface UserService {
    UserResponse getUser(UUID userId);
}
