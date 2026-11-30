package com.ja.projects.pisoewalletapi.service.wallet;

import com.ja.projects.pisoewalletapi.dto.wallet.BalanceResponse;
import com.ja.projects.pisoewalletapi.dto.wallet.TopupRequest;
import com.ja.projects.pisoewalletapi.dto.wallet.TopupResponse;
import com.ja.projects.pisoewalletapi.dto.wallet.TransferRequest;
import com.ja.projects.pisoewalletapi.dto.wallet.TransferResponse;
import com.ja.projects.pisoewalletapi.dto.wallet.WalletResponse;

import java.util.UUID;

public interface WalletService {
    WalletResponse getWallet(UUID userId);
    BalanceResponse getBalance(UUID userId);
    TopupResponse topup(UUID userId, TopupRequest request);
    TopupResponse getTopup(UUID userId, Long topupId);
    TransferResponse transfer(UUID userId, TransferRequest request);
    TransferResponse getTransfer(UUID userId, Long transferId);
}
