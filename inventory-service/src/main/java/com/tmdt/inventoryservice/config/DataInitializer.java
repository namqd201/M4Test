package com.tmdt.inventoryservice.config;

import com.tmdt.inventoryservice.entity.Product;
import com.tmdt.inventoryservice.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    
    private final ProductRepository productRepository;
    
    @Override
    public void run(String... args) throws Exception {
        if (productRepository.count() == 0) {
            Product product1 = new Product();
            product1.setProductName("Laptop Dell XPS 15");
            product1.setQuantity(50);
            product1.setPrice(new BigDecimal("25000000"));
            
            Product product2 = new Product();
            product2.setProductName("iPhone 15 Pro Max");
            product2.setQuantity(100);
            product2.setPrice(new BigDecimal("35000000"));
            
            Product product3 = new Product();
            product3.setProductName("Samsung Galaxy S24 Ultra");
            product3.setQuantity(75);
            product3.setPrice(new BigDecimal("30000000"));
            
            productRepository.save(product1);
            productRepository.save(product2);
            productRepository.save(product3);
            
            System.out.println("Initialized sample data for Inventory Service");
        }
    }
}
