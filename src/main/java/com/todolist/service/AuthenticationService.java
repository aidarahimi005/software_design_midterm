package com.todolist.service;

import com.todolist.model.entity.User;
import com.todolist.model.valueobject.PasswordHash;
import com.todolist.model.valueobject.UserId;
import com.todolist.model.valueobject.Username;
import com.todolist.storage.InMemoryStore;

import java.util.Optional;

public class AuthenticationService {

    private final InMemoryStore store;
    private User currentUser;

    public AuthenticationService(InMemoryStore store) {
        if (store == null) {
            throw new IllegalArgumentException("Store cannot be null.");
        }

        this.store = store;
    }

    public User register(String username, String password) {
        Username validatedUsername = new Username(username);
        PasswordHash passwordHash = PasswordHash.create(password);

        if (store.findUserByUsername(validatedUsername).isPresent()) {
            throw new IllegalArgumentException("Username already exists.");
        }

        User user = new User(
                UserId.generate(),
                validatedUsername,
                passwordHash
        );

        store.saveUser(user);

        return user;
    }

    public Optional<User> login(String username, String password) {
        if (username == null || username.isBlank() || password == null) {
            return Optional.empty();
        }

        Username validatedUsername;

        try {
            validatedUsername = new Username(username);
        } catch (IllegalArgumentException exception) {
            return Optional.empty();
        }

        Optional<User> user =
                store.findUserByUsername(validatedUsername);

        if (user.isEmpty() || !user.get().verifyPassword(password)) {
            return Optional.empty();
        }

        currentUser = user.get();

        return Optional.of(currentUser);
    }

    public void logout() {
        currentUser = null;
    }

    public Optional<User> getCurrentUser() {
        return Optional.ofNullable(currentUser);
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }
}
