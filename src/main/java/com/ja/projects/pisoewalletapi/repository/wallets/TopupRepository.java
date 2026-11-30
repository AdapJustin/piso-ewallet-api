package com.ja.projects.pisoewalletapi.repository.wallets;

import com.ja.projects.pisoewalletapi.entity.wallets.Topup;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface TopupRepository extends JpaRepository<Topup, Long> {
    Optional<Topup> findByIdAndUserId(Long id, UUID userId);
}
