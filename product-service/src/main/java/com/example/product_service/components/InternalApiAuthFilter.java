package com.example.product_service.components;

import java.io.IOException;
import java.util.Collections;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class InternalApiAuthFilter extends OncePerRequestFilter {

    @Value("${internal.api.key}")
    private String configuredApiKey;

    private static final String API_KEY_HEADER = "X-Internal-API-Key";

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request
                                    , @NonNull HttpServletResponse response
                                    , @NonNull FilterChain filterChain) throws ServletException, IOException {
        
        String requestApiKey = request.getHeader(API_KEY_HEADER);
        if(configuredApiKey.equals(requestApiKey)){
            var auth = new UsernamePasswordAuthenticationToken(
                "INTERNAL_SERVICE",
                null,
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_INTERNAL_SERVICE"))
            );
             SecurityContextHolder.getContext().setAuthentication(auth);
        }
        filterChain.doFilter(request, response);
    }

}
