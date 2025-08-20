### `User.java` and `Role.java` - User and Role Models

This section of the codebase defines the core data models for users and their roles within the application. These classes are essential for user management, authentication, and authorization.

#### `User.java`

The `User.java` file is an **entity class** that represents a user in the database. It is annotated with `@Entity` and `@Table` from the Jakarta Persistence API (JPA), which means it will be mapped to a database table named `users`.

**Key Features:**

-   **Primary Key**: The `id` field serves as the unique identifier for each user. The `@GeneratedValue(strategy = GenerationType.IDENTITY)` annotation ensures that the database automatically generates a unique ID for each new user.

-   **Unique Constraints**: The `@UniqueConstraint` on the `email` column ensures that no two users can have the same email address. This is a common and important practice for user accounts.

-   **Password Security**: The `passwordHash` field is used to store a **hashed** version of the user's password, not the plain text password. This is a critical security measure to protect user data.

-   **Roles and Permissions**: The `roles` field, a `Set<Role>`, manages the permissions for a user.

    -   `@ElementCollection` and `@CollectionTable` define a separate join table (`user_roles`) to store the association between users and their roles, which is a flexible way to handle multiple roles per user.

    -   `@Enumerated(EnumType.STRING)` ensures that the `Role` enum values (`CUSTOMER`, `ADMIN`, etc.) are stored as strings in the database, making the data more readable and maintainable.

-   **Account Status**: The `enabled` field is a boolean that indicates whether a user's account is active.

#### `Role.java`

This is a simple **enumeration (`enum`)** that defines the possible roles a user can have within the system. Using an `enum` provides a type-safe and readable way to manage user permissions.

**Roles defined:**

-   `CUSTOMER`

-   `RESTAURANT_OWNER`

-   `DELIVERY_PARTNER`

-   `ADMIN`

### `UserRepository.java` - Data Access Layer

This file defines the **repository**, which is a core component in a Spring application's data access layer. The `UserRepository` interface extends `JpaRepository`, a part of the Spring Data JPA framework. This allows the application to perform **database operations** on the `User` entity without having to write boilerplate code.

**Key Features:**

-   **Extension of `JpaRepository`**: By extending `JpaRepository<User, Long>`, `UserRepository` automatically inherits a wide range of standard CRUD (Create, Read, Update, Delete) methods. This includes methods like `save()`, `findById()`, `findAll()`, and `deleteById()`.

-   **Custom Queries**: Spring Data JPA's power lies in its ability to automatically generate SQL queries from **method names**.

    -   `Optional<User> findByEmail(String email)`: This method allows the application to query the database and retrieve a `User` entity by their email address. It returns an `Optional` to handle cases where no user is found, preventing `NullPointerException`s.

    -   `boolean existsByEmail(String email)`: This method checks if a user with a given email already exists in the database. This is particularly useful for user registration to prevent duplicate accounts.

-   **`@Repository` Annotation**: This annotation marks the interface as a repository, making it a Spring component. 
    Spring can then automatically find and manage this component as a **singleton bean**, allowing it to be injected 
    into other parts of the application (like a service layer) where it's needed for database operations.  

### `CustomUserDetailsService.java` - User Authentication Service

This file is a critical component for **user authentication** in a Spring Security application. It acts as a bridge between the application's user data and the Spring Security framework.

**Key Components and Their Roles:**

-   **`UserDetailsService`**: This is a core Spring Security interface. By implementing it, `CustomUserDetailsService` declares itself as the **service responsible for loading user-specific data** during the authentication process. When a user tries to log in, Spring Security's authentication provider calls the `loadUserByUsername` method on this service to retrieve the user's details.

-   **`loadUserByUsername(String email)`**: This is the only method required by the `UserDetailsService` interface. Its purpose is to **fetch a user's information** (username, password, roles, etc.) from a data source (in this case, the `UserRepository`). The method is passed the username (here, the user's email) entered during login.

    -   It retrieves the `User` entity from the `UserRepository`.

    -   If the user is not found, it throws a `UsernameNotFoundException`, which Spring Security catches to handle the failed login attempt.

-   **`UserDetails`**: This is another core interface in Spring Security. It represents the **authenticated user principal**---the "details" of the user. It is a container for essential user information that Spring Security needs to perform authentication and authorization checks. The `loadUserByUsername` method is required to return an object that implements this interface.

-   **`org.springframework.security.core.userdetails.User`**: This is a concrete, non-abstract implementation of the `UserDetails` interface provided by Spring Security. It's a convenient class to use for building the `UserDetails` object that is returned by `loadUserByUsername`.

    -   It's constructed with the user's username (`email`), their **hashed password** (`passwordHash`), and their **authorities**.

    -   It's used to tell Spring Security all it needs to know about the user, including their account status (e.g., whether the account is disabled).

-   **Authorities**: The `authorities` are a collection of `GrantedAuthority` objects that represent the **permissions** granted to the user.

    -   In this code, the user's `roles` (`CUSTOMER`, `ADMIN`, etc.) are mapped to Spring Security authorities by prefixing them with `"ROLE_"`. This is a standard convention used by Spring Security for role-based access control. For example, the `CUSTOMER` role becomes the `ROLE_CUSTOMER` authority.

    -   These authorities are used internally by Spring Security's authorization providers to determine if a user 
        has permission to access a specific resource or endpoint.  


### `JwtUtils.java` - JWT Utility Class

This file provides a set of **utility methods** for working with JSON Web Tokens (JWTs). JWTs are a standard for securely transmitting information between parties as a JSON object. This class simplifies the process of creating, signing, and parsing these tokens.

**Internal Workings and Usage**

-   **`getSigningKey(String secret)`**: This method generates a **cryptographic key** used for signing and verifying JWTs. It takes a secret string as input and converts it into a `java.security.Key` using a `HMAC-SHA256` algorithm. This key is crucial for ensuring the token's integrity; only a party with this key can sign or verify the token.

-   **`generateToken(Key key, String subject, String issuer, long expiryMinutes, Collection<String> roles)`**: This method is used to **create a new JWT**.

    -   **`subject`**: This typically represents the authenticated user's unique identifier (e.g., their email address).

    -   **`issuer`**: This identifies the application that issued the token.

    -   **`expiryMinutes`**: This sets the token's expiration time. Once expired, the token is no longer valid.

    -   **`roles`**: This adds a custom **claim** to the token, which includes the user's roles. This information can be used later by the application's authorization logic to determine what resources the user can access.

    -   The method uses `Jwts.builder()` to construct the token, sets its claims and expiration, signs it with the provided `key`, and finally calls `compact()` to serialize it into the final, compact string format.

-   **`parseToken(Key key, String token)`**: This method is used to **validate and extract the claims** from an incoming JWT.

    -   It takes the JWT string and the signing `key` as input.

    -   `Jwts.parserBuilder()` is used to build the parser. It uses the signing key to **verify the token's signature**. If the signature is invalid or the token has expired, this method will throw an exception, effectively rejecting the token.

    -   If the signature is valid, it returns a `Jws<Claims>` object, which contains the token's header, claims (the payload), and signature. You can then access the claims (like the subject and roles) to identify the user and their permissions.

**How They Are Connected**

These methods are meant to be used together within an authentication flow. When a user successfully logs in, the `generateToken` method is called to create a JWT. This token is then sent back to the client (e.g., a web browser or mobile app). For every subsequent request that requires authentication, the client sends this JWT back in the header. The application's server then uses the `parseToken` method to validate the token and extract the user's information and roles to authorize the request.


### `JwtService.java` - JWT Service Layer

This file defines a **service class** that encapsulates the logic for generating and validating JSON Web Tokens (JWTs). It acts as a dedicated component for all JWT-related operations, making the codebase cleaner and more maintainable.

* * * * *

### **Internal Workings and Usage**

-   **Dependency Injection**: The `JwtService` class is a `@Service` component, meaning Spring manages its lifecycle. It uses **constructor injection** to get configuration values like the JWT secret, issuer, and expiry time. The `@Value` annotation retrieves these values from a configuration file (like `application.properties` or `application.yml`). This externalization of secrets and settings is a standard security practice.

-   **JWT Key**: The `key` is initialized in the constructor by calling `JwtUtils.getSigningKey()`. This ensures the service has the necessary cryptographic key ready for all signing and parsing operations.

-   **`generate(String subject, Collection<String> roles)`**: This public method is a **wrapper around `JwtUtils.generateToken()`**. It takes a user's subject (typically email) and their roles, then uses the service's pre-configured key, issuer, and expiry time to generate a JWT. This method is called after a user successfully authenticates. The generated token is then returned to the client.

-   **`parse(String token)`**: This method is a **wrapper around `JwtUtils.parseToken()`**. It takes a JWT string and uses the service's key to parse and validate it. This is typically used to extract the user's details and claims from the token.

-   **`isTokenValid(String token, UserDetails userDetails)`**: This method provides a comprehensive check to validate a token. It does more than just verifying the signature and expiration (which `parseToken` already does).

    -   It calls `parse()` to validate the token's integrity and expiration.

    -   It then extracts the **subject** from the token's claims.

    -   It compares the token's subject with the `UserDetails.getUsername()`. This is a crucial step to ensure the token belongs to the **correct user**. For instance, if a token for "userA@example.com" is presented, this check prevents it from being used to access resources for "userB@example.com".

    -   It includes a `try-catch` block to handle `JwtException`, which can be thrown if the token is invalid (e.g., malformed, expired, or has a bad signature). This graceful error handling ensures the application doesn't crash on invalid tokens.

### `UserService.java` - User Management Service

This file defines a **service layer** dedicated to managing user-related business logic. It orchestrates interactions between the application's controller, repository, and other services to perform operations like user registration and retrieval.

* * * * *

### **Internal Workings and Usage**

-   **Dependency Injection**: The `UserService` class is a `@Service` component, making it a Spring bean. Its constructor uses dependency injection to automatically receive instances of `UserRepository` and `PasswordEncoder`. This ensures the service has access to the necessary tools for database operations and password hashing.

-   **`register(String name, String email, String rawPassword, Set<Role> roles)`**: This method handles the **user registration** process.

    -   **Pre-registration check**: It first calls `repo.existsByEmail(email)` to check if a user with the provided email already exists. If so, it throws an `IllegalArgumentException`, preventing duplicate accounts.

    -   **Password Hashing**: It uses the injected `PasswordEncoder` to **hash the raw password** before it's saved to the database. Storing a hashed password instead of plain text is a fundamental security practice.

    -   **User Creation and Saving**: It creates a new `User` object with the provided details and the hashed password. It then calls `repo.save(u)` to persist the new user to the database.

    -   **`@Transactional`**: The `@Transactional` annotation on this method ensures that all database operations within the method run as a single **atomic transaction**. This means if any part of the process fails (e.g., the save operation), the entire transaction is rolled back, and no changes are committed to the database.

-   **`loadByEmail(String email)`**: This method provides a simple way to **retrieve a user** from the database using their email. It directly calls `repo.findByEmail()`, leveraging the custom method defined in the `UserRepository`.

-   **`getAllUsers()`**: This method retrieves a list of all users from the database. It calls the `findAll()` method inherited from `JpaRepository`, which is a quick way to fetch all records of a specific entity.

### `JwtAuthFilter.java` - JWT Authentication Filter

This file defines a custom **filter** that intercepts incoming HTTP requests to validate and process JSON Web Tokens (JWTs). It is a key component in a token-based authentication system, working with Spring Security to authenticate users for each request.

* * * * *

### **Internal Flow and Component Usage**

The `JwtAuthFilter` extends `OncePerRequestFilter`, which ensures it's executed only once per request. Here is the internal flow:

1.  **Header Check**: The filter first checks for an `Authorization` header. If it's missing or doesn't start with `"Bearer "`, it assumes the request doesn't contain a JWT and allows it to proceed to the next filter in the chain.

2.  **Token Extraction**: If a `Bearer` token is present, the filter extracts the JWT string by removing the `"Bearer "` prefix.

3.  **Subject Extraction and User Retrieval**: It uses the injected `JwtService` to parse the token and extract the **subject**, which is the user's email address. It then uses the `CustomUserDetailsService` to load the user's details from the database using that email. This step confirms that the user identified by the token is a valid, registered user in the system. The output of `System.out.println(userDetails)` confirms this, showing the retrieved user's details, including their email and granted authorities.

4.  **Token Validation**: The filter calls `jwtService.isTokenValid()` to verify that the token is valid, checking its signature, expiration date, and ensuring the subject matches the retrieved user details.

5.  **Authentication Object Creation (`UsernamePasswordAuthenticationToken`)**: If the token is valid, the filter creates a **`UsernamePasswordAuthenticationToken`**. This is a specific type of `Authentication` object that Spring Security uses to represent a user's credentials and authorities. It contains the `UserDetails` object (the authenticated principal) and the user's authorities (roles). The password is set to `null` because the user is already authenticated by the JWT and not a password.

6.  **Context Population (`SecurityContextHolder`)**: The `SecurityContextHolder` is a core part of Spring Security. It holds the **security context** for the current execution thread. The filter sets the newly created `UsernamePasswordAuthenticationToken` into this context.

    -   **Per-Request Validity**: Yes, the `SecurityContextHolder` is **thread-local**, which means it's **valid for a single request**. The context is cleared after the request completes. This design is fundamental to Spring Security's state management, ensuring that a user's authentication details are isolated to their specific request and don't leak across other requests.

7.  **Filter Chain Progression**: Finally, the filter calls `filterChain.doFilter(request, response)`. This passes 
    the request to the next filter in the chain, or to the target endpoint's controller if this is the last filter. 
    Because the `SecurityContextHolder` is now populated, subsequent components (like `@PreAuthorize` annotations or 
    security checks) can retrieve the authenticated user's details and authorities.   


### `dto` Package - Data Transfer Objects (DTOs)

The `dto` (Data Transfer Object) package contains simple Java classes used to **transfer data** between different layers of the application, particularly between the client (e.g., a web browser or mobile app) and the server's REST controllers. They don't contain any business logic, only fields, getters, and setters. Using DTOs helps in:

-   **Decoupling**: Separating the data sent over the network from the internal domain models (`User`, `Role`). This prevents exposing sensitive internal data (like `passwordHash` or an internal `id`) to the client.

-   **Encapsulation**: Grouping related data that's needed for a specific operation (e.g., login or registration).

* * * * *

#### `LoginRequest.java`

This class is a DTO used to capture the **login credentials** sent by a client. It holds the user's `email` and `password` and is used as the payload for the login API endpoint.

* * * * *

#### `RegisterRequest.java`

This DTO is designed to hold the data required for **user registration**. It includes the user's `name`, `email`, `password`, and the `role` they are being registered as. A controller will receive this object, extract the data, and pass it to the `UserService` for processing.

* * * * *

#### `AuthResponse.java`

This simple DTO is used to send the **authentication response** back to the client after a successful login. It contains a single field, `token`, which holds the generated JWT. The client will store this token and use it for subsequent authenticated requests.

### `AuthController.java` - Authentication REST Controller

This file defines a **REST controller** that exposes endpoints for user registration and login. It acts as the public-facing API for authentication. It uses services to handle the core business logic and returns appropriate HTTP responses.

* * * * *

### **Internal Workings and Usage**

-   **`@RestController` and `@RequestMapping`**: These annotations mark the class as a REST controller and map all its endpoints to the `/api/auth` base path.

-   **`register(RegisterRequest request)`**:

    -   This `@PostMapping` endpoint handles user registration requests.

    -   It receives a `RegisterRequest` DTO in the request body.

    -   It delegates the actual registration logic (password hashing, saving to the database) to the `userService`.

    -   It returns a simple success message as a `ResponseEntity`.

-   **`login(LoginRequest request)`**:

    -   This `@PostMapping` endpoint handles user login requests.

    -   It receives a `LoginRequest` DTO containing the user's email and password.

    -   The core logic involves the `AuthenticationManager` and `JwtService`.

#### **AuthenticationManager**

The **`AuthenticationManager`** is a central component in Spring Security that orchestrates the **authentication process**. It's the entry point for authenticating a user.

-   **Internal Use**: When you call `authenticationManager.authenticate()`, the manager looks at the provided `Authentication` object (`UsernamePasswordAuthenticationToken` in this case) and delegates the authentication to a list of configured **Authentication Providers**.

-   In this application, the `DaoAuthenticationProvider` is likely being used. It will take the raw username and password, pass them to the `CustomUserDetailsService` to load the user, and then use the `PasswordEncoder` to compare the provided raw password with the stored hashed password.

-   If the passwords match, the provider returns a fully populated, **authenticated `Authentication` object**. If they don't, it throws an `AuthenticationException`.

#### **Comparison of Authentication Flows**

The login flow in `AuthController.java` and the token validation flow in `JwtAuthFilter.java` both interact with the `SecurityContextHolder`, but for fundamentally **different purposes**.

-   **`AuthController.java` (Login Flow)**:

    -   `authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, password))`

    -   This code is for **initial authentication with raw credentials**. It's used when a user first logs in with their username and password. The token passed to the `authenticate()` method contains the **raw password**. The `AuthenticationManager` is responsible for verifying these credentials against the database.

    -   `SecurityContextHolder.getContext().setAuthentication(authentication)`

    -   This step **manually sets the authenticated user** into the security context. This is necessary because Spring Security's default filters are bypassed when we manually authenticate via the controller. The security context is populated **after** successful authentication to allow subsequent processes (like JWT generation) to access the user's details and roles.

-   **`JwtAuthFilter.java` (Token Validation Flow)**:

    -   `UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());`

    -   This code is for **subsequent authentication via a token**. The user has **already been authenticated** once and has a valid JWT. The password field is set to `null` because there is no raw password to verify. The `JwtAuthFilter` has already validated the token and retrieved the user's details and authorities.

    -   `SecurityContextHolder.getContext().setAuthentication(authToken)`

    -   This step **populates the security context** for an incoming request that contains a valid JWT. This is crucial for **stateless authentication**, as it tells Spring Security that the user is authenticated for the current request without having to re-authenticate with credentials. The filter does the work, and this line ensures the rest of the application is aware of the authenticated user.

### DaoAuthenticationProvider: The Internal Authentication Workflow

The `DaoAuthenticationProvider` is a crucial component in Spring Security's authentication process. It acts as a bridge between the raw credentials provided by a user and the application's user data stored in the database.

Here's a breakdown of its internal workflow:

1.  **Receiving Credentials**: When the `AuthenticationManager` is called (e.g., in `AuthController` during a login request), it receives an `Authentication` object, which in this case is a **`UsernamePasswordAuthenticationToken`**. This token contains the user's raw `email` and `password`. The `AuthenticationManager` then passes this token to the `DaoAuthenticationProvider` as part of its authentication chain.

2.  **Loading User Details**: The `DaoAuthenticationProvider`'s first task is to retrieve the user's details from a data source. To do this, it calls the `loadUserByUsername()` method on the configured **`UserDetailsService`**. In this application, that's `CustomUserDetailsService`.

    -   The raw `userEmail` from the token is passed as the argument to `loadUserByUsername()`.

    -   The `CustomUserDetailsService` then uses the `UserRepository` to find the user in the database based on the provided email.

    -   It returns a **`UserDetails`** object, which contains the user's stored hashed password and a list of their roles/authorities. This object is what the `DaoAuthenticationProvider` needs to proceed.

3.  **Password Comparison**: Once the `UserDetails` object is successfully loaded, the `DaoAuthenticationProvider` performs the critical step of verifying the password. It uses the `PasswordEncoder` that has been configured for it.

    -   It calls `passwordEncoder.matches(rawPassword, storedHashedPassword)`.

    -   The `rawPassword` is taken directly from the original `UsernamePasswordAuthenticationToken`.

    -   The `storedHashedPassword` is retrieved from the `UserDetails` object returned by the `UserDetailsService`.

    -   The `matches()` method handles the hashing and comparison process. It applies the same hashing algorithm to the raw password and checks if the resulting hash matches the one stored in the database. This is a secure way to verify credentials without ever handling plain text passwords.

4.  **Creating the Authenticated Token**:

    -   If `passwordEncoder.matches()` returns `true`, the `DaoAuthenticationProvider` concludes that the authentication was successful.

    -   It then creates a new, **fully authenticated `UsernamePasswordAuthenticationToken`**. This new token is different from the initial one: the password field is now set to `null` to prevent the raw password from being carried forward, and the `authorities` field is populated with the roles from the `UserDetails` object.

    -   This authenticated token is returned to the `AuthenticationManager`, which then returns it to the calling controller.

5.  **Context Population**: Finally, the `AuthController` receives this authenticated token and sets it in the 
    `SecurityContextHolder`, completing the user's authentication for that request.  


### `@PreAuthorize` and Authorization

The `@PreAuthorize` annotation is a powerful feature in Spring Security that enables **method-level security**. It works by evaluating a Spring Expression Language (SpEL) expression before a method is executed. The expression determines whether the currently authenticated user has the necessary **authorities** (roles) to access the method.

* * * * *

### Internal Mechanism

When a request arrives at an endpoint with `@PreAuthorize`, Spring Security's **Authorization Manager** intercepts the call **before** the method body is executed. This manager checks the `SecurityContextHolder` to find the currently authenticated `Authentication` object. It then uses the authorities stored within this object to evaluate the SpEL expression in the `@PreAuthorize` annotation.

Here's a step-by-step breakdown:

1.  **Request Interception**: An HTTP request arrives at a method like `getAllUsers()`.

2.  **`SecurityContextHolder` Check**: Spring Security looks at the `SecurityContextHolder` to get the `Authentication` object that was previously populated by the `JwtAuthFilter`.

3.  **Authority Retrieval**: The `Authentication` object contains a list of `GrantedAuthority` objects, which represent the user's roles. For example, a user authenticated with a JWT would have authorities like `ROLE_ADMIN` or `ROLE_CUSTOMER`.

4.  **Expression Evaluation**: The `@PreAuthorize` annotation's expression, such as `hasRole('ADMIN')`, is evaluated against the retrieved authorities.

    -   The `hasRole()` method is a built-in SpEL function that checks if the `Authentication` object's authorities contain the specified role.

    -   The `hasRole()` method automatically prefixes the role with `ROLE_` when performing the check (e.g., `'ADMIN'` becomes `ROLE_ADMIN`), which is why the roles are prefixed this way in the `CustomUserDetailsService`.

    -   The `hasAnyRole()` method, as seen on the `reports()` endpoint, checks if the user has at least one of the listed roles.

5.  **Access Decision**:

    -   If the expression evaluates to `true`, the Authorization Manager allows the method to proceed.

    -   If it evaluates to `false`, access is denied, and Spring Security throws an `AccessDeniedException` to prevent the method from executing. This results in a `403 Forbidden` response being sent back to the client.

In summary, the `JwtAuthFilter` is responsible for **authentication** (verifying who the user is and setting their roles in the `SecurityContextHolder`), while `@PreAuthorize` handles **authorization** (deciding what the authenticated user is allowed to do based on those roles). This separation of concerns is a fundamental principle of Spring Security.


### `SecurityConfig.java` - Spring Security Configuration

This configuration class, annotated with `@Configuration` and `@EnableWebSecurity`, is the central hub for defining the application's security rules. It customizes the security filter chain to handle JWT-based authentication, H2 Console access, and CORS (Cross-Origin Resource Sharing).

* * * * *

### **Internal Workings and Usage**

-   **`filterChain(HttpSecurity http)`**: This method customizes the security filter chain.

    -   **CSRF**: `csrf(AbstractHttpConfigurer::disable)` is used to disable CSRF protection, which is safe for a stateless REST API that relies on JWTs.

    -   **CORS**: `cors(cors -> cors.configurationSource(corsConfigurationSource()))` enables CORS and configures it using a bean, allowing the API to accept requests from specified origins (e.g., a front-end application on `localhost:8080`).

    -   **Authorization**: The `authorizeHttpRequests` section defines the authorization rules.

        -   Public endpoints like `/api/auth/**`, Swagger UI paths, and the H2 Console are made accessible to everyone using `permitAll()`.

        -   Specific endpoints like `POST /api/users/**` are restricted to users with the `ADMIN` role.

        -   All other requests not explicitly mentioned must be authenticated.

    -   **Stateless Sessions**: `sessionManagement` is set to `STATELESS`, which is essential for JWT authentication. It ensures the server doesn't create or use HTTP sessions, making the API scalable and not reliant on session state.

    -   **Filter Ordering**: `addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)` places the custom `JwtAuthFilter` at the beginning of the authentication flow. This is crucial because it allows the application to authenticate requests using a JWT before Spring's default form-based authentication filter is invoked.

    -   **Headers**: `headers(headers -> headers.frameOptions(frameOptions -> frameOptions.disable()))` disables the `X-Frame-Options` header, which is required for the H2 Console to render correctly within an iframe.

* * * * *

### **AuthenticationManager vs. AuthenticationProvider**

-   **`AuthenticationManager`**: This is a high-level interface. Its primary role is to act as an orchestrator for the authentication process. When you call `authenticationManager.authenticate(authenticationToken)`, it doesn't perform the authentication itself. Instead, it delegates the request to a list of configured **`AuthenticationProvider`**s. It is the public-facing entry point for authenticating a user.

-   **`AuthenticationProvider`**: This is the component that actually performs the authentication logic. It knows how to authenticate a specific type of `Authentication` object. The `DaoAuthenticationProvider` is a common implementation that works with a `UserDetailsService` and a `PasswordEncoder`.

**Internal Workflow of `AuthenticationProvider`**

1.  The `AuthenticationManager` receives a request to authenticate a user.

2.  It iterates through its list of `AuthenticationProvider`s, asking each one if it supports the provided `Authentication` object type.

3.  When it finds a matching provider (in this case, `DaoAuthenticationProvider`), it hands over the `Authentication` object.

4.  The `DaoAuthenticationProvider` then takes the raw credentials (e.g., username and password) from the `Authentication` object.

5.  It calls the configured `CustomUserDetailsService.loadUserByUsername()` to fetch the user's details and **hashed password** from the database.

6.  It uses the configured `PasswordEncoder` to compare the raw password from the request with the stored hashed password.

7.  If the passwords match and the user details are valid, the provider creates a **fully authenticated `Authentication` object**, populated with the user's `UserDetails` and authorities, and returns it to the `AuthenticationManager`.

8.  The `AuthenticationManager` then returns this authenticated object to the calling code (e.g., the `AuthController`), confirming the user's identity.

In summary, the **`AuthenticationManager`** is the **"boss"** that manages the authentication process, while the **`AuthenticationProvider`** is the **"worker"** that knows how to perform the actual verification of credentials.



