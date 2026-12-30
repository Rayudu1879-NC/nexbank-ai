
package com.nexbank.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class MonitoringSecurityConfig {

    @Bean
    public UserDetailsService monitoringUserDetailsService(
            PasswordEncoder passwordEncoder,
            @Value("${app.monitoring.username}") String username,
            @Value("${app.monitoring.password}") String password) {

        return new InMemoryUserDetailsManager(
                User.withUsername(username)
                        .password(passwordEncoder.encode(password))
                        .roles("PROMETHEUS")
                        .build()
        );
    }

    @Bean
    @Order(1)
    public SecurityFilterChain monitoringSecurityFilterChain(
            HttpSecurity http) throws Exception {

        http
                .securityMatcher("/actuator/prometheus")
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                org.springframework.security.config.http.SessionCreationPolicy.STATELESS
                        )
                )
                .authorizeHttpRequests(auth ->
                        auth.anyRequest().hasRole("PROMETHEUS")
                )
                .httpBasic(Customizer.withDefaults());

        return http.build();
    }
}
