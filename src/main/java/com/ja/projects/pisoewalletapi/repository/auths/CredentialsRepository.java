package com.ja.projects.pisoewalletapi.repository.auths;

import com.ja.projects.pisoewalletapi.entity.auths.Credentials;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface CredentialsRepository extends JpaRepository<Credentials, Long> {
    Optional<Credentials> findByPhoneNumber(String phoneNumber);
}
