package com.example.user_service.component;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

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

    // đọc các header mà Gateway đã thêm vào, sau đó tạo ra một đối tượng Authentication và đưa nó vào SecurityContext của Spring.
    @Override
    protected void doFilterInternal(HttpServletRequest request
                                , HttpServletResponse response
                                , FilterChain filterChain)
            throws ServletException, IOException {
        
            String username = request.getHeader("X-Username");
            String roleHeader = request.getHeader("X-Role");

            if(username == null || username.isEmpty()){
                filterChain.doFilter(request, response);
                return;
            }

            // Chuyển đổi chuỗi roles (phân tách bằng dấu phẩy) thành một List các SimpleGrantedAuthority
            List<SimpleGrantedAuthority> authorities = null;
            if(roleHeader != null && !roleHeader.isEmpty()){
                authorities = Arrays.stream(roleHeader.split(","))
                                    .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                                    .collect(Collectors.toList());
            }
            
            // Tạo đối tượng Authentication
            // Tham số thứ 2 (credentials) thường là null vì chúng ta đã xác thực ở Gateway rồi
            UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken
            (username,null, authorities);

            // Thiết lập đối tượng Authentication vào SecurityContext
            // Từ đây, Spring Security sẽ biết người dùng này là ai và có quyền gì
            SecurityContextHolder.getContext().setAuthentication(authenticationToken);

        // Chuyển request cho filter tiếp theo trong chuỗi
        filterChain.doFilter(request, response);
    }

}
