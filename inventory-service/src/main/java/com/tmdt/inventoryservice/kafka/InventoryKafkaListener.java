package com.tmdt.inventoryservice.kafka;

import com.tmdt.inventoryservice.entity.Product;
import com.tmdt.inventoryservice.event.CheckInventoryEvent;
import com.tmdt.inventoryservice.event.InventoryResponseEvent;
import com.tmdt.inventoryservice.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Slf4j
public class InventoryKafkaListener {
    
    private final ProductRepository productRepository;
    private final KafkaTemplate<String, InventoryResponseEvent> kafkaTemplate;
    
    @KafkaListener(topics = "check-inventory", groupId = "inventory-service-group")
    public void handleCheckInventory(CheckInventoryEvent event) {
        log.info("Received CheckInventoryEvent: requestId={}, productId={}, quantity={}", 
                event.getRequestId(), event.getProductId(), event.getQuantity());
        
        InventoryResponseEvent response = new InventoryResponseEvent();
        response.setRequestId(event.getRequestId());
        response.setProductId(event.getProductId());
        
        try {
            Optional<Product> productOpt = productRepository.findById(event.getProductId());
            
            if (productOpt.isEmpty()) {
                response.setIsAvailable(false);
                response.setMessage("Product not found with id: " + event.getProductId());
                log.warn("Product not found: {}", event.getProductId());
            } else {
                Product product = productOpt.get();
                response.setProductName(product.getProductName());
                response.setAvailableQuantity(product.getQuantity());
                response.setPrice(product.getPrice());
                
                if (product.getQuantity() >= event.getQuantity()) {
                    response.setIsAvailable(true);
                    response.setMessage("Stock available");
                    log.info("Stock available: {} units of {}", product.getQuantity(), product.getProductName());
                } else {
                    response.setIsAvailable(false);
                    response.setMessage("Insufficient stock. Available: " + product.getQuantity() + ", Requested: " + event.getQuantity());
                    log.warn("Insufficient stock: available={}, requested={}", product.getQuantity(), event.getQuantity());
                }
            }
        } catch (Exception e) {
            response.setIsAvailable(false);
            response.setMessage("Error checking inventory: " + e.getMessage());
            log.error("Error checking inventory", e);
        }
        
        kafkaTemplate.send("inventory-response", response.getRequestId(), response);
        log.info("Sent InventoryResponseEvent: requestId={}, isAvailable={}", 
                response.getRequestId(), response.getIsAvailable());
    }
}
