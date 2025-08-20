package com.fda.auth_service.controller;

import com.fda.auth_service.dto.AuthResponse;
import com.fda.auth_service.dto.LoginRequest;
import com.fda.auth_service.dto.RegisterRequest;
import com.fda.auth_service.service.JwtService;
import com.fda.auth_service.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collection;
import java.util.Collections;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserService userService;

    public AuthController(AuthenticationManager authenticationManager, JwtService jwtService, UserService userService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody RegisterRequest request) {
        userService.register(request.getName(), request.getEmail(), request.getPassword(), Collections.singleton(request.getRole()));
        return ResponseEntity.ok("User registered successfully with role: " + request.getRole());
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {

        // 1. Create an unauthenticated token with raw credentials
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUserEmail(), request.getPassword())
        );
        //2. Set the authenticated user in the Security Context
        SecurityContextHolder.getContext().setAuthentication(authentication);

        // 2. After a successful authentication, the 'authentication' object will contain the principal and authorities.
        //    Get the user's email from the authenticated principal.
        String userEmail = authentication.getName();


        // 3. Get the authorities (roles) from the authenticated principal.
        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();

        // 4. Generate the JWT token with the authenticated user's details.
        //    The authorities must be converted to a Collection<String> to pass to the JWT service.
        Collection<String> roles = authorities.stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        String token = jwtService.generate(userEmail, roles);
        return ResponseEntity.ok().body(new AuthResponse(token));
    }
}
