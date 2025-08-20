package com.fda.auth_service.service;

import com.fda.auth_service.model.Role;
import com.fda.auth_service.model.User;
import com.fda.auth_service.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class UserService {
    private final UserRepository repo;
    private final PasswordEncoder encoder;

    public UserService(UserRepository repo, PasswordEncoder encoder){
        this.repo = repo; this.encoder = encoder;
    }

    @Transactional
    public User register(String name, String email, String rawPassword, Set<Role> roles){
        if (repo.existsByEmail(email)) throw new IllegalArgumentException("Email already registered");
        String hash = encoder.encode(rawPassword);
        User u = new User(name, email, hash, roles);
        return repo.save(u);
    }

    public Optional<User> loadByEmail(String email){
        return repo.findByEmail(email);
    }

    public List<User> getAllUsers(){
        return repo.findAll();
    }
}
