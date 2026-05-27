package com.tmdt.orderservice.service;

import com.tmdt.orderservice.dto.OrderRequest;
import com.tmdt.orderservice.dto.OrderResponse;
import com.tmdt.orderservice.entity.Order;
import com.tmdt.orderservice.event.CheckInventoryEvent;
import com.tmdt.orderservice.event.InventoryResponseEvent;
import com.tmdt.orderservice.kafka.OrderKafkaListener;
import com.tmdt.orderservice.kafka.OrderKafkaProducer;
import com.tmdt.orderservice.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {
    
    private final OrderRepository orderRepository;
    private final OrderKafkaProducer kafkaProducer;
    
    @Transactional
    public OrderResponse createOrder(OrderRequest request) {
        String requestId = UUID.randomUUID().toString();
        log.info("Creating order with requestId: {}", requestId);
        
        CheckInventoryEvent checkEvent = new CheckInventoryEvent(
            requestId,
            request.getProductId(),
            request.getQuantity()
        );
        
        CountDownLatch latch = new CountDownLatch(1);
        OrderKafkaListener.registerLatch(requestId, latch);
        
        try {
            kafkaProducer.sendCheckInventoryEvent(checkEvent);
            log.info("Waiting for inventory response...");
            
            boolean received = latch.await(10, TimeUnit.SECONDS);
            
            if (!received) {
                log.error("Timeout waiting for inventory response");
                throw new RuntimeException("Timeout waiting for inventory service response");
            }
            
            InventoryResponseEvent response = OrderKafkaListener.getResponse(requestId);
            
            if (response == null) {
                log.error("No response received from inventory service");
                throw new RuntimeException("No response from inventory service");
            }
            
            if (!response.getIsAvailable()) {
                log.warn("Inventory check failed: {}", response.getMessage());
                throw new RuntimeException(response.getMessage());
            }
            
            BigDecimal totalPrice = response.getPrice().multiply(BigDecimal.valueOf(request.getQuantity()));
            
            Order order = new Order();
            order.setProductId(request.getProductId());
            order.setQuantity(request.getQuantity());
            order.setStatus("PENDING");
            order.setTotalPrice(totalPrice);
            
            Order savedOrder = orderRepository.save(order);
            log.info("Order created successfully: orderId={}", savedOrder.getId());
            
            OrderKafkaListener.cleanup(requestId);
            
            return new OrderResponse(
                savedOrder.getId(),
                savedOrder.getProductId(),
                savedOrder.getQuantity(),
                savedOrder.getStatus(),
                savedOrder.getTotalPrice()
            );
            
        } catch (InterruptedException e) {
            log.error("Thread interrupted while waiting for response", e);
            Thread.currentThread().interrupt();
            throw new RuntimeException("Order creation interrupted", e);
        } catch (Exception e) {
            log.error("Error creating order", e);
            OrderKafkaListener.cleanup(requestId);
            throw e;
        }
    }
}
