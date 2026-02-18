package com.poc.transactions.repository;

import com.poc.transactions.domain.AccountStatsTotal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface AccountStatsRepository extends JpaRepository<AccountStatsTotal, AccountStatsTotal.AccountStatsTotalId> {
    
    @Modifying
    @Transactional
    @Query(value = """
        INSERT INTO account_stats_total (account_id, operation, total_amount, count)
        VALUES (:accountId, :operation, :amount, 1)
        ON CONFLICT (account_id, operation)
        DO UPDATE SET
            total_amount = account_stats_total.total_amount + :amount,
            count = account_stats_total.count + 1
        """, nativeQuery = true)
    void upsertTotalStats(@Param("accountId") String accountId,
                          @Param("operation") String operation,
                          @Param("amount") BigDecimal amount);

    List<AccountStatsTotal> findByAccountId(String accountId);

}
