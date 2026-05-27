package com.tmdt.orderservice.kafka;

import com.tmdt.orderservice.event.CheckInventoryEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderKafkaProducer {
    
    private final KafkaTemplate<String, CheckInventoryEvent> kafkaTemplate;
    
    public void sendCheckInventoryEvent(CheckInventoryEvent event) {
        log.info("📤 Sending CheckInventoryEvent: requestId={}, productId={}, quantity={}", 
                event.getRequestId(), event.getProductId(), event.getQuantity());
        kafkaTemplate.send("check-inventory", event.getRequestId(), event);
    }
}
