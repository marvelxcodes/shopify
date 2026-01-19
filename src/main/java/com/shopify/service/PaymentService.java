package com.shopify.service;

import java.time.Instant;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.shopify.dto.PaymentRequest;
import com.shopify.dto.PaymentResponse;
import com.shopify.dto.PaymentWebhookRequest;
import com.shopify.model.Order;
import com.shopify.model.Payment;
import com.shopify.repository.OrderRepository;
import com.shopify.repository.PaymentRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {
    
    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final OrderService orderService;
    
    @Value("${payment.mock.service.url:http://localhost:8081}")
    private String mockPaymentServiceUrl;
    
    private RestTemplate restTemplate;
    
    public void setRestTemplate(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }
    
    public PaymentResponse createPayment(PaymentRequest request) {
        log.info("Creating payment for order: {}", request.getOrderId());
        
        // Validate order exists and is in CREATED status
        Order order = orderRepository.findById(request.getOrderId())
                .orElseThrow(() -> new RuntimeException("Order not found: " + request.getOrderId()));
        
        if (!"CREATED".equals(order.getStatus())) {
            throw new RuntimeException("Order is not in CREATED status. Current status: " + order.getStatus());
        }
        
        // Check if payment already exists for this order
        if (paymentRepository.findByOrderId(request.getOrderId()).isPresent()) {
            throw new RuntimeException("Payment already exists for order: " + request.getOrderId());
        }
        
        // Generate payment ID
        String paymentId = "pay_" + UUID.randomUUID().toString().replace("-", "").substring(0, 14);
        
        // Create payment record
        Payment payment = Payment.builder()
                .orderId(request.getOrderId())
                .amount(request.getAmount())
                .status("PENDING")
                .paymentId(paymentId)
                .createdAt(Instant.now())
                .build();
        
        Payment savedPayment = paymentRepository.save(payment);
        log.info("Payment created with id: {}", savedPayment.getId());
        
        // Trigger mock payment processing asynchronously
        triggerMockPaymentProcessing(savedPayment);
        
        return PaymentResponse.builder()
                .paymentId(savedPayment.getPaymentId())
                .orderId(savedPayment.getOrderId())
                .amount(savedPayment.getAmount())
                .status(savedPayment.getStatus())
                .build();
    }
    
    @Async
    public void triggerMockPaymentProcessing(Payment payment) {
        log.info("Triggering mock payment processing for payment: {}", payment.getPaymentId());
        
        // Simulate payment processing delay (3 seconds)
        try {
            Thread.sleep(3000);
            
            // Simulate successful payment (90% success rate)
            boolean isSuccess = Math.random() < 0.9;
            
            // Create webhook request
            PaymentWebhookRequest webhookRequest = PaymentWebhookRequest.builder()
                    .event(isSuccess ? "payment.captured" : "payment.failed")
                    .payload(PaymentWebhookRequest.PaymentPayload.builder()
                            .payment(PaymentWebhookRequest.PaymentDetails.builder()
                                    .id(payment.getPaymentId())
                                    .order_id(payment.getOrderId())
                                    .status(isSuccess ? "captured" : "failed")
                                    .build())
                            .build())
                    .build();
            
            // Process webhook locally (since it's the same service)
            processPaymentWebhook(webhookRequest);
            
        } catch (InterruptedException e) {
            log.error("Mock payment processing interrupted", e);
            Thread.currentThread().interrupt();
        }
    }
    
    public void processPaymentWebhook(PaymentWebhookRequest webhookRequest) {
        log.info("Processing payment webhook: event={}", webhookRequest.getEvent());
        
        PaymentWebhookRequest.PaymentDetails paymentDetails = webhookRequest.getPayload().getPayment();
        String orderId = paymentDetails.getOrder_id();
        String status = paymentDetails.getStatus();
        
        log.info("Payment webhook - orderId: {}, status: {}", orderId, status);
        
        // Update payment status
        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Payment not found for order: " + orderId));
        
        if ("captured".equals(status)) {
            payment.setStatus("SUCCESS");
            orderService.updateOrderStatus(orderId, "PAID");
            log.info("Payment successful - Order {} marked as PAID", orderId);
        } else {
            payment.setStatus("FAILED");
            orderService.updateOrderStatus(orderId, "FAILED");
            log.info("Payment failed - Order {} marked as FAILED", orderId);
        }
        
        paymentRepository.save(payment);
    }
    
    public Payment getPaymentByOrderId(String orderId) {
        return paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Payment not found for order: " + orderId));
    }
}
