package com.example.api_gateway.filters;


import java.util.Map;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.server.ServerWebExchange;
import com.example.api_gateway.components.JwtTokenUtil;

import io.jsonwebtoken.Claims;
import reactor.core.publisher.Mono;

@Component
public class JwtTokenFilter implements GlobalFilter {

    @Autowired
    private JwtTokenUtil jwtTokenUtil;
    

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();

        if(isByPassToken(request)){
            return chain.filter(exchange);
        }

        // Lấy Authorization header
        String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if(authHeader == null || !authHeader.startsWith("Bearer ")){
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }

        String token = authHeader.substring(7);

        // Valid JWT
        if(!jwtTokenUtil.validateToken(token)){
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }

        // decode claim
        Claims claims = jwtTokenUtil.extractAllClaims(token);
        String username = jwtTokenUtil.extractUserName(token);
        String role = claims.get("role", String.class);

        // Gan thong tin user va header de forward xuong service
        ServerHttpRequest modifiedRequest = request.mutate()
            .header("X-Username", username != null ? username : "")
            .header("X-Role", role != null ? role : "")
            .build();
        return chain.filter(exchange.mutate().request(modifiedRequest).build());
    }

    // Check (path + method) có trong whitelist không
    private static final Map<String, Set<String>> BYPASS = Map.of(
        "/api/v1/products/**", Set.of("GET"),
        "/api/v1/auth/**", Set.of("POST")
    );

    private boolean isByPassToken(ServerHttpRequest request){
        String path = request.getURI().getPath();
        HttpMethod method = request.getMethod();
        String methodValue = (method != null) ? method.name() : "";
        
        AntPathMatcher matcher = new AntPathMatcher();

        return BYPASS.entrySet().stream().anyMatch(entry ->
            matcher.match(entry.getKey(), path) &&
            entry.getValue().contains(methodValue)
        );
    }   

}
