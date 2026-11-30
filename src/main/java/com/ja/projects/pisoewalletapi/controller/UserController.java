package com.ja.projects.pisoewalletapi.controller;

import com.ja.projects.pisoewalletapi.dto.GenericDto;
import com.ja.projects.pisoewalletapi.dto.user.UserResponse;
import com.ja.projects.pisoewalletapi.exception.ApiException;
import com.ja.projects.pisoewalletapi.service.user.UserService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;

import java.util.UUID;

@RestController
@RequestMapping("/v1/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/{userId}")
    public UserResponse getUser(@PathVariable String userId,
                                Authentication authentication) {
        UUID principalUserId = UUID.fromString(authentication.getName());
        UUID requestedUserId;
        try {
            requestedUserId = UUID.fromString(userId);
        } catch (IllegalArgumentException exception) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid user ID");
        }
        if (!principalUserId.equals(requestedUserId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Cannot access another user");
        }
        return userService.getUser(principalUserId);
    }

    @PatchMapping("/{userId}/settings")
    public GenericDto updateSettings(@PathVariable String userId, @RequestBody GenericDto request) {
        return new GenericDto();
    }

    @PostMapping("/{userId}/verify")
    public GenericDto verifyUser(@PathVariable String userId, @RequestBody GenericDto request) {
        return new GenericDto();
    }

    @PostMapping("/{userId}/change-pin")
    public GenericDto changePin(@PathVariable String userId, @RequestBody GenericDto request) {
        return new GenericDto();
    }

    @GetMapping("/{userId}/settings")
    public GenericDto getSettings(@PathVariable String userId) {
        return new GenericDto();
    }
}
