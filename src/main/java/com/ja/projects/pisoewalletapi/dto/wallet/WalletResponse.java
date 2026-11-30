package com.ja.projects.pisoewalletapi.dto.wallet;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WalletResponse {
    private String accountNum;
    private BigDecimal balance;
    private String currency;
    private Instant dtimeCreated;
    private Instant dtimeUpdated;
}
