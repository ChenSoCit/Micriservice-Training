package com.example.user_service.configurations;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.example.user_service.component.CustomAuthenticationFilter;
import com.example.user_service.component.InternalApiAuthFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity // Bật tính năng phân quyền tại tầng method (@PreAuthorize)
public class WebSecurityConfig {

    @Autowired
    private CustomAuthenticationFilter customAuthenticationFilter;

    @Autowired
    private InternalApiAuthFilter internalApiAuthFilter;

    @Bean 
    public SecurityFilterChain securityFilterChain(HttpSecurity http)throws Exception{
        http
        // Vô hiệu hóa CSRF vì chúng ta dùng token-based authentication (stateless)
        .csrf(AbstractHttpConfigurer::disable)

        // Cấu hình session management là STATELESS
        // Vì mỗi request đều phải chứa thông tin xác thực, không dựa vào session phía server
        .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

        // Thêm các filter vào đúng vị trí trong chuỗi filter của Spring Security
        // Filter nội bộ sẽ chạy trước
        .addFilterBefore(internalApiAuthFilter, UsernamePasswordAuthenticationFilter.class)
        // Filter cho người dùng chạy sau
        .addFilterAfter(customAuthenticationFilter, InternalApiAuthFilter.class )

        // Cấu hình phân quyền cho các request
        .authorizeHttpRequests(auth -> auth
                // Bất kỳ request nào đến đường dẫn /api/internal đều PHẢI có quyền 'ROLE_INTERNAL_SERVICE'.
                .requestMatchers("/api/internal/**").hasRole("INTERNAL_SERVICE")

                
                // request khác → yêu cầu authenticated
                .anyRequest().authenticated()
        );
        return http.build();
    }
}
