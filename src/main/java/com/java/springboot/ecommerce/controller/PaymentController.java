package com.java.springboot.ecommerce.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.java.springboot.ecommerce.dto.PaymentConfirmationRequestDto;
import com.java.springboot.ecommerce.entity.OrderEntity;
import com.java.springboot.ecommerce.repository.OrderRepository;
import com.java.springboot.ecommerce.service.OrderService;
import com.java.springboot.ecommerce.service.StripeService;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.param.PaymentIntentCreateParams;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderService orderService;

    @Autowired
    private StripeService stripeService;

    @PostMapping("/create-payment-intent/{orderId}")
    public ResponseEntity<?> createPaymentIntent(@PathVariable Long orderId) {
        OrderEntity order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        try {
            PaymentIntentCreateParams params =
                    PaymentIntentCreateParams.builder()
                            .setAmount((long) (order.getTotalPrice() * 100)) // Stripe expects amount in cents
                            .setCurrency("inr")
                            .putMetadata("order_id", String.valueOf(orderId))
                            .build();

            PaymentIntent intent = PaymentIntent.create(params);

            Map<String, Object> responseData = new HashMap<>();
            responseData.put("clientSecret", intent.getClientSecret());

            return ResponseEntity.ok(responseData);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Payment Intent creation failed");
        }
    }

    @PostMapping("/payments/confirm")
    public ResponseEntity<?> confirmPayment(@RequestBody PaymentConfirmationRequestDto request) throws StripeException {
        String paymentIntentId = request.getPaymentIntentId();
        Long orderId = request.getOrderId();

        // verify with Stripe
        PaymentIntent intent = stripeService.retrievePaymentIntent(paymentIntentId);

        if ("succeeded".equals(intent.getStatus())) {
            orderService.completeOrder(request);
            return ResponseEntity.ok("Order completed successfully.");
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Payment failed.");
        }
    }
}
