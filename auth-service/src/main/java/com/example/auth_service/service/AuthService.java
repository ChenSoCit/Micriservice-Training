package com.example.auth_service.service;


import com.example.auth_service.common_lib.LoginRequest;
import com.example.auth_service.common_lib.UserRegisterRequest;
import com.example.auth_service.dtos.request.RefreshTokenRequest;
import com.example.auth_service.dtos.response.JwtTokenResponse;
import com.example.auth_service.dtos.response.UserResponse;

public interface AuthService {
    JwtTokenResponse login(LoginRequest request);

    JwtTokenResponse refresToken(RefreshTokenRequest request);

    UserResponse register(UserRegisterRequest request);
}
