package com.example.auth_service.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpHeaders;
import com.example.auth_service.common_lib.LoginRequest;
import com.example.auth_service.common_lib.UserRegisterRequest;
import com.example.auth_service.components.JwtTokenUtil;
import com.example.auth_service.dtos.request.RefreshTokenRequest;
import com.example.auth_service.dtos.response.ApiResponse;
import com.example.auth_service.dtos.response.JwtTokenResponse;
import com.example.auth_service.dtos.response.UserDto;
import com.example.auth_service.dtos.response.UserResponse;
import com.example.auth_service.service.AuthService;
import com.example.auth_service.service.JwtService;

import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/v1/auth")
@Slf4j(topic = "AUTH-CONTROLLER")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;
    private final JwtTokenUtil jwtTokenUtil;
    private final JwtService jwtService;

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

    @PostMapping("/validate")
    public ResponseEntity<UserDto> validateToken(@RequestHeader(HttpHeaders.AUTHORIZATION) String authHeader){
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        String token = authHeader.substring(7);

        try {
            if(!jwtTokenUtil.validateToken(token)){
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }

            String username = jwtTokenUtil.extractUsername(token);
            Claims claims = jwtTokenUtil.extractAllClaims(token);
            String role = claims.get("role", String.class);

            UserDto userDto = UserDto.builder()
                .Username(username)
                .roles(role)
            .build();
            return ResponseEntity.ok(userDto);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

    }
}
