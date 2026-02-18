package com.poc.transactions.repository;

import com.poc.transactions.domain.AccountStatsDaily;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface AccountStatsDailyRepository extends JpaRepository<AccountStatsDaily, AccountStatsDaily.AccountStatsDailyId> {

    @Modifying
    @Transactional
    @Query(value = """
        INSERT INTO account_stats_daily (account_id, date, total_income, total_outcome)
        VALUES (:accountId, :date,
                CASE WHEN :isIncome = true THEN :amount ELSE 0 END,
                CASE WHEN :isIncome = false THEN :amount ELSE 0 END)
        ON CONFLICT (account_id, date)
        DO UPDATE SET
            total_income = account_stats_daily.total_income + CASE WHEN :isIncome = true THEN :amount ELSE 0 END,
            total_outcome = account_stats_daily.total_outcome + CASE WHEN :isIncome = false THEN :amount ELSE 0 END
        """, nativeQuery = true)
    void upsertDailyStats(@Param("accountId") String accountId,
                          @Param("date") LocalDate date,
                          @Param("amount") BigDecimal amount,
                          @Param("isIncome") boolean isIncome);

    Optional<AccountStatsDaily> findByAccountIdAndDate(String accountId, LocalDate date);
}
