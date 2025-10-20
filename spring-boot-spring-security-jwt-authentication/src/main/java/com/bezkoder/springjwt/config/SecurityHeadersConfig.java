package com.bezkoder.springjwt.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Configuration
public class SecurityHeadersConfig implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new HandlerInterceptor() {
            @Override
            public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
                // CSP adaptado para permitir estilos inline del frontend
                response.setHeader("Content-Security-Policy",
                        "default-src 'self'; " +
                                "style-src 'self' 'unsafe-inline'; " +
                                "script-src 'self' 'unsafe-inline'; " +
                                "img-src 'self' data:;");

                // HSTS
                response.setHeader("Strict-Transport-Security",
                        "max-age=31536000; includeSubDomains");

                // X-Content-Type-Options
                response.setHeader("X-Content-Type-Options", "nosniff");

                // Referrer-Policy
                response.setHeader("Referrer-Policy", "no-referrer");

                // X-Frame-Options
                response.setHeader("X-Frame-Options", "DENY");

                // X-XSS-Protection
                response.setHeader("X-XSS-Protection", "1; mode=block");

                // Permissions-Policy (opcional pero recomendado)
                response.setHeader("Permissions-Policy",
                        "geolocation=(), microphone=(), camera=()");

                return true;
            }
        });
    }
}