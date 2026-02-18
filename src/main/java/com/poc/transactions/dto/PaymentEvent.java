package com.poc.transactions.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentEvent(
    String operation,
    BigDecimal amount,
    String creditAccount,
    String debitAccount,
    String status,
    LocalDateTime createdAt
) {}
