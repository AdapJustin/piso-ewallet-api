package com.ja.projects.pisoewalletapi.service.auth;

import com.ja.projects.pisoewalletapi.dto.auth.AuthResponse;
import com.ja.projects.pisoewalletapi.dto.auth.LoginRequest;
import com.ja.projects.pisoewalletapi.dto.auth.LogoutRequest;
import com.ja.projects.pisoewalletapi.dto.auth.LogoutResponse;
import com.ja.projects.pisoewalletapi.dto.auth.RegisterRequest;
import com.ja.projects.pisoewalletapi.entity.auths.Credentials;
import com.ja.projects.pisoewalletapi.entity.auths.RefreshToken;
import com.ja.projects.pisoewalletapi.entity.users.Profile;
import com.ja.projects.pisoewalletapi.entity.wallets.Account;
import com.ja.projects.pisoewalletapi.exception.ApiException;
import com.ja.projects.pisoewalletapi.repository.auths.CredentialsRepository;
import com.ja.projects.pisoewalletapi.repository.auths.RefreshTokenRepository;
import com.ja.projects.pisoewalletapi.repository.users.ProfileRepository;
import com.ja.projects.pisoewalletapi.repository.wallets.AccountRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HexFormat;
import java.util.UUID;

@Service
public class AuthServiceImpl implements AuthService {

    private final CredentialsRepository credentialsRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final ProfileRepository profileRepository;
    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;

    @Value("${jwt.issuer}")
    private String jwtIssuer;

    @Value("${jwt.access-token-expiry-minutes:15}")
    private long accessTokenExpiryMinutes;

    @Value("${jwt.refresh-token-expiry-days:30}")
    private long refreshTokenExpiryDays;

    public AuthServiceImpl(CredentialsRepository credentialsRepository,
                           RefreshTokenRepository refreshTokenRepository,
                           ProfileRepository profileRepository,
                           AccountRepository accountRepository,
                           PasswordEncoder passwordEncoder,
                           JwtEncoder jwtEncoder) {
        this.credentialsRepository = credentialsRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.profileRepository = profileRepository;
        this.accountRepository = accountRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtEncoder = jwtEncoder;
    }

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        validateRegisterRequest(request);

        if (credentialsRepository.findByPhoneNumber(request.getPhoneNumber()).isPresent()) {
            throw new ApiException(HttpStatus.CONFLICT, "Phone number is already registered");
        }

        UUID userId = UUID.randomUUID();

        Profile profile = new Profile();
        profile.setUserId(userId);
        profile.setFullName(request.getFullName());
        profile.setPhoneNumber(request.getPhoneNumber());
        profile.setStatus("ACTIVE");
        profileRepository.save(profile);

        Credentials credentials = new Credentials();
        credentials.setUserId(userId);
        credentials.setPhoneNumber(request.getPhoneNumber());
        credentials.setPassword(passwordEncoder.encode(request.getPassword()));
        credentialsRepository.save(credentials);

        String accountNum = generateAccountNum();
        Account account = new Account();
        account.setUserId(userId);
        account.setAccountNum(accountNum);
        account.setBalance(BigDecimal.ZERO);
        account.setCurrency("PHP");
        accountRepository.save(account);

        String refreshToken = issueRefreshToken(userId);

        return AuthResponse.builder()
            .userId(userId)
            .phoneNumber(request.getPhoneNumber())
            .accountNum(accountNum)
            .accessToken(issueAccessToken(userId))
            .refreshToken(refreshToken)
            .build();
    }

    @Override
    @Transactional
    public AuthResponse login(LoginRequest request) {
        if (request == null || request.getPhoneNumber() == null
            || request.getPassword() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Phone number and password are required");
        }

        Credentials credentials = credentialsRepository
            .findByPhoneNumber(request.getPhoneNumber())
            .orElseThrow(() -> new ApiException(
                HttpStatus.UNAUTHORIZED, "Invalid phone number or password"));

        if (!passwordEncoder.matches(request.getPassword(), credentials.getPassword())) {
            throw new ApiException(
                HttpStatus.UNAUTHORIZED, "Invalid phone number or password");
        }

        Account account = accountRepository.findByUserId(credentials.getUserId())
            .orElseThrow(() -> new ApiException(
                HttpStatus.NOT_FOUND, "Wallet account not found"));

        for (RefreshToken activeToken :
            refreshTokenRepository.findByUserIdAndRevokedAtIsNull(credentials.getUserId())) {
            activeToken.setRevokedAt(Instant.now());
        }

        String refreshToken = issueRefreshToken(credentials.getUserId());

        return AuthResponse.builder()
            .userId(credentials.getUserId())
            .phoneNumber(credentials.getPhoneNumber())
            .accountNum(account.getAccountNum())
            .accessToken(issueAccessToken(credentials.getUserId()))
            .refreshToken(refreshToken)
            .build();
    }

    @Override
    @Transactional
    public LogoutResponse logout(UUID userId, LogoutRequest request) {
        if (request == null || request.getRefreshToken() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Refresh token is required");
        }

        String tokenHash = hashToken(request.getRefreshToken());
        RefreshToken refreshToken = refreshTokenRepository.findByTokenHash(tokenHash)
            .orElseThrow(() -> new ApiException(
                HttpStatus.UNAUTHORIZED, "Refresh token is invalid"));

        if (!refreshToken.getUserId().equals(userId)) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Refresh token is invalid");
        }

        if (refreshToken.getRevokedAt() != null
            || refreshToken.getExpiresAt().isBefore(Instant.now())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Refresh token is invalid");
        }

        refreshToken.setRevokedAt(Instant.now());
        refreshTokenRepository.save(refreshToken);

        return LogoutResponse.builder().loggedOut(true).build();
    }

    private void validateRegisterRequest(RegisterRequest request) {
        if (request == null
            || request.getFullName() == null
            || request.getFullName().isBlank()
            || request.getPhoneNumber() == null
            || request.getPhoneNumber().isBlank()
            || request.getPassword() == null
            || request.getPassword().isBlank()) {
            throw new ApiException(
                HttpStatus.BAD_REQUEST,
                "Full name, phone number, and password are required");
        }
    }

    private String generateAccountNum() {
        String accountNum;
        do {
            long value = UUID.randomUUID().getMostSignificantBits() & Long.MAX_VALUE;
            accountNum = String.format("%016d", value % 10000000000000000L);
        } while (accountRepository.findByAccountNum(accountNum).isPresent());
        return accountNum;
    }

    private String issueRefreshToken(UUID userId) {
        String token = UUID.randomUUID().toString()
            + UUID.randomUUID();
        Instant now = Instant.now();

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUserId(userId);
        refreshToken.setTokenHash(hashToken(token));
        refreshToken.setExpiresAt(now.plus(
            refreshTokenExpiryDays, ChronoUnit.DAYS));
        refreshTokenRepository.save(refreshToken);

        return token;
    }

    private String issueAccessToken(UUID userId) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
            .issuer(jwtIssuer)
            .issuedAt(now)
            .expiresAt(now.plus(accessTokenExpiryMinutes, ChronoUnit.MINUTES))
            .subject(userId.toString())
            .claim("type", "access")
            .build();
        return jwtEncoder.encode(JwtEncoderParameters.from(claims)).getTokenValue();
    }

    private String hashToken(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashed = digest.digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hashed);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable", exception);
        }
    }
}
