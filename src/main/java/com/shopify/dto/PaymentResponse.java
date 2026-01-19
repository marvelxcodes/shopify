package com.shopify.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentResponse {
    
    private String paymentId;
    
    private String orderId;
    
    private Double amount;
    
    private String status;
    
    private String razorpayOrderId; // For Razorpay integration
}
