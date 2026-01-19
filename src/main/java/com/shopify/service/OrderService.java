package com.shopify.service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.shopify.dto.CreateOrderRequest;
import com.shopify.dto.OrderResponse;
import com.shopify.model.CartItem;
import com.shopify.model.Order;
import com.shopify.model.OrderItem;
import com.shopify.model.Payment;
import com.shopify.model.Product;
import com.shopify.repository.OrderRepository;
import com.shopify.repository.PaymentRepository;
import com.shopify.repository.ProductRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {
    
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final PaymentRepository paymentRepository;
    private final CartService cartService;
    private final ProductService productService;
    
    public Order createOrderFromCart(CreateOrderRequest request) {
        log.info("Creating order from cart for user: {}", request.getUserId());
        
        // Get cart items
        List<CartItem> cartItems = cartService.getCartItemsByUserId(request.getUserId());
        
        if (cartItems.isEmpty()) {
            throw new RuntimeException("Cart is empty for user: " + request.getUserId());
        }
        
        // Validate stock and calculate total
        List<OrderItem> orderItems = new ArrayList<>();
        double totalAmount = 0.0;
        
        for (CartItem cartItem : cartItems) {
            Product product = productRepository.findById(cartItem.getProductId())
                    .orElseThrow(() -> new RuntimeException("Product not found: " + cartItem.getProductId()));
            
            // Check stock
            if (product.getStock() < cartItem.getQuantity()) {
                throw new RuntimeException("Insufficient stock for product: " + product.getName() + 
                        ". Available: " + product.getStock() + ", Requested: " + cartItem.getQuantity());
            }
            
            // Create order item
            OrderItem orderItem = OrderItem.builder()
                    .id(UUID.randomUUID().toString())
                    .productId(product.getId())
                    .quantity(cartItem.getQuantity())
                    .price(product.getPrice())
                    .build();
            
            orderItems.add(orderItem);
            totalAmount += product.getPrice() * cartItem.getQuantity();
        }
        
        // Update product stock
        for (CartItem cartItem : cartItems) {
            productService.updateStock(cartItem.getProductId(), -cartItem.getQuantity());
        }
        
        // Create order
        Order order = Order.builder()
                .userId(request.getUserId())
                .totalAmount(totalAmount)
                .status("CREATED")
                .createdAt(Instant.now())
                .items(orderItems)
                .build();
        
        Order savedOrder = orderRepository.save(order);
        log.info("Order created with id: {}", savedOrder.getId());
        
        // Clear cart
        cartService.clearCart(request.getUserId());
        log.info("Cart cleared for user: {}", request.getUserId());
        
        return savedOrder;
    }
    
    public Optional<Order> getOrderById(String orderId) {
        log.info("Fetching order by id: {}", orderId);
        return orderRepository.findById(orderId);
    }
    
    public OrderResponse getOrderWithPayment(String orderId) {
        log.info("Fetching order with payment details: {}", orderId);
        
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found: " + orderId));
        
        Payment payment = paymentRepository.findByOrderId(orderId).orElse(null);
        
        return OrderResponse.builder()
                .id(order.getId())
                .userId(order.getUserId())
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus())
                .createdAt(order.getCreatedAt())
                .items(order.getItems())
                .payment(payment)
                .build();
    }
    
    public List<Order> getOrdersByUserId(String userId) {
        log.info("Fetching orders for user: {}", userId);
        return orderRepository.findByUserId(userId);
    }
    
    public Order updateOrderStatus(String orderId, String status) {
        log.info("Updating order {} status to: {}", orderId, status);
        
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found: " + orderId));
        
        order.setStatus(status);
        return orderRepository.save(order);
    }
    
    public Order cancelOrder(String orderId) {
        log.info("Cancelling order: {}", orderId);
        
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found: " + orderId));
        
        if (!"CREATED".equals(order.getStatus())) {
            throw new RuntimeException("Cannot cancel order with status: " + order.getStatus());
        }
        
        // Restore stock
        for (OrderItem item : order.getItems()) {
            productService.updateStock(item.getProductId(), item.getQuantity());
        }
        
        order.setStatus("CANCELLED");
        return orderRepository.save(order);
    }
}
