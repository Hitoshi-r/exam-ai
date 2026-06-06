package com.examai.security;

import com.examai.utils.JwtUtils;
import com.examai.utils.UserContext;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getServletPath();
        if (HttpMethod.OPTIONS.matches(request.getMethod())) {
            return true;
        }
        return path.equals("/")
                || path.equals("/error")
                || path.equals("/favicon.ico")
                || path.equals("/index.html")
                || path.equals("/manifest.webmanifest")
                || path.equals("/icons.svg")
                || path.startsWith("/assets/")
                || path.equals("/user/register")
                || path.equals("/user/login");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        try {
            String header = request.getHeader("Authorization");

            if (header == null || !header.startsWith("Bearer ")) {
                filterChain.doFilter(request, response);
                return;
            }

            String token = header.substring(7);
            Claims claims = JwtUtils.parseToken(token);

            Object userIdObj = claims.get("userId");
            Long userId = Long.valueOf(String.valueOf(userIdObj));
            String username = String.valueOf(claims.get("username"));

            request.setAttribute("userId", userId);
            request.setAttribute("username", username);
            UserContext.setUserId(userId);

            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(username, null, Collections.emptyList());
            SecurityContextHolder.getContext().setAuthentication(authentication);

            filterChain.doFilter(request, response);
        } catch (Exception e) {
            SecurityContextHolder.clearContext();
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"message\":\"Token无效或已过期\",\"data\":null}");
        } finally {
            UserContext.clear();
        }
    }
}
