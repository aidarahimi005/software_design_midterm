package com.todolist.repository.interfaces;

import com.todolist.model.entity.User;
import com.todolist.model.valueobject.UserId;
import com.todolist.model.valueobject.Username;

import java.util.Optional;

/**
 * Persistence contract for User entities.
 *
 * Contract:
 * - save stores a new user.
 * - Duplicate IDs or usernames are rejected.
 * - find methods return Optional.empty() when no matching user exists.
 * - RepositoryException represents a data-access failure.
 */
public interface UserRepository {

    void save(User user);

    Optional<User> findByUsername(Username username);

    Optional<User> findById(UserId userId);
}
