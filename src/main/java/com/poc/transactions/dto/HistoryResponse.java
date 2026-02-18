package com.poc.transactions.dto;

import java.math.BigDecimal;
import java.util.List;

public record HistoryResponse(
    BigDecimal totalWithdrawn,
    BigDecimal todaysDifference,
    List<CategoryStat> categories
) {
    public record CategoryStat(
        String name,
        BigDecimal amount,
        Long count
    ) {}
}
