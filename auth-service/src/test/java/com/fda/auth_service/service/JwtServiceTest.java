package com.fda.auth_service.service;

import com.fda.auth_service.utils.JwtUtils;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.security.Key;
import java.util.Arrays;
import java.util.Collection;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class) // Enable Mockito annotations and static mocking features
public class JwtServiceTest {
    // These values simulate the configuration properties injected via @Value
    private final String testSecret = "thisisasupersecretkeyforjwttestingthatisatleast256bitslong";
    private final String testIssuer = "test-issuer";
    private final long testExpiryMinutes = 60;

    // The actual Key object that JwtService should be initialized with and use
    private Key expectedKey;

    // The service instance to be tested
    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        // Initialize the expectedKey. This must match how JwtService initializes it.
        // We create it here to use it in verify statements.
        expectedKey = Keys.hmacShaKeyFor(testSecret.getBytes());

        // Manually instantiate JwtService, passing the simulated @Value properties.
        // We don't use @InjectMocks here because @Value injections are Spring-specific
        // and we're also dealing with static mocks which requires a manual setup.
        jwtService = new JwtService(testSecret, testIssuer, testExpiryMinutes);
    }
    //------------------------------------------------------------------------------------------------------------------

    // Test Case: Constructor Initialization

    @Test
    void constructor_InitializesKeyAndPropertiesCorrectly() {
        // Assert that the JwtService instance was created
        assertNotNull(jwtService, "JwtService should not be null after initialization.");

        // Additional checks can be performed if there were getters for issuer and expiryMinutes
        // For 'key', it's harder to assert direct equality of Key objects without exposing
        // JwtUtils' internal implementation. We will verify its usage in other tests.
    }

    //------------------------------------------------------------------------------------------------------------------
    // Test Case: Token Generation

    @Test
    void generate_DelegatesToJwtUtilsGenerateTokenWithCorrectParameters() {
        // Arrange
        String subject = "testuser@example.com";
        Collection<String> roles = Arrays.asList("ROLE_USER", "ROLE_CUSTOMER");
        String expectedToken = "mocked.generated.jwt.token";

        // Use Mockito's MockedStatic to mock static methods of JwtUtils
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            // Configure the mock behavior for JwtUtils.generateToken
            // - `any(Key.class)` is used because the exact Key instance might be difficult to match directly
            //   when it's generated dynamically within the service constructor.
            //   However, for verification, we can use the 'expectedKey'.
            mockedJwtUtils.when(() -> JwtUtils.generateToken(any(Key.class), eq(subject), eq(testIssuer), eq(testExpiryMinutes), eq(roles)))
                    .thenReturn(expectedToken);

            // Act
            String actualToken = jwtService.generate(subject, roles);

            // Assert
            // Verify that the JwtService's generate method returns the token provided by the mock
            assertEquals(expectedToken, actualToken, "The generated token should match the mocked one.");

            // Verify that JwtUtils.generateToken was called exactly once with the expected arguments.
            // Here, we can specifically assert that the 'expectedKey' (the one the service was initialized with)
            // was passed to the static method.
            mockedJwtUtils.verify(() -> JwtUtils.generateToken(expectedKey, subject, testIssuer, testExpiryMinutes, roles), times(1));
        }
    }

    //------------------------------------------------------------------------------------------------------------------

    // Test Case: Token Parsing

    @Test
    void parse_DelegatesToJwtUtilsParseTokenWithCorrectParameters() {
        // Arrange
        String tokenToParse = "some.valid.jwt.string";
        // Create a mock Jws<Claims> object to be returned by the mocked parseToken method
        Jws<Claims> expectedJws = mock(Jws.class);

        // Use Mockito's MockedStatic to mock static methods of JwtUtils
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            // Configure the mock behavior for JwtUtils.parseToken
            mockedJwtUtils.when(() -> JwtUtils.parseToken(any(Key.class), eq(tokenToParse)))
                    .thenReturn(expectedJws);

            // Act
            Jws<Claims> actualJws = jwtService.parse(tokenToParse);

            // Assert
            // Verify that the JwtService's parse method returns the Jws<Claims> object provided by the mock
            assertEquals(expectedJws, actualJws, "The parsed JWS should match the mocked one.");

            // Verify that JwtUtils.parseToken was called exactly once with the expected arguments.
            mockedJwtUtils.verify(() -> JwtUtils.parseToken(expectedKey, tokenToParse), times(1));
        }
    }
}
