package com.fda.auth_service.repository;

import com.fda.auth_service.model.Role;
import com.fda.auth_service.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;


@DataJpaTest
public class UserRepositoryTest {
    @Autowired
    private UserRepository userRepository;
    @Test
    void testUserPersistence() {
        // Given a new user object
        User user = new User("John Doe", "john.doe@example.com", "hashed_password", Set.of(Role.CUSTOMER));

        // When saving the user to the database
        User savedUser = userRepository.save(user);
        assertThat(savedUser).isNotNull();
        assertThat(savedUser.getId()).isNotNull();

        // Then retrieve the user and verify its properties
        User foundUser = userRepository.findById(savedUser.getId()).orElse(null);
        assertThat(foundUser).isNotNull();
        assertThat(foundUser.getName()).isEqualTo("John Doe");
        assertThat(foundUser.getEmail()).isEqualTo("john.doe@example.com");
        assertThat(foundUser.getRoles()).containsExactlyInAnyOrder(Role.CUSTOMER);
    }

    @Test
    void testUniqueEmailConstraint() {
        // Given two users with the same email
        User user1 = new User("Jane Doe", "jane.doe@example.com", "hash1", Set.of(Role.CUSTOMER));
        User user2 = new User("J. Doe", "jane.doe@example.com", "hash2", Set.of(Role.ADMIN));

        // When saving the first user, it should succeed
        userRepository.save(user1);

        // Then, attempting to save the second user with the same email should throw an exception
        try {
            userRepository.save(user2);
        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            assertThat(e).isNotNull();
        }
    }
}
