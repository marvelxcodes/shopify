package com.shopify.webhook;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.shopify.dto.PaymentWebhookRequest;
import com.shopify.service.PaymentService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/webhooks")
@RequiredArgsConstructor
public class PaymentWebhookController {
    
    private final PaymentService paymentService;
    
    @PostMapping("/payment")
    public ResponseEntity<Map<String, String>> handlePaymentWebhook(@RequestBody PaymentWebhookRequest request) {
        log.info("POST /api/webhooks/payment - Received payment webhook: event={}", request.getEvent());
        
        try {
            paymentService.processPaymentWebhook(request);
            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "message", "Webhook processed successfully"
            ));
        } catch (Exception e) {
            log.error("Error processing payment webhook", e);
            return ResponseEntity.badRequest().body(Map.of(
                    "status", "error",
                    "message", e.getMessage()
            ));
        }
    }
    
    // Health check endpoint for webhook
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> webhookHealth() {
        return ResponseEntity.ok(Map.of(
                "status", "healthy",
                "service", "payment-webhook"
        ));
    }
}
