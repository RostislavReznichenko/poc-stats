package com.poc.transactions.service;

import com.poc.transactions.domain.AccountStatsTotal;
import com.poc.transactions.dto.HistoryResponse;
import com.poc.transactions.dto.Operations;
import com.poc.transactions.repository.AccountStatsDailyRepository;
import com.poc.transactions.repository.AccountStatsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HistoryService {

    private final AccountStatsRepository accountStatsRepository;
    private final AccountStatsDailyRepository accountStatsDailyRepository;

    @Transactional(readOnly = true)
    public HistoryResponse getAccountHistory(String accountId) {
        var totalStats = accountStatsRepository.findByAccountId(accountId);

        var totalWithdrawn = totalStats.stream()
                .filter(stats -> stats.getOperation().equals(Operations.WIT.name()))
                .map(AccountStatsTotal::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        var categories = totalStats.stream()
                .map(stat -> new HistoryResponse.CategoryStat(
                        stat.getOperation(),
                        stat.getTotalAmount(),
                        stat.getCount()))
                .collect(Collectors.toList());

        var dailyStatsOpt = accountStatsDailyRepository
                .findByAccountIdAndDate(accountId, LocalDate.now());

        var todaysDifference = dailyStatsOpt
                .map(stats -> stats.getTotalIncome().subtract(stats.getTotalOutcome()))
                .orElse(BigDecimal.ZERO);

        return new HistoryResponse(totalWithdrawn, todaysDifference, categories);
    }
}
