package com.todolist.repository.inmemory;

import com.todolist.model.entity.User;
import com.todolist.model.valueobject.UserId;
import com.todolist.model.valueobject.Username;
import com.todolist.repository.interfaces.UserRepository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * In-memory implementation of UserRepository.
 */
public class InMemoryUserRepository implements UserRepository {

    private final Map<UserId, User> usersById = new HashMap<>();
    private final Map<String, UserId> userIdsByUsername = new HashMap<>();

    @Override
    public void save(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null.");
        }

        if (usersById.containsKey(user.getId())) {
            throw new IllegalArgumentException("User ID already exists.");
        }

        String username = user.getUsername().value();

        if (userIdsByUsername.containsKey(username)) {
            throw new IllegalArgumentException("Username already exists.");
        }

        usersById.put(user.getId(), user);
        userIdsByUsername.put(username, user.getId());
    }

    @Override
    public Optional<User> findByUsername(Username username) {
        if (username == null) {
            throw new IllegalArgumentException("Username cannot be null.");
        }

        UserId userId = userIdsByUsername.get(username.value());

        return userId == null
                ? Optional.empty()
                : Optional.ofNullable(usersById.get(userId));
    }

    @Override
    public Optional<User> findById(UserId userId) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null.");
        }

        return Optional.ofNullable(usersById.get(userId));
    }
}
