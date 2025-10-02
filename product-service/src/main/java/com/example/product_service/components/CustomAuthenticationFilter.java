package com.example.product_service.components;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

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
public class CustomAuthenticationFilter extends OncePerRequestFilter{

    @Override
    protected void doFilterInternal( @NonNull HttpServletRequest request
                                    , @NonNull HttpServletResponse response
                                    , @NonNull FilterChain filterChain)
            throws ServletException, IOException {
        
            String username = request.getHeader("X-Username");
            String roleHeader = request.getHeader("X-Role");

            if(username == null || username.isEmpty()){
                filterChain.doFilter(request, response);
                return;
            }

            List<SimpleGrantedAuthority> authorities = null;
            if(roleHeader != null && !roleHeader.isEmpty()){
                authorities = Arrays.stream(roleHeader.split(","))
                                    .map(role -> new SimpleGrantedAuthority("ROLE_"+role))
                                    .collect(Collectors.toList());
            }
            UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(username, null, authorities);

            SecurityContextHolder.getContext().setAuthentication(authenticationToken);

            filterChain.doFilter(request, response);
    }

}
