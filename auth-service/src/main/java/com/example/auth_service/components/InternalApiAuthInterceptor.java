package com.example.auth_service.components;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import feign.RequestInterceptor;
import feign.RequestTemplate;

@Component
public class InternalApiAuthInterceptor implements RequestInterceptor{

    @Value("${internal.api.key}")
    private String internalApiKey;

    private static final String API_KEY_HEADER = "X-Internal-API-Key"; 
    
    @Override
    public void apply(RequestTemplate template) {
        template.header(API_KEY_HEADER, internalApiKey);
    }

    
}
