package com.example.order_service.configurations;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.example.order_service.components.HeaderAuthenticationFilter;
import com.example.order_service.components.InternalApiAuthFilter;

@Configuration
@EnableMethodSecurity
@EnableWebSecurity
public class WebSecurityConfig {

    @Autowired
    private HeaderAuthenticationFilter headerAuthenticationFilter;

    @Autowired
    private InternalApiAuthFilter internalApiAuthFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)throws Exception{

        http
        .csrf(AbstractHttpConfigurer::disable)
        .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .addFilterBefore(internalApiAuthFilter , UsernamePasswordAuthenticationFilter.class)
        .addFilterAfter(headerAuthenticationFilter, InternalApiAuthFilter.class)
        .authorizeHttpRequests(auth -> auth
            
            .requestMatchers("/api/internal/**").hasRole("INTERNAL_SERVICE")

            // Các API khác -> phải authenticated
            .anyRequest().authenticated()
         );

        return http.build();
    }

}
