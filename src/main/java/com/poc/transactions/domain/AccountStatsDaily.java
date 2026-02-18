package com.poc.transactions.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "account_stats_daily")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@IdClass(AccountStatsDaily.AccountStatsDailyId.class)
public class AccountStatsDaily {

    @Id
    @Column(name = "account_id", nullable = false)
    private String accountId;

    @Id
    @Column(nullable = false)
    private LocalDate date;

    @Column(name = "total_income", nullable = false)
    private BigDecimal totalIncome;

    @Column(name = "total_outcome", nullable = false)
    private BigDecimal totalOutcome;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AccountStatsDailyId implements Serializable {
        private String accountId;
        private LocalDate date;
    }
}
