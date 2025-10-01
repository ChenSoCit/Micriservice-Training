package com.example.api_gateway.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.api_gateway.dtos.UserLoginResponse;

@FeignClient(name = "user-service", path = "/api/v1/users")
public interface UserClient {
    
    @GetMapping("/by-name")
    UserLoginResponse getUserName(@RequestParam("username") String username);
    
    
}
