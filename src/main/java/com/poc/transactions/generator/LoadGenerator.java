package com.poc.transactions.generator;

import com.poc.transactions.config.KafkaConfig;
import com.poc.transactions.dto.Operations;
import com.poc.transactions.dto.PaymentEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

@Service
@Slf4j
@RequiredArgsConstructor
public class LoadGenerator {

    private static final List<Operations> CATEGORIES = Arrays.asList(Operations.values());

    private final KafkaTemplate<String, PaymentEvent> kafkaTemplate;
    private final AtomicBoolean isRunning = new AtomicBoolean(false);
    private final ExecutorService executorService = Executors.newFixedThreadPool(16); // High concurrency
    private final Random random = new Random();

    public void startLoad(int limit) {
        if (isRunning.getAndSet(true)) {
            log.warn("Load generator is already running");
            return;
        }

        log.info("Starting load generator...");
        
        CompletableFuture.runAsync(() -> {
            int count = 0;
            while (isRunning.get() && (limit <= 0 || count < limit)) {
                for (int i = 0; i < 1000; i++) {
                    CompletableFuture.runAsync(this::sendRandomEvent, executorService);
                }
                count += 1000;
                
                if (count % 10000 == 0) {
                    log.info("Generated {} events", count);
                    try {
                        Thread.sleep(10);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }
            }
            isRunning.set(false);
            log.info("Load generation finished.");
        }, executorService);
    }

    public void stopLoad() {
        isRunning.set(false);
    }

    private void sendRandomEvent() {
        var accountId = "account_" + random.nextInt(9_000_000);
        var operation = CATEGORIES.get(random.nextInt(CATEGORIES.size())).name();
        var amount = BigDecimal.valueOf(random.nextDouble() * 1000).setScale(2, RoundingMode.HALF_UP);

        String credit;
        String debit;

        // Or to simulate real transactions between pool accounts:
        var otherAccount = "account_" + random.nextInt(9_000_000);
        if (random.nextBoolean()) {
            credit = accountId;
            debit = otherAccount;
        } else {
            credit = otherAccount;
            debit = accountId;
        }

        var event = new PaymentEvent(
                operation,
                amount,
                credit,
                debit,
                "PAID",
                LocalDateTime.now()
        );

        kafkaTemplate.send(KafkaConfig.TOPIC, accountId, event);
    }
}
