package com.fda.auth_service.service;

import com.fda.auth_service.utils.JwtUtils;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;

import io.jsonwebtoken.JwtException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.security.Key;

import java.util.Collection;

@Service
public class JwtService {
    private final Key key;
    private final String issuer;
    private final long expiryMinutes;

    public JwtService(@Value("${jwt.secret}") String secret,
                      @Value("${jwt.issuer}") String issuer,
                      @Value("${jwt.expiryMinutes}") long expiryMinutes){
        this.key = JwtUtils.getSigningKey(secret);
        this.issuer = issuer;
        this.expiryMinutes = expiryMinutes;
    }

    public String generate(String subject, Collection<String> roles){
        return JwtUtils.generateToken(key, subject, issuer, expiryMinutes, roles);
    }

    public Jws<Claims> parse(String token){
        return JwtUtils.parseToken(key, token);
    }

    public boolean isTokenValid(String token, UserDetails userDetails) {
        try{
            Jws<Claims> claimsJws = JwtUtils.parseToken(key,token);
            // Get the subject (username/email) from the token's claims
            String tokenSubject = claimsJws.getBody().getSubject();

            // Check if the token's subject matches the UserDetails' username
            // (assuming UserDetails.getUsername() returns the email in your case)
            boolean subjectMatches = tokenSubject.equals(userDetails.getUsername());

            // Check if the token is not expired (parse already does this, but double-check for clarity)
            // The Jws object itself implies valid if no exception was thrown during parse.
            // You can add an explicit check here if needed, but 'parse' handles it implicitly.
            boolean tokenNotExpired = claimsJws.getBody().getExpiration().after(new java.util.Date());

            return subjectMatches && tokenNotExpired;

        }catch (JwtException e){
            System.out.println("JWT Validation Error: " + e.getMessage()); // Log the error for debugging
            return false;
        }
    }
}

