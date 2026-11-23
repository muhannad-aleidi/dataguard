package com.muhannad.dataguard.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Role-based access control:
 * <ul>
 *   <li>VIEWER  - read the catalog and quality reports</li>
 *   <li>STEWARD - everything a viewer can do, plus register/update datasets and run assessments</li>
 *   <li>ADMIN   - everything, plus delete datasets and read the audit log</li>
 * </ul>
 */
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable()) // stateless API using HTTP Basic, no browser sessions
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()
                        .requestMatchers("/api/audit-logs/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/**").hasAnyRole("STEWARD", "ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/**").hasAnyRole("STEWARD", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/**").hasAnyRole("VIEWER", "STEWARD", "ADMIN")
                        .anyRequest().authenticated())
                .httpBasic(Customizer.withDefaults());
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Demo users loaded from configuration. Passwords are hashed with BCrypt at startup.
     * In production this would be replaced by a database-backed user store or SSO.
     */
    @Bean
    public UserDetailsService users(PasswordEncoder encoder,
                                    @Value("${dataguard.users.admin-password}") String adminPassword,
                                    @Value("${dataguard.users.steward-password}") String stewardPassword,
                                    @Value("${dataguard.users.viewer-password}") String viewerPassword) {
        return new InMemoryUserDetailsManager(
                User.withUsername("admin").password(encoder.encode(adminPassword)).roles("ADMIN").build(),
                User.withUsername("steward").password(encoder.encode(stewardPassword)).roles("STEWARD").build(),
                User.withUsername("viewer").password(encoder.encode(viewerPassword)).roles("VIEWER").build()
        );
    }
}
