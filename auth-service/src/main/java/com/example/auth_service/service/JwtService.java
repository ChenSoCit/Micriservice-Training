package com.example.auth_service.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.auth_service.client.UserClient;
import com.example.auth_service.components.JwtTokenUtil;
import com.example.auth_service.dtos.response.UserDto;
import com.example.auth_service.dtos.response.UserLoginResponse;

import io.jsonwebtoken.Claims;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j(topic = "JWT-SERVICE")
public class JwtService {
    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    @Autowired
    private UserClient userClient;

    public UserDto validToken(String Authorization){

        log.info("Authorization: ", Authorization);
        String token = Authorization.substring(7);

        String username = jwtTokenUtil.extractUsername(token);

        Claims claims = jwtTokenUtil.extractAllClaims(token);

        UserLoginResponse userDetail = userClient.getByUserName(username);

        String role = claims.get("role", String.class);
        //Kiểm tra token có hợp lệ không
        if (!jwtTokenUtil.validateToken(token)) {
            throw new RuntimeException("Token is invalid");
        }

        UserDto userResponse = UserDto.builder()
            .Username(userDetail.getUserName())
            .roles(role)
            .build();
    
        return userResponse;
    }
}
