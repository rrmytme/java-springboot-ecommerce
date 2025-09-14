package com.java.springboot.ecommerce.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.java.springboot.ecommerce.dto.ForgotPasswordRequestDto;
import com.java.springboot.ecommerce.dto.LoginRequestDto;
import com.java.springboot.ecommerce.dto.LoginResponseDto;
import com.java.springboot.ecommerce.dto.RegisterRequestDto;
import com.java.springboot.ecommerce.dto.ResetPasswordRequestDto;
import com.java.springboot.ecommerce.dto.UserResponseDto;
import com.java.springboot.ecommerce.repository.UserRepository;
import com.java.springboot.ecommerce.service.JwtService;
import com.java.springboot.ecommerce.service.UserService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserService userService;
    @Autowired
    private JwtService jwtService;

    @Autowired
    private UserRepository userRepository;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponseDto> register(@RequestBody RegisterRequestDto request) {
        UserResponseDto userResponse = userService.registerUser(request);
        return ResponseEntity.ok(userResponse);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> loginUser(@RequestBody LoginRequestDto request) {
        return ResponseEntity.ok(userService.loginUser(request));
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestBody ForgotPasswordRequestDto request) {
        String resetLink = userService.forgotPassword(request.getEmail());
        return ResponseEntity.ok("Password reset link (mocked): " + resetLink);
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody ResetPasswordRequestDto request) {
        userService.resetPassword(request.getToken(), request.getNewPassword());
        return ResponseEntity.ok("Password updated successfully");
    }
}
