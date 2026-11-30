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
public class TransferResponse {
    private Long id;
    private String sourceAccountNum;
    private String destinationAccountNum;
    private BigDecimal amount;
    private String status;
    private String referenceNum;
    private Instant dtimeCreated;
}
