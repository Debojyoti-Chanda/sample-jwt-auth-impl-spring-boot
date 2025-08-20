package com.fda.auth_service.filter;

import com.fda.auth_service.service.CustomUserDetailsService;
import com.fda.auth_service.service.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {
    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;

    public JwtAuthFilter(JwtService jwtService, CustomUserDetailsService userDetailsService){
        this.jwtService= jwtService;
        this.userDetailsService= userDetailsService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        final String authHeader = request.getHeader("Authorization");
        final String jwt_token;
        final String userEmail;

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        jwt_token = authHeader.substring(7);
        userEmail = jwtService.parse(jwt_token).getBody().getSubject();

        if (userEmail != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            // CustomerUserDetailsService implements the UserDetailsService class , overiding the loadUserByUsername
            UserDetails userDetails = this.userDetailsService.loadUserByUsername(userEmail);
            System.out.println(userDetails);
            if (jwtService.isTokenValid(jwt_token, userDetails)) {
                System.out.println("token is valid");
                //Authentication Object
                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(
                                userDetails, null, userDetails.getAuthorities()
                        );
                // his adds additional web-specific details to the authentication token, such as the remote IP address,
                // which can be useful for logging or security analysis.
                authToken.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request)
                );
                // It sets the authentication token in Spring's SecurityContextHolder
                // Once set, Spring Security considers the user to be authenticated for the duration of this request,
                // allowing them access to protected endpoints and enabling the use of annotations like @PreAuthorize
                // to perform granular authorization checks.
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }
        filterChain.doFilter(request, response);
    }
}
