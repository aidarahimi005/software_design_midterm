package com.todolist.storage;

import com.todolist.model.entity.User;
import com.todolist.model.valueobject.UserId;
import com.todolist.model.valueobject.Username;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class InMemoryStore {

    private final Map<UserId, User> usersById;
    private final Map<String, UserId> userIdsByUsername;

    public InMemoryStore() {
        this.usersById = new HashMap<>();
        this.userIdsByUsername = new HashMap<>();
    }

    public void saveUser(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null.");
        }

        String username = user.getUsername().value();

        if (userIdsByUsername.containsKey(username)) {
            throw new IllegalArgumentException("Username already exists.");
        }

        usersById.put(user.getId(), user);
        userIdsByUsername.put(username, user.getId());
    }

    public Optional<User> findUserByUsername(Username username) {
        if (username == null) {
            return Optional.empty();
        }

        UserId userId = userIdsByUsername.get(username.value());

        if (userId == null) {
            return Optional.empty();
        }

        return Optional.ofNullable(usersById.get(userId));
    }

    public Optional<User> findUserById(UserId userId) {
        if (userId == null) {
            return Optional.empty();
        }

        return Optional.ofNullable(usersById.get(userId));
    }

    public Collection<User> getAllUsers() {
        return java.util.Collections.unmodifiableCollection(
                usersById.values()
        );
    }
}
