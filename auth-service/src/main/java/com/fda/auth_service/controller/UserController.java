package com.fda.auth_service.controller;

import com.fda.auth_service.model.User;
import com.fda.auth_service.service.UserService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // Accessible by ADMIN only
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }

    // Accessible by RESTAURANT_OWNER only
    @GetMapping("/restaurant")
    @PreAuthorize("hasRole('RESTAURANT_OWNER')")
    public String restaurantDashboard() {
        return "Welcome to the Restaurant Owner Dashboard!";
    }

    // Accessible by DELIVERY_PARTNER only
    @GetMapping("/delivery")
    @PreAuthorize("hasRole('DELIVERY_PARTNER')")
    public String deliveryDashboard() {
        return "Welcome to the Delivery Partner Dashboard!";
    }

    // Accessible by CUSTOMER only
    @GetMapping("/customer")
    @PreAuthorize("hasRole('CUSTOMER')")
    public String customerDashboard() {
        System.out.println("Reached controller");
        return "Welcome to the Customer Dashboard!";
    }

    // Accessible by ADMIN + RESTAURANT_OWNER
    @GetMapping("/reports")
    @PreAuthorize("hasAnyRole('ADMIN','RESTAURANT_OWNER')")
    public String reports() {
        return "Reports section for Admin & Restaurant Owner";
    }
}
