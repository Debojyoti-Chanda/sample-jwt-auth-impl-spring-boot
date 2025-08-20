package com.fda.auth_service.service;

import com.fda.auth_service.model.User;
import com.fda.auth_service.repository.UserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomUserDetailsService implements UserDetailsService {
    // implements UserDetailsService - By implementing this interface, you're telling Spring Security that this class
    // will be responsible for loading user-specific data. Spring Security's authentication provider will automatically
    // call the loadUserByUsername method when a user attempts to log in.

    private final UserRepository repo;

    public CustomUserDetailsService(UserRepository repo){
        this.repo = repo;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User u = repo.findByEmail(email).orElseThrow(() -> new UsernameNotFoundException("Not found"));
        List<SimpleGrantedAuthority> authorities = u.getRoles().stream()
                .map(r -> "ROLE_" + r.name())
                .map(SimpleGrantedAuthority::new)
                .toList();
        return org.springframework.security.core.userdetails.User
                .withUsername(u.getEmail())
                .password(u.getPasswordHash())
                .authorities(authorities)
                .disabled(!u.isEnabled())
                .build();
    }
}
