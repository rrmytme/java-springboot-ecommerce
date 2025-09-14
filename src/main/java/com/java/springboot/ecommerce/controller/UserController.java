package com.java.springboot.ecommerce.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.java.springboot.ecommerce.dto.ChangePasswordRequestDto;
import com.java.springboot.ecommerce.dto.UpdateUserRequestDto;
import com.java.springboot.ecommerce.dto.UserDto;
import com.java.springboot.ecommerce.entity.OrderEntity;
import com.java.springboot.ecommerce.service.JwtService;
import com.java.springboot.ecommerce.service.OrderService;
import com.java.springboot.ecommerce.service.UserService;

@RestController
@RequestMapping("/api/user")
public class UserController {
    @Autowired
    private UserService userService;
    @Autowired
    private JwtService jwtService;
    @Autowired
    private OrderService orderService;

    @GetMapping("/me")
    public ResponseEntity<UserDto> getMyProfile() {
        return ResponseEntity.ok(userService.getCurrentUserProfile());
    }

    @PutMapping("/update")
    public ResponseEntity<?> updateProfile(@RequestBody UpdateUserRequestDto request) {
        userService.updateUserProfile(request);
        return ResponseEntity.ok(Map.of("message", "Profile updated"));
    }

    @PutMapping("/change-password")
    public ResponseEntity<?> changePassword(@RequestBody ChangePasswordRequestDto request) {
        userService.changePassword(request);
        return ResponseEntity.ok(Map.of("message", "Password changed successfully"));
    }

    @GetMapping("/orders")
    public ResponseEntity<List<OrderEntity>> getUserOrders() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();

        List<OrderEntity> orders = orderService.getOrdersByUser(email);
        return ResponseEntity.ok(orders);
    }
}
