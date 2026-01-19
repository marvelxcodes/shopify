package com.shopify.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderItem {
    
    private String id;
    
    private String productId;
    
    private Integer quantity;
    
    private Double price; // Price at time of order
}
