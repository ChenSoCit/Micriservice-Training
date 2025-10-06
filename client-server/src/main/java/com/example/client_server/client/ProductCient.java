package com.example.client_server.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import com.example.client_server.dto.ProductRequest;
import com.example.client_server.dto.ProductResponse;

@FeignClient(name = "product-service",  url = "http://localhost:8082/api/v1/products")
public interface  ProductCient {
    @PostMapping
    ProductResponse createProduct(@RequestBody ProductRequest request,
                                  @RequestHeader("Authorization") String token);
}
