
package com.nexbank.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;

import com.nexbank.security.LoginRateLimitFilter;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.boot.web.servlet.FilterRegistrationBean;

import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import com.nexbank.security.CorrelationIdFilter;
import org.springframework.security.web.context.SecurityContextHolderFilter;

import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            LoginRateLimitFilter loginRateLimitFilter,
            CorrelationIdFilter correlationIdFilter
    ) throws Exception {

        http
                .cors(Customizer.withDefaults())
                .csrf(csrf -> csrf.disable())
                .headers(headers -> headers
                        .frameOptions(frame -> frame.deny())
                        .contentTypeOptions(Customizer.withDefaults())
                        .cacheControl(Customizer.withDefaults())
                )

                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/accounts/register",
                                "/api/accounts/login"
                        ).permitAll()
                        .requestMatchers("/actuator/health").permitAll()
                        .anyRequest().authenticated()
                )

                .exceptionHandling(exception -> exception

                        .authenticationEntryPoint((request, response, authException) -> {

                            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                            response.setContentType(MediaType.APPLICATION_JSON_VALUE);

                            String errorMessage;

                            if (authException.getMessage() != null &&
                                    authException.getMessage()
                                            .toLowerCase(java.util.Locale.ROOT)
                                            .contains("expired")) {

                                errorMessage = "Access token has expired. Please log in again.";

                            } else {

                                errorMessage = "Authentication is required or the JWT is invalid.";
                            }

                            String jsonResponse = """
            {
                "status": 401,
                "error": "Unauthorized",
                "message": "%s"
            }
            """.formatted(errorMessage);

                            response.getWriter().write(jsonResponse);
                        })

                        .accessDeniedHandler((request, response, accessDeniedException) -> {
                            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                            response.setContentType(MediaType.APPLICATION_JSON_VALUE);

                            response.getWriter().write(
                                    """
                                    {
                                        "status": 403,
                                        "error": "Forbidden",
                                        "message": "You do not have permission to access this resource"
                                    }
                                    """
                            );
                        })
                )

                .oauth2ResourceServer(oauth2 -> oauth2

                        .jwt(Customizer.withDefaults())

                        .authenticationEntryPoint((request, response, authException) -> {

                            String errorDetails = authException.getMessage();

                            if (authException instanceof OAuth2AuthenticationException oauth2Exception) {
                                errorDetails = oauth2Exception.getError().getDescription();
                            }

                            boolean tokenExpired = errorDetails != null &&
                                    errorDetails.toLowerCase(java.util.Locale.ROOT)
                                            .contains("expired");

                            String errorMessage = tokenExpired
                                    ? "Access token has expired. Please log in again."
                                    : "Authentication is required or the JWT is invalid.";

                            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                            response.setContentType(MediaType.APPLICATION_JSON_VALUE);

                            String jsonResponse = """
                    {
                        "status": 401,
                        "error": "Unauthorized",
                        "message": "%s"
                    }
                    """.formatted(errorMessage);

                            response.getWriter().write(jsonResponse);
                        })
                );

        // Correlation ID filter – executes before login rate limiting
        http.addFilterBefore(
                correlationIdFilter,
                SecurityContextHolderFilter.class
        );

        // Login rate limiting filter
        http.addFilterBefore(
                loginRateLimitFilter,
                UsernamePasswordAuthenticationFilter.class
        );

        return http.build();
    }

    @Bean
    public FilterRegistrationBean<LoginRateLimitFilter> loginRateLimitFilterRegistration(
            LoginRateLimitFilter filter) {

        FilterRegistrationBean<LoginRateLimitFilter> registration =
                new FilterRegistrationBean<>(filter);

        registration.setEnabled(false);

        return registration;
    }

    @Bean
    public FilterRegistrationBean<CorrelationIdFilter>
    correlationIdFilterRegistration(CorrelationIdFilter filter) {

        FilterRegistrationBean<CorrelationIdFilter> registration =
                new FilterRegistrationBean<>(filter);

        registration.setEnabled(false);

        return registration;
    }


    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOrigins(
                List.of("http://localhost:3000")
        );

        configuration.setAllowedMethods(
                List.of("GET", "POST", "PUT", "DELETE", "OPTIONS")
        );

        configuration.setAllowedHeaders(
                List.of("Authorization", "Content-Type", "Idempotency-Key")
        );

        configuration.setAllowCredentials(false);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        return source;
    }
}
