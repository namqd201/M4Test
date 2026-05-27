package com.tmdt.inventoryservice.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {
    
    public static final String CHECK_INVENTORY_TOPIC = "check-inventory";
    public static final String INVENTORY_RESPONSE_TOPIC = "inventory-response";
    
    @Bean
    public NewTopic checkInventoryTopic() {
        return TopicBuilder.name(CHECK_INVENTORY_TOPIC)
                .partitions(3)
                .replicas(1)
                .build();
    }
    
    @Bean
    public NewTopic inventoryResponseTopic() {
        return TopicBuilder.name(INVENTORY_RESPONSE_TOPIC)
                .partitions(3)
                .replicas(1)
                .build();
    }
}
