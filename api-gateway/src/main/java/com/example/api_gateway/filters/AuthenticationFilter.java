package com.example.api_gateway.filters;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;

import java.util.List;

import org.springframework.http.server.reactive.ServerHttpRequest;

import com.example.api_gateway.dtos.UserDto;

@Component
public class AuthenticationFilter implements GlobalFilter, Ordered {

    private final WebClient.Builder webClientBuilder;

    // Danh sách các endpoint công khai, không cần xác thực
    private final List<String> publicEndpoints = List.of(
            "/api/v1/auth/register",
            "/api/v1/auth/login"
    );

    public AuthenticationFilter(WebClient.Builder webClientBuilder) {
        this.webClientBuilder = webClientBuilder;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getPath().toString();

        // 1. Bỏ qua xác thực cho các endpoint công khai
        if (publicEndpoints.stream().anyMatch(path::startsWith)) {
            return chain.filter(exchange);
        }

        // 2. Kiểm tra sự tồn tại của Authorization header
        String authHeader = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return unauthenticated(exchange);
        }
        String token = authHeader.substring(7);

        // 3. Gọi đến auth-service để xác thực token
        return webClientBuilder.build().post()
                .uri("http://localhost:8086/api/v1/auth/validate") // Sử dụng service name đã đăng ký với Eureka
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .retrieve() // Gửi request và nhận response
                .bodyToMono(UserDto.class) // Chuyển response body thành đối tượng UserDto
                .flatMap(userDto -> {
                    // 1. Tạo request mới với headers bổ sung
                    ServerHttpRequest mutatedRequest = exchange.getRequest().mutate()
                            .header("X-Username", userDto.getUsername())
                            .header("X-Role", userDto.getRoles()) 
                            .build();

                    // 2. Tạo exchange mới dựa trên request mới
                    ServerWebExchange mutatedExchange = exchange.mutate()
                            .request(mutatedRequest)
                            .build();
                    // "Mở cổng" - cho request đi tiếp đến service đích
                    return chain.filter(mutatedExchange);
                })
                .onErrorResume(e -> {
                    // 5. Nếu có lỗi xảy ra (token không hợp lệ, auth-service down, etc.)
                    return unauthenticated(exchange);
                });
    }

    // Phương thức helper để trả về lỗi 401 Unauthorized
    private Mono<Void> unauthenticated(ServerWebExchange exchange) {
        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        return exchange.getResponse().setComplete();
    }

    @Override
    public int getOrder() {
        return -1; // Đảm bảo filter này chạy trước các filter định tuyến mặc định
    }
}
