
package com.nexbank.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import org.springframework.http.HttpStatus;

import java.io.IOException;

@Component
public class LoginRateLimitFilter extends OncePerRequestFilter {

    private final LoginRateLimiter loginRateLimiter;

    public LoginRateLimitFilter(LoginRateLimiter loginRateLimiter) {
        this.loginRateLimiter = loginRateLimiter;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        boolean loginRequest =
                HttpMethod.POST.matches(request.getMethod())
                        && "/api/accounts/login".equals(request.getRequestURI());

        if (loginRequest) {

            String clientIp = request.getRemoteAddr();

            boolean allowed = loginRateLimiter.isAllowed(clientIp);

            if (!allowed) {

                response.setStatus(
                        HttpStatus.TOO_MANY_REQUESTS.value()
                );
                response.setContentType(
                        MediaType.APPLICATION_JSON_VALUE
                );

                response.getWriter().write("""
                        {
                            "status": 429,
                            "error": "Too Many Requests",
                            "message": "Too many login attempts. Please try again later."
                        }
                        """);

                return;
            }
        }

        filterChain.doFilter(request, response);
    }
}
