package com.poc.transactions.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

@Entity
@Table(name = "account_stats_total")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@IdClass(AccountStatsTotal.AccountStatsTotalId.class)
public class AccountStatsTotal {

    @Id
    @Column(name = "account_id", nullable = false)
    private String accountId;

    @Id
    @Column(name = "operation", nullable = false)
    private String operation;

    @Column(name = "total_amount", nullable = false)
    private BigDecimal totalAmount;

    @Column(nullable = false)
    private Long count;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AccountStatsTotalId implements Serializable {
        private String accountId;
        private String operation;
    }
}
