package com.example.auth_service.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.auth_service.common_lib.LoginRequest;
import com.example.auth_service.common_lib.UserRegisterRequest;
import com.example.auth_service.components.JwtTokenUtil;
import com.example.auth_service.dtos.request.RefreshTokenRequest;
import com.example.auth_service.dtos.response.ApiResponse;
import com.example.auth_service.dtos.response.JwtTokenResponse;
import com.example.auth_service.dtos.response.UserResponse;
import com.example.auth_service.service.AuthService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/v1/auth")
@Slf4j(topic = "AUTH-CONTROLLER")
@RequiredArgsConstructor
public class AuthController {
    private final JwtTokenUtil jwtTokenUtil;
    private final AuthService authService;


    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserResponse>> register(@RequestBody UserRegisterRequest request) {
        UserResponse user = authService.register(request);

        ApiResponse<UserResponse> response = ApiResponse.<UserResponse>builder()
            .code(HttpStatus.OK.value())
            .message("creating user successfully")
            .data(user)
            .build();

        return ResponseEntity.ok(response);
    }

    @PostMapping("/login")
    public ResponseEntity<JwtTokenResponse> login(@RequestBody LoginRequest request){
        JwtTokenResponse result = authService.login(request);

        return ResponseEntity.status(HttpStatusCode.valueOf(200)).body(result); 
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<JwtTokenResponse> refreshToken(@RequestBody RefreshTokenRequest request){
        JwtTokenResponse result = authService.refresToken(request);

        return ResponseEntity.status(HttpStatusCode.valueOf(200)).body(result); 
    }

    @GetMapping("/verify")
    public ResponseEntity<Boolean> verifyToken(@RequestParam String token) {
        try {
            jwtTokenUtil.validateToken(token);
            return ResponseEntity.ok(true);
        } catch (Exception e) {
            return ResponseEntity.ok(false);
        }
    }

}
