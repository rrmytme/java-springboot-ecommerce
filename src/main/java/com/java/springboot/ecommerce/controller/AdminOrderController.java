package com.java.springboot.ecommerce.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.java.springboot.ecommerce.dto.OrderStatusUpdateRequestDto;
import com.java.springboot.ecommerce.entity.OrderEntity;
import com.java.springboot.ecommerce.service.OrderService;

@RestController
@RequestMapping("/api/admin/orders")
public class AdminOrderController {

    @Autowired private OrderService orderService;

    @GetMapping
    public List<OrderEntity> getAllOrders() {
        return orderService.getAllOrders();
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<Map<String, String>>  updateOrderStatus(
            @PathVariable Long id,
            @RequestBody OrderStatusUpdateRequestDto request
    ) {
        OrderEntity updated = orderService.updateOrderStatus(id, request.getStatus());
        Map<String, String> response = new HashMap<>();
        response.put("message", "Order status updated to " + request.getStatus());
        return ResponseEntity.ok(response);
    }
}
