package com.shopify.service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.shopify.dto.AddToCartRequest;
import com.shopify.dto.CartItemResponse;
import com.shopify.model.CartItem;
import com.shopify.model.Product;
import com.shopify.repository.CartRepository;
import com.shopify.repository.ProductRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class CartService {
    
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    
    public CartItem addToCart(AddToCartRequest request) {
        log.info("Adding to cart - userId: {}, productId: {}, quantity: {}", 
                request.getUserId(), request.getProductId(), request.getQuantity());
        
        // Validate product exists
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found: " + request.getProductId()));
        
        // Check stock availability
        if (product.getStock() < request.getQuantity()) {
            throw new RuntimeException("Insufficient stock. Available: " + product.getStock());
        }
        
        // Check if item already in cart
        Optional<CartItem> existingItem = cartRepository.findByUserIdAndProductId(
                request.getUserId(), request.getProductId());
        
        CartItem cartItem;
        if (existingItem.isPresent()) {
            // Update quantity
            cartItem = existingItem.get();
            int newQuantity = cartItem.getQuantity() + request.getQuantity();
            
            // Validate stock for new quantity
            if (product.getStock() < newQuantity) {
                throw new RuntimeException("Insufficient stock for total quantity. Available: " + product.getStock());
            }
            
            cartItem.setQuantity(newQuantity);
            log.info("Updated cart item quantity to: {}", newQuantity);
        } else {
            // Create new cart item
            cartItem = CartItem.builder()
                    .userId(request.getUserId())
                    .productId(request.getProductId())
                    .quantity(request.getQuantity())
                    .build();
            log.info("Created new cart item");
        }
        
        return cartRepository.save(cartItem);
    }
    
    public List<CartItemResponse> getCartByUserId(String userId) {
        log.info("Fetching cart for user: {}", userId);
        
        List<CartItem> cartItems = cartRepository.findByUserId(userId);
        
        return cartItems.stream()
                .map(this::toCartItemResponse)
                .collect(Collectors.toList());
    }
    
    public List<CartItem> getCartItemsByUserId(String userId) {
        return cartRepository.findByUserId(userId);
    }
    
    public void clearCart(String userId) {
        log.info("Clearing cart for user: {}", userId);
        cartRepository.deleteByUserId(userId);
    }
    
    private CartItemResponse toCartItemResponse(CartItem cartItem) {
        Product product = productRepository.findById(cartItem.getProductId())
                .orElse(null);
        
        return CartItemResponse.builder()
                .id(cartItem.getId())
                .productId(cartItem.getProductId())
                .quantity(cartItem.getQuantity())
                .product(product)
                .build();
    }
}
