package com.ja.projects.pisoewalletapi.repository.users;

import com.ja.projects.pisoewalletapi.entity.users.Profile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ProfileRepository extends JpaRepository<Profile, Long> {
    Optional<Profile> findByUserId(UUID userId);
}
