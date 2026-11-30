package com.ja.projects.pisoewalletapi.service.user;

import com.ja.projects.pisoewalletapi.dto.user.UserResponse;
import com.ja.projects.pisoewalletapi.entity.users.Profile;
import com.ja.projects.pisoewalletapi.entity.users.UserSettings;
import com.ja.projects.pisoewalletapi.exception.ApiException;
import com.ja.projects.pisoewalletapi.repository.users.ProfileRepository;
import com.ja.projects.pisoewalletapi.repository.users.UserSettingsRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class UserServiceImpl implements UserService {

    private final ProfileRepository profileRepository;
    private final UserSettingsRepository userSettingsRepository;

    public UserServiceImpl(ProfileRepository profileRepository,
                           UserSettingsRepository userSettingsRepository) {
        this.profileRepository = profileRepository;
        this.userSettingsRepository = userSettingsRepository;
    }

    @Override
    public UserResponse getUser(UUID userId) {
        Profile profile = profileRepository.findByUserId(userId)
            .orElseThrow(() -> new ApiException(
                HttpStatus.NOT_FOUND, "User not found"));

        UserSettings settings = userSettingsRepository.findByUserId(userId).orElse(null);

        return UserResponse.builder()
            .userId(profile.getUserId())
            .fullName(profile.getFullName())
            .phoneNumber(profile.getPhoneNumber())
            .status(profile.getStatus())
            .notificationsEnabled(
                settings == null ? null : settings.getNotificationsEnabled())
            .language(settings == null ? null : settings.getLanguage())
            .build();
    }
}
