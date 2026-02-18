package com.poc.transactions.consumer;

import com.poc.transactions.config.KafkaConfig;
import com.poc.transactions.dto.PaymentEvent;
import com.poc.transactions.service.BatchPaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentStatusConsumer {

    private final BatchPaymentService batchPaymentService;

    @KafkaListener(topics = KafkaConfig.TOPIC)
    @Transactional
    public void listen(@Payload List<PaymentEvent> events) {
        log.info("Processing [{}] batch", events.size());
        batchPaymentService.processBatch(events);
    }

}
