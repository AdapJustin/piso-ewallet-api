package com.ja.projects.pisoewalletapi.dto.auth;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {
    private UUID userId;
    private String phoneNumber;
    private String accountNum;
    private String accessToken;
    private String refreshToken;
}
