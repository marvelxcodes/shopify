package com.shopify.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.shopify.dto.CreateProductRequest;
import com.shopify.model.Product;
import com.shopify.repository.ProductRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductService {
    
    private final ProductRepository productRepository;
    
    public Product createProduct(CreateProductRequest request) {
        log.info("Creating product: {}", request.getName());
        
        Product product = Product.builder()
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .stock(request.getStock())
                .build();
        
        return productRepository.save(product);
    }
    
    public List<Product> getAllProducts() {
        log.info("Fetching all products");
        return productRepository.findAll();
    }
    
    public Optional<Product> getProductById(String id) {
        log.info("Fetching product by id: {}", id);
        return productRepository.findById(id);
    }
    
    public List<Product> searchProducts(String name) {
        log.info("Searching products by name: {}", name);
        return productRepository.findByNameContainingIgnoreCase(name);
    }
    
    public Product updateStock(String productId, int quantityChange) {
        log.info("Updating stock for product {}: {}", productId, quantityChange);
        
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found: " + productId));
        
        int newStock = product.getStock() + quantityChange;
        if (newStock < 0) {
            throw new RuntimeException("Insufficient stock for product: " + productId);
        }
        
        product.setStock(newStock);
        return productRepository.save(product);
    }
    
    public boolean hasStock(String productId, int quantity) {
        return productRepository.findById(productId)
                .map(product -> product.getStock() >= quantity)
                .orElse(false);
    }
}
