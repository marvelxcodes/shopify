# Shopify E-Commerce Backend API

A minimal e-commerce backend system built with Spring Boot featuring:
- Product management
- Shopping cart functionality
- Order processing
- Payment processing with mock service
- Webhook-based payment status updates

## Architecture

```
┌─────────────────┐     ┌─────────────────────┐     ┌─────────────────┐
│                 │     │                     │     │                 │
│  Client/Postman │────▶│  E-Commerce API     │────▶│  MongoDB        │
│                 │     │  (Port 8080)        │     │                 │
└─────────────────┘     └─────────────────────┘     └─────────────────┘
                                  │
                                  ▼
                        ┌─────────────────────┐
                        │  Payment Webhook    │
                        │  (Mock Service)     │
                        └─────────────────────┘
```

## Prerequisites

- Java 21+
- MongoDB (running on localhost:27017)
- Gradle

## Setup Instructions

### 1. Start MongoDB

```bash
# Using Docker
docker run -d -p 27017:27017 --name mongodb mongo:latest

# Or using local MongoDB installation
mongod --dbpath /data/db
```

### 2. Build the Project

```bash
./gradlew build
```

### 3. Run the Application

```bash
./gradlew bootRun
```

The application will start on `http://localhost:8080`

## API Endpoints

### Product APIs

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/products` | Create a new product |
| GET | `/api/products` | Get all products |
| GET | `/api/products/{id}` | Get product by ID |
| GET | `/api/products/search?q={name}` | Search products by name |

### Cart APIs

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/cart/add` | Add item to cart |
| GET | `/api/cart/{userId}` | Get user's cart |
| DELETE | `/api/cart/{userId}/clear` | Clear user's cart |

### Order APIs

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/orders` | Create order from cart |
| GET | `/api/orders/{orderId}` | Get order details |
| GET | `/api/orders/user/{userId}` | Get user's orders |
| POST | `/api/orders/{orderId}/cancel` | Cancel order |

### Payment APIs

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/payments/create` | Create payment for order |
| GET | `/api/payments/order/{orderId}` | Get payment by order |

### Webhook APIs

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/webhooks/payment` | Payment webhook callback |
| GET | `/api/webhooks/health` | Webhook health check |

## Sample API Requests

### 1. Create Product

```bash
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Laptop",
    "description": "Gaming Laptop",
    "price": 50000.0,
    "stock": 10
  }'
```

### 2. Add to Cart

```bash
curl -X POST http://localhost:8080/api/cart/add \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "user123",
    "productId": "<product_id>",
    "quantity": 2
  }'
```

### 3. Create Order

```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "user123"
  }'
```

### 4. Create Payment

```bash
curl -X POST http://localhost:8080/api/payments/create \
  -H "Content-Type: application/json" \
  -d '{
    "orderId": "<order_id>",
    "amount": 100000.0
  }'
```

## Complete Purchase Flow

1. **Create Products** → POST /api/products
2. **Add Items to Cart** → POST /api/cart/add
3. **View Cart** → GET /api/cart/{userId}
4. **Create Order** → POST /api/orders
5. **Create Payment** → POST /api/payments/create
6. **Wait for Webhook** (automatic after ~3 seconds)
7. **Check Order Status** → GET /api/orders/{orderId}

## Database Schema (ER Diagram)

```
┌─────────┐     ┌────────────┐     ┌─────────────┐
│  USER   │─1:N─│ CART_ITEM  │     │   PRODUCT   │
└─────────┘     └────────────┘     └─────────────┘
     │                │                    │
     │                └────N:1─────────────┘
     │
     │ 1:N        ┌─────────────┐
     └───────────▶│    ORDER    │
                  └─────────────┘
                        │
              ┌─────────┼─────────┐
              │         │         │
              ▼         ▼         ▼
         ┌────────┐ ┌────────┐ ┌─────────┐
         │ORDER_  │ │PAYMENT │ │ PRODUCT │
         │ ITEM   │ │ (1:1)  │ │  (N:1)  │
         └────────┘ └────────┘ └─────────┘
```

## Project Structure

```
src/main/java/com/shopify/
├── ShopifyApplication.java
├── config/
│   └── AppConfig.java
├── controller/
│   ├── CartController.java
│   ├── OrderController.java
│   ├── PaymentController.java
│   └── ProductController.java
├── dto/
│   ├── AddToCartRequest.java
│   ├── ApiResponse.java
│   ├── CartItemResponse.java
│   ├── CreateOrderRequest.java
│   ├── CreateProductRequest.java
│   ├── OrderResponse.java
│   ├── PaymentRequest.java
│   ├── PaymentResponse.java
│   └── PaymentWebhookRequest.java
├── exception/
│   └── GlobalExceptionHandler.java
├── model/
│   ├── CartItem.java
│   ├── Order.java
│   ├── OrderItem.java
│   ├── Payment.java
│   ├── Product.java
│   └── User.java
├── repository/
│   ├── CartRepository.java
│   ├── OrderRepository.java
│   ├── PaymentRepository.java
│   ├── ProductRepository.java
│   └── UserRepository.java
├── service/
│   ├── CartService.java
│   ├── OrderService.java
│   ├── PaymentService.java
│   └── ProductService.java
└── webhook/
    └── PaymentWebhookController.java
```

## Mock Payment Service

The application includes a built-in mock payment service that:
- Simulates payment processing with a 3-second delay
- Has a 90% success rate
- Automatically triggers webhook callback
- Updates order status based on payment result

## Order Status Flow

```
CREATED → PAID (on successful payment)
       → FAILED (on failed payment)
       → CANCELLED (on manual cancellation)
```

## Testing with Postman

Import the provided Postman collection `postman_collection.json` for complete API testing.

## Technology Stack

- **Java 21**
- **Spring Boot 4.0.1**
- **Spring Data MongoDB**
- **Lombok**
- **Gradle**

## Author

Prithviraj Pillai - In-Class Assignment
