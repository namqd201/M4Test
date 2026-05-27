package com.tmdt.inventoryservice.service;

import com.tmdt.inventoryservice.dto.ProductResponse;
import com.tmdt.inventoryservice.entity.Product;
import com.tmdt.inventoryservice.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProductService {
    
    private final ProductRepository productRepository;
    
    public ProductResponse getProductById(Long productId) {
        Product product = productRepository.findById(productId)
            .orElseThrow(() -> new RuntimeException("Product not found with id: " + productId));
        
        return new ProductResponse(
            product.getId(),
            product.getProductName(),
            product.getQuantity(),
            product.getPrice()
        );
    }
}
