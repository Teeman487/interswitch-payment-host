package com.interswitch.capstone.infrastructure.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.support.serializer.JsonSerializer;

import java.util.HashMap;
import java.util.Map;

/**
 * Kafka configuration for publishing events.
 */
@Configuration
public class KafkaConfig {

    @Bean
    public ProducerFactory<String, Map<String, Object>> producerFactory() {
        Map<String, Object> config = new HashMap<>();
        config.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, "${KAFKA_BOOTSTRAP_SERVERS:localhost:9092}");
        config.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        config.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);
        config.put(ProducerConfig.ACKS_CONFIG, "all");
        config.put(ProducerConfig.RETRIES_CONFIG, 3);
        return new DefaultKafkaProducerFactory<>(config);
    }

    @Bean
    public KafkaTemplate<String, Map<String, Object>> kafkaTemplate() {
        return new KafkaTemplate<>(producerFactory());
    }

    @Bean
    public NewTopic authorizationApprovedTopic() {
        return TopicBuilder.name("authorization.approved")
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic authorizationDeclinedTopic() {
        return TopicBuilder.name("authorization.declined")
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic authorizationVoidedTopic() {
        return TopicBuilder.name("authorization.voided")
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic settlementCompletedTopic() {
        return TopicBuilder.name("settlement.completed")
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic settlementFailedTopic() {
        return TopicBuilder.name("settlement.failed")
                .partitions(3)
                .replicas(1)
                .build();
    }
}
