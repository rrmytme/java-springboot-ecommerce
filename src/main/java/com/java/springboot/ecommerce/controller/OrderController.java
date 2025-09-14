package com.java.springboot.ecommerce.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.java.springboot.ecommerce.dto.CreateOrderRequestDto;
import com.java.springboot.ecommerce.dto.OrderItemResponseDto;
import com.java.springboot.ecommerce.dto.OrderResponseDto;
import com.java.springboot.ecommerce.entity.OrderEntity;
import com.java.springboot.ecommerce.repository.OrderRepository;
import com.java.springboot.ecommerce.service.OrderService;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    @Autowired
    private OrderService orderService;

    @Autowired
    private OrderRepository orderRepository;

    @PostMapping("/checkout")
    public ResponseEntity<OrderEntity> checkout(@RequestBody CreateOrderRequestDto request,   @AuthenticationPrincipal UserDetails userDetails ) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName(); // email extracted from JWT
        OrderEntity order = orderService.createOrder(request, email);
        return ResponseEntity.ok(order);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponseDto> getOrder(@PathVariable Long id) {
        OrderEntity order = orderRepository.findById(id).orElseThrow(() -> new RuntimeException("Order not found"));

        OrderResponseDto response = mapToOrderResponse(order);
        return ResponseEntity.ok(response);
    }

    private OrderResponseDto mapToOrderResponse(OrderEntity order) {
        List<OrderItemResponseDto> itemDto = order.getItems().stream().map(item -> {
            OrderItemResponseDto dto = new OrderItemResponseDto();
            dto.setId(item.getId());
            dto.setProductId(item.getProductId());
            dto.setProductName(item.getProductName());
            dto.setPrice(item.getPrice());
            dto.setQuantity(item.getQuantity());
            return dto;
        }).collect(Collectors.toList());

        OrderResponseDto responseDto = new OrderResponseDto();
        responseDto.setId(order.getId());
        responseDto.setOrderDate(order.getCreatedAt());
        responseDto.setTotalPrice(order.getTotalPrice());
        responseDto.setItems(itemDto);
        return responseDto;
    }
}
