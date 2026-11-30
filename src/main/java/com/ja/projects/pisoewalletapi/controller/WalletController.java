package com.ja.projects.pisoewalletapi.controller;

import com.ja.projects.pisoewalletapi.dto.GenericDto;
import com.ja.projects.pisoewalletapi.dto.wallet.BalanceResponse;
import com.ja.projects.pisoewalletapi.dto.wallet.TopupRequest;
import com.ja.projects.pisoewalletapi.dto.wallet.TopupResponse;
import com.ja.projects.pisoewalletapi.dto.wallet.TransferRequest;
import com.ja.projects.pisoewalletapi.dto.wallet.TransferResponse;
import com.ja.projects.pisoewalletapi.dto.wallet.WalletResponse;
import com.ja.projects.pisoewalletapi.service.wallet.WalletService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.Authentication;

import java.util.UUID;

@RestController
@RequestMapping("/v1/wallet")
public class WalletController {

    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    @GetMapping
    public WalletResponse getWallet(Authentication authentication) {
        UUID userId = UUID.fromString(authentication.getName());
        return walletService.getWallet(userId);
    }

    @GetMapping("/balance")
    public BalanceResponse getBalance(Authentication authentication) {
        UUID userId = UUID.fromString(authentication.getName());
        return walletService.getBalance(userId);
    }

    @GetMapping("/transactions")
    public GenericDto getTransactions() {
        return new GenericDto();
    }

    @GetMapping("/transactions/{transactionId}")
    public GenericDto getTransaction(@PathVariable String transactionId) {
        return new GenericDto();
    }

    @PostMapping("/topups")
    public TopupResponse createTopup(Authentication authentication,
                                     @RequestBody TopupRequest request) {
        UUID userId = UUID.fromString(authentication.getName());
        return walletService.topup(userId, request);
    }

    @GetMapping("/topups/{topupId}")
    public TopupResponse getTopup(Authentication authentication,
                                  @PathVariable Long topupId) {
        UUID userId = UUID.fromString(authentication.getName());
        return walletService.getTopup(userId, topupId);
    }

    @GetMapping("/topups")
    public GenericDto getTopups() {
        return new GenericDto();
    }

    @PostMapping("/transfers")
    public TransferResponse createTransfer(Authentication authentication,
                                           @RequestBody TransferRequest request) {
        UUID userId = UUID.fromString(authentication.getName());
        return walletService.transfer(userId, request);
    }

    @GetMapping("/transfers/{transferId}")
    public TransferResponse getTransfer(Authentication authentication,
                                        @PathVariable Long transferId) {
        UUID userId = UUID.fromString(authentication.getName());
        return walletService.getTransfer(userId, transferId);
    }

    @GetMapping("/transfers")
    public GenericDto getTransfers() {
        return new GenericDto();
    }

    @PostMapping("/transfers/{transferId}/cancel")
    public GenericDto cancelTransfer(@PathVariable String transferId, @RequestBody GenericDto request) {
        return new GenericDto();
    }
}
