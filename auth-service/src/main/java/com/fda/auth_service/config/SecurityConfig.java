package com.fda.auth_service.config;

import com.fda.auth_service.filter.JwtAuthFilter;
import com.fda.auth_service.service.CustomUserDetailsService;
import org.springframework.boot.autoconfigure.security.servlet.PathRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
    private final CustomUserDetailsService userDetailsService;
    private final JwtAuthFilter jwtAuthFilter;

    public SecurityConfig(CustomUserDetailsService userDetailsService, JwtAuthFilter jwtAuthFilter){
        this.userDetailsService = userDetailsService;
        this.jwtAuthFilter = jwtAuthFilter;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // Disable CSRF specifically for H2 Console requests using PathRequest.toH2Console()
                // This is crucial as H2 Console form submissions might otherwise be blocked
                .csrf(AbstractHttpConfigurer::disable) // Using PathRequest.toH2Console()
                .cors(cors -> cors.configurationSource(corsConfigurationSource())) // <-- ADD THIS LINE
                // Configure authorization rules for various endpoints
                .authorizeHttpRequests(authorize -> authorize
                        // Allow specific API endpoints and Swagger UI to be accessed without authentication
                        .requestMatchers("/api/auth/**", "/v3/api-docs/**", "/swagger-ui/**").permitAll()
                        // Explicitly permit all requests to the H2 console path using the dedicated PathRequest matcher
                        .requestMatchers(PathRequest.toH2Console()).permitAll() // Using PathRequest.toH2Console()
                        // Require 'ADMIN' role for POST requests to user API endpoints
                        .requestMatchers(HttpMethod.POST, "/api/users/**").hasRole("ADMIN")
                        // All other requests require the user to be authenticated
                        .anyRequest().authenticated())
                // Configure session management to be stateless, suitable for REST APIs with JWT
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // Register the custom authentication provider
                .authenticationProvider(authenticationProvider())
                // Add the JWT authentication filter before the standard UsernamePasswordAuthenticationFilter
                // This ensures JWT validation occurs early in the filter chain
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
                // Disable X-Frame-Options header to allow H2 console to display in an iframe
                // Spring Security enables this by default to prevent clickjacking
                .headers(headers -> headers
                        .frameOptions(frameOptions -> frameOptions
                                .disable())); // This allows the H2 console to load correctly

        return http.build();
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        // Allow requests from your front-end's origin. Replace "http://localhost:3000" with your actual front-end URL.
        configuration.setAllowedOrigins(Arrays.asList("http://localhost:8080"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("*")); // Allow all headers
        configuration.setAllowCredentials(true); // Important for cookies/authentication headers
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration); // Apply this CORS config to all paths
        return source;
    }
}
