package com.fda.auth_service.config;

import com.fda.auth_service.model.Role;
import com.fda.auth_service.model.User;
import com.fda.auth_service.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Collections;

@Component
@Profile("dev") // Run only in dev profile
public class DataInitializer implements CommandLineRunner {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            User admin = new User("admin","@gmail.com",passwordEncoder.encode("admin123"), Collections.singleton(Role.ADMIN));
            User customer = new User("customer", "customer@gmail.com",passwordEncoder.encode("password"), Collections.singleton(Role.CUSTOMER));

            userRepository.save(admin);
            userRepository.save(customer);

            System.out.println("✅ Initial Users Created: admin, customer");
        }
    }
}
