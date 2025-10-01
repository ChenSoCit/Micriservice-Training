package com.example.product_service.configurations;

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

import com.example.product_service.components.CustomAccessDeniedHandler;
import com.example.product_service.components.CustomAuthenticationEntryPoint;
import com.example.product_service.components.CustomAuthenticationFilter;
import com.example.product_service.components.InternalApiAuthFilter;
import com.example.product_service.components.InternalApiAuthInterceptor;

@Configuration
@EnableMethodSecurity
@EnableWebSecurity
public class WebSecurityConfig {

    @Autowired
    private CustomAuthenticationFilter customAuthenticationFilter;

    @Autowired
    private InternalApiAuthFilter internalApiAuthFilter;
   

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http
                                            , CustomAuthenticationEntryPoint authEntryPoint
                                            , CustomAccessDeniedHandler accessDeniedHandler) throws Exception{
        http
        .csrf(AbstractHttpConfigurer::disable)

        .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

        .addFilterBefore(internalApiAuthFilter, UsernamePasswordAuthenticationFilter.class)

        .addFilterAfter(customAuthenticationFilter, InternalApiAuthFilter.class)

        .authorizeHttpRequests(auth -> auth
            // Các rule public
            .requestMatchers(HttpMethod.GET, "/api/v1/products/**").permitAll()
            
            .requestMatchers("/api/internal/**").hasRole("INTERNAL_SERVICE")

            // Các request khác thì phải authenticated
            .anyRequest().authenticated()
        )
        .exceptionHandling(ex -> ex
        .authenticationEntryPoint(authEntryPoint)
        .accessDeniedHandler(accessDeniedHandler)
        );

        return http.build();
    }
}
