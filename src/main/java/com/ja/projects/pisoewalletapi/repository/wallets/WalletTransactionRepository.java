package com.ja.projects.pisoewalletapi.repository.wallets;

import com.ja.projects.pisoewalletapi.entity.wallets.WalletTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WalletTransactionRepository
    extends JpaRepository<WalletTransaction, Long> {
}
