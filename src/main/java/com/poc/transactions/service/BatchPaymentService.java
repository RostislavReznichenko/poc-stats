package com.poc.transactions.service;

import com.poc.transactions.dto.PaymentEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class BatchPaymentService {

    private final JdbcTemplate jdbcTemplate;

    @Transactional
    public void processBatch(List<PaymentEvent> events) {
        //Агрегація статистики в пам'яті (щоб не бити по базі на кожен івент)
        var totalStatsMap = new HashMap<StatsKey, BigDecimal>();
        var dailyStatsMap = new HashMap<DailyKey, DailyAmount>();
        var paymentsToInsert = events.stream()
                .filter(e -> "PAID".equals(e.status()))
                .toList();

        for (var event : paymentsToInsert) {
            // Агрегація для Total
            var totalKey = new StatsKey(event.creditAccount(), event.operation());
            totalStatsMap.merge(totalKey, event.amount(), BigDecimal::add);

            // Агрегація для Daily (income/outcome)
            var dailyKey = new DailyKey(event.creditAccount(), LocalDate.now());
            dailyStatsMap.merge(dailyKey, new DailyAmount(event.amount(), BigDecimal.ZERO),
                    (old, val) -> new DailyAmount(old.income().add(val.income()), old.outcome()));
        }

        //СОРТУВАННЯ для запобігання дедлоків
        var sortedTotalKeys = totalStatsMap.keySet().stream()
                .sorted(Comparator.comparing(StatsKey::accountId).thenComparing(StatsKey::operation))
                .toList();

        var sortedDailyKeys = dailyStatsMap.keySet().stream()
                .sorted(Comparator.comparing(DailyKey::accountId))
                .toList();

        insertPaymentsBatch(paymentsToInsert);
        upsertTotalStatsBatch(sortedTotalKeys, totalStatsMap);
        upsertDailyStatsBatch(sortedDailyKeys, dailyStatsMap);
    }

    private void insertPaymentsBatch(List<PaymentEvent> payments) {
        String sql = "INSERT INTO payments (operation, amount, credit_account, debit_account, status, created_at) VALUES (?, ?, ?, ?, ?, NOW())";
        jdbcTemplate.batchUpdate(sql, new BatchPreparedStatementSetter() {
            @Override
            public void setValues(PreparedStatement ps, int i) throws SQLException {
                var p = payments.get(i);
                ps.setString(1, p.operation());
                ps.setBigDecimal(2, p.amount());
                ps.setString(3, p.creditAccount());
                ps.setString(4, p.debitAccount());
                ps.setString(5, p.status());
            }
            @Override
            public int getBatchSize() { return payments.size(); }
        });
    }

    private void upsertTotalStatsBatch(List<StatsKey> keys, Map<StatsKey, BigDecimal> data) {
        var sql = """
            INSERT INTO account_stats_total (account_id, operation, total_amount, count)
            VALUES (?, ?, ?, 1)
            ON CONFLICT (account_id, operation)
            DO UPDATE SET 
                total_amount = account_stats_total.total_amount + EXCLUDED.total_amount,
                count = account_stats_total.count + 1
            """;
        jdbcTemplate.batchUpdate(sql, new BatchPreparedStatementSetter() {
            @Override
            public void setValues(PreparedStatement ps, int i) throws SQLException {
                var key = keys.get(i);
                ps.setString(1, key.accountId());
                ps.setString(2, key.operation());
                ps.setBigDecimal(3, data.get(key));
            }
            @Override
            public int getBatchSize() { return keys.size(); }
        });
    }

    private void upsertDailyStatsBatch(List<DailyKey> keys, Map<DailyKey, DailyAmount> data) {
        var sql = """
            INSERT INTO account_stats_daily (account_id, date, total_income, total_outcome)
            VALUES (?, ?, ?, ?)
            ON CONFLICT (account_id, date)
            DO UPDATE SET 
                total_income = account_stats_daily.total_income + EXCLUDED.total_income,
                total_outcome = account_stats_daily.total_outcome + EXCLUDED.total_outcome
            """;
        jdbcTemplate.batchUpdate(sql, new BatchPreparedStatementSetter() {
            @Override
            public void setValues(PreparedStatement ps, int i) throws SQLException {
                var key = keys.get(i);
                var amount = data.get(key);
                ps.setString(1, key.accountId());
                ps.setObject(2, key.date());
                ps.setBigDecimal(3, amount.income());
                ps.setBigDecimal(4, amount.outcome());
            }
            @Override
            public int getBatchSize() { return keys.size(); }
        });
    }

    record StatsKey(String accountId, String operation) {}
    record DailyKey(String accountId, LocalDate date) {}
    record DailyAmount(BigDecimal income, BigDecimal outcome) {}

}