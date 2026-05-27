package com.tmdt.inventoryservice.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InventoryResponseEvent {
    private String requestId;
    private Long productId;
    private String productName;
    private Integer availableQuantity;
    private BigDecimal price;
    private Boolean isAvailable;
    private String message;
}
