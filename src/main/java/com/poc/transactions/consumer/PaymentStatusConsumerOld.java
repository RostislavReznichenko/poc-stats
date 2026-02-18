package com.poc.transactions.consumer;

import com.poc.transactions.config.KafkaConfig;
import com.poc.transactions.domain.Payment;
import com.poc.transactions.dto.PaymentEvent;
import com.poc.transactions.repository.AccountStatsDailyRepository;
import com.poc.transactions.repository.AccountStatsRepository;
import com.poc.transactions.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
//@Component
@RequiredArgsConstructor
public class PaymentStatusConsumerOld {

    private final PaymentRepository paymentRepository;
    private final AccountStatsRepository accountStatsRepository;
    private final AccountStatsDailyRepository accountStatsDailyRepository;

    @KafkaListener(topics = KafkaConfig.TOPIC)
    @Transactional
    public void listen(@Payload List<PaymentEvent> events) {
        log.info("Processing [{}] batch", events.size());
        var totalAggregated = events.stream()
                .filter(e -> "PAID".equals(e.status()))
                .collect(Collectors.groupingBy(
                        e -> new StatsKey(e.creditAccount(), e.operation()), // Спрощено для прикладу
                        Collectors.reducing(BigDecimal.ZERO, PaymentEvent::amount, BigDecimal::add)
                ));

        var sortedKeys = totalAggregated.keySet().stream()
                .sorted(Comparator.comparing(StatsKey::accountId).thenComparing(StatsKey::operation))
                .toList();

        for (var key : sortedKeys) {
            var amount = totalAggregated.get(key);
            accountStatsRepository.upsertTotalStats(key.accountId(), key.operation(), amount);
            accountStatsDailyRepository.upsertDailyStats(key.accountId(), LocalDate.now(), amount, true);
        }

        savePayments(events);
    }

    private void savePayments(List<PaymentEvent> events) {
        var payments = events.stream()
                .map(event -> Payment.builder()
                        .operation(event.operation())
                        .amount(event.amount())
                        .creditAccount(event.creditAccount())
                        .debitAccount(event.debitAccount())
                        .status(event.status())
                        .build())
                .toList();
        paymentRepository.saveAll(payments);
    }

    record StatsKey(String accountId, String operation) {}
}
