package com.bezkoder.springjwt.security;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class SecurityHeadersFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletResponse httpResponse = (HttpServletResponse) response;

        // Content Security Policy
        httpResponse.setHeader("Content-Security-Policy", "default-src 'self'");

        // HTTP Strict Transport Security (HSTS)
        // Nota: Solo funciona con HTTPS, pero lo configuramos para producción
        httpResponse.setHeader("Strict-Transport-Security", "max-age=31536000; includeSubDomains");

        // X-Content-Type-Options
        httpResponse.setHeader("X-Content-Type-Options", "nosniff");

        // Referrer-Policy
        httpResponse.setHeader("Referrer-Policy", "no-referrer");

        // X-Frame-Options (previene clickjacking)
        httpResponse.setHeader("X-Frame-Options", "DENY");

        // X-XSS-Protection (protección contra XSS)
        httpResponse.setHeader("X-XSS-Protection", "1; mode=block");

        chain.doFilter(request, response);
    }
}