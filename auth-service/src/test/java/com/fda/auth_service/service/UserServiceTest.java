package com.fda.auth_service.service;

import com.fda.auth_service.model.Role;
import com.fda.auth_service.model.User;
import com.fda.auth_service.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {
    @Mock // Mocks the UserRepository dependency
    private UserRepository userRepository;
    @Mock // Mocks the PasswordEncoder dependency
    private PasswordEncoder passwordEncoder;
    @InjectMocks // Injects the mocked dependencies into UserService
    private UserService userService;

    private String testName = "John Doe";
    private String testEmail = "john.doe@example.com";
    private String testRawPassword = "password123";
    private String testHashedPassword = "hashedPassword123";
    private Set<Role> testRoles;
    private User testUser;

    @BeforeEach
    void setUp() {
        // Initialize common test data before each test method runs
        testRoles = new HashSet<>();
        testRoles.add(Role.CUSTOMER);
        testRoles.add(Role.RESTAURANT_OWNER);

        testUser = new User(testName, testEmail, testHashedPassword, testRoles);
        testUser.setId(1L); // Simulate a saved user with an ID
    }
    //-----------------------------------------------------------------------------------------------

    // Test Cases for `register` Method

    @Test
    void register_NewUser_ReturnsSavedUser() {
        // Arrange
        // Simulate that the email does not exist yet
        when(userRepository.existsByEmail(testEmail)).thenReturn(false);
        // Simulate password encoding
        when(passwordEncoder.encode(testRawPassword)).thenReturn(testHashedPassword);
        // Simulate saving the user, returning the user with an ID
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        // Act
        User registeredUser = userService.register(testName, testEmail, testRawPassword, testRoles);

        // Assert
        // Verify that the returned user is not null and has an ID (meaning it was saved)
        assertNotNull(registeredUser);
        assertEquals(testEmail, registeredUser.getEmail());
        assertEquals(testHashedPassword, registeredUser.getPasswordHash());
        assertEquals(testRoles, registeredUser.getRoles());
        assertEquals(testUser.getId(), registeredUser.getId()); // Check if ID is set

        // Verify that methods were called as expected
        verify(userRepository, times(1)).existsByEmail(testEmail);
        verify(passwordEncoder, times(1)).encode(testRawPassword);
        // We use `any(User.class)` because the exact User object created internally is hard to match
        verify(userRepository, times(1)).save(any(User.class));
    }
//------------------------------------------------------------------------------------------------------------------

    @Test
    void register_ExistingEmail_ThrowsIllegalArgumentException() {
        // Arrange
        // Simulate that the email already exists
        when(userRepository.existsByEmail(testEmail)).thenReturn(true);

        // Act & Assert
        // Expect an IllegalArgumentException to be thrown
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> {
            userService.register(testName, testEmail, testRawPassword, testRoles);
        });

        // Verify the exception message
        assertEquals("Email already registered", thrown.getMessage());

        // Verify that `existsByEmail` was called, but `encode` and `save` were NOT
        verify(userRepository, times(1)).existsByEmail(testEmail);
        verify(passwordEncoder, never()).encode(anyString());
        verify(userRepository, never()).save(any(User.class));
    }

    //------------------------------------------------------------------------------------------------------------------

    // Test Cases for `loadByEmail` Method

    @Test
    void loadByEmail_UserFound_ReturnsOptionalOfUser() {
        // Arrange
        // Simulate that `findByEmail` returns an Optional containing the testUser
        when(userRepository.findByEmail(testEmail)).thenReturn(Optional.of(testUser));

        // Act
        Optional<User> foundUser = userService.loadByEmail(testEmail);

        // Assert
        // Verify that an Optional containing the user is returned
        assertTrue(foundUser.isPresent());
        assertEquals(testUser, foundUser.get());

        // Verify that `findByEmail` was called
        verify(userRepository, times(1)).findByEmail(testEmail);
    }

    //------------------------------------------------------------------------------------------------------------------

    @Test
    void loadByEmail_UserNotFound_ReturnsEmptyOptional() {
        // Arrange
        // Simulate that `findByEmail` returns an empty Optional
        when(userRepository.findByEmail(testEmail)).thenReturn(Optional.empty());

        // Act
        Optional<User> foundUser = userService.loadByEmail(testEmail);

        // Assert
        // Verify that an empty Optional is returned
        assertFalse(foundUser.isPresent());

        // Verify that `findByEmail` was called
        verify(userRepository, times(1)).findByEmail(testEmail);
    }
}
