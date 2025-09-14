package com.java.springboot.ecommerce.service;

import com.java.springboot.ecommerce.dto.ChangePasswordRequestDto;
import com.java.springboot.ecommerce.dto.LoginRequestDto;
import com.java.springboot.ecommerce.dto.LoginResponseDto;
import com.java.springboot.ecommerce.dto.RegisterRequestDto;
import com.java.springboot.ecommerce.dto.UpdateUserRequestDto;
import com.java.springboot.ecommerce.dto.UserDto;
import com.java.springboot.ecommerce.dto.UserResponseDto;
import org.springframework.stereotype.Service;

@Service
public interface UserService {
    UserResponseDto registerUser(RegisterRequestDto request);
    LoginResponseDto loginUser(LoginRequestDto request);

    String forgotPassword(String email);
    void resetPassword(String token, String newPassword);

    void updateUserProfile(UpdateUserRequestDto request);
    void changePassword(ChangePasswordRequestDto request);

    UserDto getCurrentUserProfile();
}
