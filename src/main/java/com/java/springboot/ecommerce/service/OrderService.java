package com.java.springboot.ecommerce.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.java.springboot.ecommerce.dto.CartItemDto;
import com.java.springboot.ecommerce.dto.CreateOrderRequestDto;
import com.java.springboot.ecommerce.dto.PaymentConfirmationRequestDto;
import com.java.springboot.ecommerce.entity.OrderEntity;
import com.java.springboot.ecommerce.entity.OrderItemEntity;
import com.java.springboot.ecommerce.entity.UserEntity;
import com.java.springboot.ecommerce.repository.OrderRepository;
import com.java.springboot.ecommerce.repository.UserRepository;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;

@Service
public class OrderService {
    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private UserRepository userRepository;
    @Value("${stripe.api.key}")
    private String stripeSecretKey;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public OrderEntity createOrder(CreateOrderRequestDto request, String email) {
        UserEntity user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        OrderEntity order = new OrderEntity();
        order.setCreatedAt(LocalDateTime.now());
        order.setStatus("PENDING");
        order.setUser(user);

        double total = 0;

        for (CartItemDto item : request.getItems()) {
            OrderItemEntity orderItem = new OrderItemEntity();
            orderItem.setProductId(item.getProductId());
            orderItem.setProductName(item.getProductName());
            orderItem.setPrice(item.getPrice());
            orderItem.setQuantity(item.getQuantity());
            orderItem.setOrder(order);



            total += item.getPrice() * item.getQuantity();
            order.getItems().add(orderItem);
        }

        order.setTotalPrice(total);
        return orderRepository.save(order);
    }

    public OrderEntity completeOrder(PaymentConfirmationRequestDto request) throws StripeException {
        // Set Stripe secret key
        Stripe.apiKey = stripeSecretKey;

        // Verify order exists
        OrderEntity order = orderRepository.findById(request.getOrderId())
                .orElseThrow(() -> new RuntimeException("Order not found"));

        // Verify payment intent with Stripe
        PaymentIntent paymentIntent = PaymentIntent.retrieve(request.getPaymentIntentId());

        if (!"succeeded".equals(paymentIntent.getStatus())) {
            throw new RuntimeException("Payment not successful");
        }

        // Update order status
        order.setStatus("COMPLETED");
        order.setPaymentIntentId(paymentIntent.getId()); // You may need to add this field in Order entity
        orderRepository.save(order);

        return order;
    }

    public List<OrderEntity> getOrdersByUser(String email) {
        UserEntity user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return orderRepository.findByUser(user);
    }

    // For Admin: Get all orders
    public List<OrderEntity> getAllOrders() {
        return orderRepository.findAllByOrderByCreatedAtDesc(); // Optional: Sort by recent
    }

    // For Admin: Update order status
    public OrderEntity updateOrderStatus(Long orderId, String status) {
        OrderEntity order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        order.setStatus(status);
        return orderRepository.save(order);
    }

    // For Logged-in User: Get their own orders
    public List<OrderEntity> getOrdersByUser(UserEntity user) {
        return orderRepository.findByUserOrderByCreatedAtDesc(user);
    }
}
