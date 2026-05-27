package com.tmdt.orderservice.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InventoryResponseEvent {
    private String requestId; // Unique ID để track request
    private Long productId;
    private String productName;
    private Integer availableQuantity;
    private BigDecimal price;
    private Boolean isAvailable; // true nếu đủ hàng, false nếu không đủ
    private String message; // Thông báo lỗi nếu có
}
