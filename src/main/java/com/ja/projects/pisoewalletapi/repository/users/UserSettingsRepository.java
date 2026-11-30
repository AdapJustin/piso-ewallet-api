package com.ja.projects.pisoewalletapi.repository.users;

import com.ja.projects.pisoewalletapi.entity.users.UserSettings;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserSettingsRepository extends JpaRepository<UserSettings, Long> {
    Optional<UserSettings> findByUserId(UUID userId);
}
