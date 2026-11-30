package com.ja.projects.pisoewalletapi.service.wallet;

import com.ja.projects.pisoewalletapi.dto.wallet.BalanceResponse;
import com.ja.projects.pisoewalletapi.dto.wallet.TopupRequest;
import com.ja.projects.pisoewalletapi.dto.wallet.TopupResponse;
import com.ja.projects.pisoewalletapi.dto.wallet.TransferRequest;
import com.ja.projects.pisoewalletapi.dto.wallet.TransferResponse;
import com.ja.projects.pisoewalletapi.dto.wallet.WalletResponse;
import com.ja.projects.pisoewalletapi.entity.wallets.Account;
import com.ja.projects.pisoewalletapi.entity.wallets.Topup;
import com.ja.projects.pisoewalletapi.entity.wallets.Transfer;
import com.ja.projects.pisoewalletapi.entity.wallets.WalletTransaction;
import com.ja.projects.pisoewalletapi.exception.ApiException;
import com.ja.projects.pisoewalletapi.repository.wallets.AccountRepository;
import com.ja.projects.pisoewalletapi.repository.wallets.TopupRepository;
import com.ja.projects.pisoewalletapi.repository.wallets.TransferRepository;
import com.ja.projects.pisoewalletapi.repository.wallets.WalletTransactionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class WalletServiceImpl implements WalletService {

    private final AccountRepository accountRepository;
    private final WalletTransactionRepository transactionRepository;
    private final TopupRepository topupRepository;
    private final TransferRepository transferRepository;

    public WalletServiceImpl(AccountRepository accountRepository,
                             WalletTransactionRepository transactionRepository,
                             TopupRepository topupRepository,
                             TransferRepository transferRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.topupRepository = topupRepository;
        this.transferRepository = transferRepository;
    }

    @Override
    public WalletResponse getWallet(UUID userId) {
        Account account = accountRepository.findByUserId(userId)
            .orElseThrow(() -> new ApiException(
                HttpStatus.NOT_FOUND, "Wallet account not found"));

        return WalletResponse.builder()
            .accountNum(account.getAccountNum())
            .balance(account.getBalance())
            .currency(account.getCurrency())
            .dtimeCreated(account.getDtimeCreated())
            .dtimeUpdated(account.getDtimeUpdated())
            .build();
    }

    @Override
    public BalanceResponse getBalance(UUID userId) {
        Account account = accountRepository.findByUserId(userId)
            .orElseThrow(() -> new ApiException(
                HttpStatus.NOT_FOUND, "Wallet account not found"));

        return BalanceResponse.builder()
            .accountNum(account.getAccountNum())
            .balance(account.getBalance())
            .currency(account.getCurrency())
            .build();
    }

    @Override
    @Transactional
    public TopupResponse topup(UUID userId, TopupRequest request) {
        if (request == null || request.getAmount() == null
            || request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ApiException(
                HttpStatus.BAD_REQUEST, "Topup amount must be greater than zero");
        }

        Account account = accountRepository.findByUserIdForUpdate(userId)
            .orElseThrow(() -> new ApiException(
                HttpStatus.NOT_FOUND, "Wallet account not found"));

        account.setBalance(account.getBalance().add(request.getAmount()));

        String referenceNum = generateReference("TOP");
        WalletTransaction transaction = new WalletTransaction();
        transaction.setUserId(userId);
        transaction.setAccountId(account.getId());
        transaction.setReferenceNum(referenceNum);
        transaction.setType("TOPUP");
        transaction.setAmount(request.getAmount());
        transaction.setStatus("COMPLETED");
        transactionRepository.save(transaction);

        Topup topup = new Topup();
        topup.setUserId(userId);
        topup.setAccountId(account.getId());
        topup.setTransactionId(transaction.getId());
        topup.setAmount(request.getAmount());
        topup.setPaymentMethod(request.getPaymentMethod());
        topup.setStatus("COMPLETED");
        topupRepository.save(topup);

        return TopupResponse.builder()
            .id(topup.getId())
            .accountNum(account.getAccountNum())
            .amount(topup.getAmount())
            .paymentMethod(topup.getPaymentMethod())
            .status(topup.getStatus())
            .referenceNum(referenceNum)
            .dtimeCreated(topup.getDtimeCreated())
            .build();
    }

    @Override
    public TopupResponse getTopup(UUID userId, Long topupId) {
        Topup topup = topupRepository.findByIdAndUserId(topupId, userId)
            .orElseThrow(() -> new ApiException(
                HttpStatus.NOT_FOUND, "Topup not found"));

        Account account = accountRepository.findById(topup.getAccountId())
            .orElseThrow(() -> new ApiException(
                HttpStatus.NOT_FOUND, "Wallet account not found"));
        WalletTransaction transaction = transactionRepository
            .findById(topup.getTransactionId())
            .orElseThrow(() -> new ApiException(
                HttpStatus.NOT_FOUND, "Transaction not found"));

        return TopupResponse.builder()
            .id(topup.getId())
            .accountNum(account.getAccountNum())
            .amount(topup.getAmount())
            .paymentMethod(topup.getPaymentMethod())
            .status(topup.getStatus())
            .referenceNum(transaction.getReferenceNum())
            .dtimeCreated(topup.getDtimeCreated())
            .build();
    }

    @Override
    @Transactional
    public TransferResponse transfer(UUID userId, TransferRequest request) {
        if (request == null || request.getAmount() == null
            || request.getAmount().compareTo(BigDecimal.ZERO) <= 0
            || request.getDestinationAccountNum() == null
            || request.getDestinationAccountNum().isBlank()) {
            throw new ApiException(
                HttpStatus.BAD_REQUEST,
                "Destination account number and transfer amount are required");
        }

        Account source = accountRepository.findByUserIdForUpdate(userId)
            .orElseThrow(() -> new ApiException(
                HttpStatus.NOT_FOUND, "Source wallet account not found"));
        Account destination = accountRepository
            .findByAccountNumForUpdate(request.getDestinationAccountNum())
            .orElseThrow(() -> new ApiException(
                HttpStatus.NOT_FOUND, "Destination wallet account not found"));

        if (source.getId().equals(destination.getId())) {
            throw new ApiException(
                HttpStatus.BAD_REQUEST, "Cannot transfer to the same wallet");
        }
        if (source.getBalance().compareTo(request.getAmount()) < 0) {
            throw new ApiException(
                HttpStatus.UNPROCESSABLE_ENTITY, "Insufficient wallet balance");
        }

        source.setBalance(source.getBalance().subtract(request.getAmount()));
        destination.setBalance(destination.getBalance().add(request.getAmount()));

        String referenceNum = generateReference("TRF");
        WalletTransaction transaction = new WalletTransaction();
        transaction.setUserId(userId);
        transaction.setAccountId(source.getId());
        transaction.setReferenceNum(referenceNum);
        transaction.setType("TRANSFER");
        transaction.setAmount(request.getAmount());
        transaction.setStatus("COMPLETED");
        transactionRepository.save(transaction);

        Transfer transfer = new Transfer();
        transfer.setUserId(userId);
        transfer.setSourceAccountId(source.getId());
        transfer.setDestinationAccountNum(destination.getAccountNum());
        transfer.setTransactionId(transaction.getId());
        transfer.setAmount(request.getAmount());
        transfer.setStatus("COMPLETED");
        transferRepository.save(transfer);

        return TransferResponse.builder()
            .id(transfer.getId())
            .sourceAccountNum(source.getAccountNum())
            .destinationAccountNum(destination.getAccountNum())
            .amount(transfer.getAmount())
            .status(transfer.getStatus())
            .referenceNum(referenceNum)
            .dtimeCreated(transfer.getDtimeCreated())
            .build();
    }

    @Override
    public TransferResponse getTransfer(UUID userId, Long transferId) {
        Transfer transfer = transferRepository.findByIdAndUserId(transferId, userId)
            .orElseThrow(() -> new ApiException(
                HttpStatus.NOT_FOUND, "Transfer not found"));

        Account source = accountRepository.findById(transfer.getSourceAccountId())
            .orElseThrow(() -> new ApiException(
                HttpStatus.NOT_FOUND, "Source wallet account not found"));
        WalletTransaction transaction = transactionRepository
            .findById(transfer.getTransactionId())
            .orElseThrow(() -> new ApiException(
                HttpStatus.NOT_FOUND, "Transaction not found"));

        return TransferResponse.builder()
            .id(transfer.getId())
            .sourceAccountNum(source.getAccountNum())
            .destinationAccountNum(transfer.getDestinationAccountNum())
            .amount(transfer.getAmount())
            .status(transfer.getStatus())
            .referenceNum(transaction.getReferenceNum())
            .dtimeCreated(transfer.getDtimeCreated())
            .build();
    }

    private String generateReference(String prefix) {
        return prefix + "-"
            + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase();
    }
}
