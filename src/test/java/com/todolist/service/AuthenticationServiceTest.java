package com.todolist.service;

import com.todolist.model.entity.User;
import com.todolist.model.valueobject.Username;
import com.todolist.repository.inmemory.InMemoryUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class AuthenticationServiceTest {

    private InMemoryUserRepository userRepository;
    private AuthenticationService service;

    @BeforeEach
    void setUp() {
        userRepository = new InMemoryUserRepository();
        service = new AuthenticationService(userRepository);
    }

    @Test
    void shouldRegisterUser() {
        User user = service.register("alice", "password123");

        assertNotNull(user);
        assertEquals("alice", user.getUsername().value());
        assertTrue(user.verifyPassword("password123"));

        assertTrue(
                userRepository.findById(user.getId()).isPresent()
        );
    }

    @Test
    void shouldTrimUsernameDuringRegistration() {
        User user = service.register("  alice  ", "password123");

        assertEquals("alice", user.getUsername().value());
    }

    @Test
    void shouldRejectDuplicateUsername() {
        service.register("alice", "password123");

        assertThrows(
                IllegalArgumentException.class,
                () -> service.register("  alice  ", "anotherPassword")
        );

        assertTrue(
                userRepository.findByUsername(new Username("alice")).isPresent()
        );
    }

    @Test
    void shouldLoginWithCorrectCredentials() {
        User registered = service.register("alice", "password123");

        Optional<User> result = service.login("alice", "password123");

        assertTrue(result.isPresent());
        assertEquals(registered.getId(), result.get().getId());
        assertTrue(service.isLoggedIn());
    }

    @Test
    void shouldLoginWithTrimmedUsername() {
        service.register("alice", "password123");

        Optional<User> result = service.login("  alice  ", "password123");

        assertTrue(result.isPresent());
    }

    @Test
    void shouldRejectIncorrectPassword() {
        service.register("alice", "password123");

        Optional<User> result = service.login("alice", "wrongPassword");

        assertTrue(result.isEmpty());
        assertFalse(service.isLoggedIn());
    }

    @Test
    void shouldRejectUnknownUsername() {
        Optional<User> result = service.login("unknown", "password123");

        assertTrue(result.isEmpty());
        assertFalse(service.isLoggedIn());
    }

    @Test
    void shouldLogoutUser() {
        service.register("alice", "password123");
        service.login("alice", "password123");

        service.logout();

        assertFalse(service.isLoggedIn());
        assertTrue(service.getCurrentUser().isEmpty());
    }

    @Test
    void shouldStartWithNoAuthenticatedUser() {
        assertFalse(service.isLoggedIn());
        assertTrue(service.getCurrentUser().isEmpty());
    }
}
