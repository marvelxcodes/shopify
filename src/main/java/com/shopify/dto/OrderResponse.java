package com.shopify.dto;

import java.time.Instant;
import java.util.List;

import com.shopify.model.OrderItem;
import com.shopify.model.Payment;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {
    
    private String id;
    
    private String userId;
    
    private Double totalAmount;
    
    private String status;
    
    private Instant createdAt;
    
    private List<OrderItem> items;
    
    private Payment payment;
}
