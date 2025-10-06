package com.example.client_server.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;


@FeignClient(name = "auth-service", url = "http://localhost:8086/api/v1/auth")
public interface AuthClient {
    @GetMapping("/verify")
    ResponseEntity<Boolean> verifyToken(@RequestHeader("Authorization") String token);
}
