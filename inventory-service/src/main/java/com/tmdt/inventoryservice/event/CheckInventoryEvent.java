package com.tmdt.inventoryservice.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CheckInventoryEvent {
    private String requestId;
    private Long productId;
    private Integer quantity;
}
