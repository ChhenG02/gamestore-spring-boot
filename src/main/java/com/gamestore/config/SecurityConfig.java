
package com.gamestore.config;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.SecurityFilterChain;

import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;

@Configuration
public class SecurityConfig {

    // Password hashing
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Authentication manager
    @Bean
    public AuthenticationManager authenticationManager(
            UserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder
    ) {
        DaoAuthenticationProvider provider =
            new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);

        return new ProviderManager(provider);
    }

    // CORS configuration
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration = new CorsConfiguration();

        // Allowed frontend origins
        configuration.setAllowedOrigins(List.of(
            "http://localhost:4200"
        ));

        // Allowed HTTP methods
        configuration.setAllowedMethods(List.of(
            "GET",
            "POST",
            "PUT",
            "PATCH",
            "DELETE",
            "OPTIONS"
        ));

        // Allowed request headers
        configuration.setAllowedHeaders(List.of(
            "Authorization",
            "Content-Type",
            "Accept"
        ));

        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source =
            new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        return source;
    }

    // Spring Security configuration
    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http
    ) throws Exception {

        http
            // Enable CORS for Angular frontend
            .cors(Customizer.withDefaults())

            // Disable browser-based authentication mechanisms
            .csrf(csrf -> csrf.disable())
            .formLogin(form -> form.disable())
            .httpBasic(basic -> basic.disable())

            // Use stateless JWT authentication
            .sessionManagement(session ->
                session.sessionCreationPolicy(
                    SessionCreationPolicy.STATELESS
                )
            )

            // Authorization rules
        .authorizeHttpRequests(auth -> auth

            // Public login
            .requestMatchers(
                HttpMethod.POST,
                "/api/v1/auth/login"
            ).permitAll()

            // Public Actuator endpoints (development only)
            .requestMatchers(
                "/actuator/health",
                "/actuator/info",
                "/actuator/mappings"
            ).permitAll()

            // Categories: ADMIN & CASHIER can read, ADMIN only for writes
            .requestMatchers(
                HttpMethod.GET,
                "/api/v1/categories",
                "/api/v1/categories/**"
            ).hasAnyRole("ADMIN", "CASHIER")
            .requestMatchers(
                "/api/v1/categories",
                "/api/v1/categories/**"
            ).hasRole("ADMIN")

            // Products: ADMIN & CASHIER can read, ADMIN only for writes
            .requestMatchers(
                HttpMethod.GET,
                "/api/v1/products",
                "/api/v1/products/**"
            ).hasAnyRole("ADMIN", "CASHIER")
            .requestMatchers(
                "/api/v1/products",
                "/api/v1/products/**"
            ).hasRole("ADMIN")

            // Sales / POS: ADMIN & CASHIER
            .requestMatchers(
                "/api/v1/sales",
                "/api/v1/sales/**"
            ).hasAnyRole("ADMIN", "CASHIER")

            // Dashboard: ADMIN only
            .requestMatchers(
                "/api/v1/dashboard",
                "/api/v1/dashboard/**"
            ).hasRole("ADMIN")

            // Users: ADMIN only
            .requestMatchers(
                "/api/v1/users",
                "/api/v1/users/**"
            ).hasRole("ADMIN")


            // All other endpoints require authentication
            .anyRequest().authenticated()
        )

            // Handle authentication and authorization errors
            .exceptionHandling(exception -> exception

                // 401 - Missing, invalid or expired authentication
                .authenticationEntryPoint((request, response, authException) -> {
                    response.setStatus(HttpStatus.UNAUTHORIZED.value());
                    response.setContentType(MediaType.APPLICATION_JSON_VALUE);

                    response.getWriter().write("""
                        {
                            "status": 401,
                            "error": "UNAUTHORIZED",
                            "message": "Authentication required. Please log in."
                        }
                        """);
                })

                // 403 - Authenticated but insufficient permissions
                .accessDeniedHandler((request, response, accessDeniedException) -> {
                    response.setStatus(HttpStatus.FORBIDDEN.value());
                    response.setContentType(MediaType.APPLICATION_JSON_VALUE);

                    response.getWriter().write("""
                        {
                            "status": 403,
                            "error": "FORBIDDEN",
                            "message": "You do not have permission to perform this action."
                        }
                        """);
                })
            )

            // Enable JWT Bearer token authentication
            .oauth2ResourceServer(oauth2 -> oauth2
                .jwt(jwt -> jwt
                    .jwtAuthenticationConverter(jwtAuthenticationConverter())
                )
            );

            return http.build();
    }

    @Bean
    public Converter<Jwt, ? extends AbstractAuthenticationToken>
            jwtAuthenticationConverter() {

        JwtGrantedAuthoritiesConverter authoritiesConverter =
                new JwtGrantedAuthoritiesConverter();

        authoritiesConverter.setAuthoritiesClaimName("roles");
        authoritiesConverter.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter converter =
                new JwtAuthenticationConverter();

        converter.setJwtGrantedAuthoritiesConverter(authoritiesConverter);

        return converter;
    }
}
