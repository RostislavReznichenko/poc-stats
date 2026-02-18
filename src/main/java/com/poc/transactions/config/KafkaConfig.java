package com.poc.transactions.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.config.TopicConfig;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.support.converter.StringJsonMessageConverter;

@EnableKafka
@Configuration
public class KafkaConfig {

   public static final String TOPIC = "payments";

    @Bean
    public StringJsonMessageConverter messageConverter() {
        return new StringJsonMessageConverter();
    }

    @Bean
    public NewTopic chatTopic() {
        return TopicBuilder.name(TOPIC)
                .partitions(12)
                .replicas(1)
                .config(TopicConfig.RETENTION_MS_CONFIG, "43400000")
                .build();
    }

}
