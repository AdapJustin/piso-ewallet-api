package com.ja.projects.pisoewalletapi.repository.wallets;

import com.ja.projects.pisoewalletapi.entity.wallets.Transfer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface TransferRepository extends JpaRepository<Transfer, Long> {
    Optional<Transfer> findByIdAndUserId(Long id, UUID userId);
}
