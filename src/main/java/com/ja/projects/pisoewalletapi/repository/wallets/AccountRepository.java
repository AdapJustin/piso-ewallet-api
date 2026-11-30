package com.ja.projects.pisoewalletapi.repository.wallets;

import com.ja.projects.pisoewalletapi.entity.wallets.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import java.util.UUID;

public interface AccountRepository extends JpaRepository<Account, Long> {
    Optional<Account> findByUserId(UUID userId);
    Optional<Account> findByAccountNum(String accountNum);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Account a where a.userId = :userId")
    Optional<Account> findByUserIdForUpdate(UUID userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Account a where a.accountNum = :accountNum")
    Optional<Account> findByAccountNumForUpdate(String accountNum);
}
