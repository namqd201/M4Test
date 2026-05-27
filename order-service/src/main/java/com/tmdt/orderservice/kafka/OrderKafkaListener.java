package com.tmdt.orderservice.kafka;

import com.tmdt.orderservice.entity.Order;
import com.tmdt.orderservice.event.InventoryResponseEvent;
import com.tmdt.orderservice.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderKafkaListener {
    
    private final OrderRepository orderRepository;
    
    private static final Map<String, InventoryResponseEvent> responseMap = new ConcurrentHashMap<>();
    private static final Map<String, CountDownLatch> latchMap = new ConcurrentHashMap<>();
    
    @KafkaListener(topics = "inventory-response", groupId = "order-service-group")
    public void handleInventoryResponse(InventoryResponseEvent event) {
        log.info("Received InventoryResponseEvent: requestId={}, isAvailable={}", 
                event.getRequestId(), event.getIsAvailable());
        
        responseMap.put(event.getRequestId(), event);
        
        if (event.getIsAvailable()) {
            try {
                BigDecimal totalPrice = event.getPrice().multiply(BigDecimal.valueOf(
                    responseMap.get(event.getRequestId()).getAvailableQuantity()
                ));
                
                Order order = new Order();
                order.setProductId(event.getProductId());
                order.setQuantity(1);
                order.setStatus("PENDING");
                order.setTotalPrice(totalPrice);
                
                orderRepository.save(order);
                log.info("Order created successfully: orderId={}, productId={}", 
                        order.getId(), order.getProductId());
            } catch (Exception e) {
                log.error("Error creating order", e);
            }
        } else {
            log.warn("Cannot create order: {}", event.getMessage());
        }
        
        CountDownLatch latch = latchMap.get(event.getRequestId());
        if (latch != null) {
            latch.countDown();
        }
    }
    
    public static InventoryResponseEvent getResponse(String requestId) {
        return responseMap.get(requestId);
    }
    
    public static void registerLatch(String requestId, CountDownLatch latch) {
        latchMap.put(requestId, latch);
    }
    
    public static void cleanup(String requestId) {
        responseMap.remove(requestId);
        latchMap.remove(requestId);
    }
}
