package com.tmdt.orderservice.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CheckInventoryEvent {
    private String requestId; // Unique ID để track request
    private Long productId;
    private Integer quantity;
}
