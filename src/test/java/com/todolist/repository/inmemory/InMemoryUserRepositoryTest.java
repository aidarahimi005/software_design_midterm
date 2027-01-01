package com.todolist.repository.inmemory;

import com.todolist.model.entity.User;
import com.todolist.model.valueobject.PasswordHash;
import com.todolist.model.valueobject.UserId;
import com.todolist.model.valueobject.Username;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryUserRepositoryTest {

    private final InMemoryUserRepository repository =
            new InMemoryUserRepository();

    private User createUser(String username) {
        return new User(
                UserId.generate(),
                new Username(username),
                PasswordHash.create("password123")
        );
    }

    @Test
    void shouldSaveAndFindUserByUsername() {
        User user = createUser("aida");

        repository.save(user);

        assertTrue(repository.findByUsername(
                new Username("aida")
        ).isPresent());

        assertEquals(
                user,
                repository.findByUsername(new Username("aida")).orElseThrow()
        );
    }

    @Test
    void shouldFindUserById() {
        User user = createUser("aida");

        repository.save(user);

        assertEquals(
                user,
                repository.findById(user.getId()).orElseThrow()
        );
    }

    @Test
    void shouldReturnEmptyWhenUsernameDoesNotExist() {
        assertTrue(repository.findByUsername(
                new Username("unknown")
        ).isEmpty());
    }

    @Test
    void shouldReturnEmptyWhenUserIdDoesNotExist() {
        assertTrue(repository.findById(UserId.generate()).isEmpty());
    }

    @Test
    void shouldRejectDuplicateUsername() {
        repository.save(createUser("aida"));

        assertThrows(
                IllegalArgumentException.class,
                () -> repository.save(createUser("aida"))
        );
    }

    @Test
    void shouldRejectDuplicateUserId() {
        User first = createUser("aida");

        User second = new User(
                first.getId(),
                new Username("another"),
                PasswordHash.create("password456")
        );

        repository.save(first);

        assertThrows(
                IllegalArgumentException.class,
                () -> repository.save(second)
        );
    }

    @Test
    void shouldRejectNullUser() {
        assertThrows(
                IllegalArgumentException.class,
                () -> repository.save(null)
        );
    }

    @Test
    void shouldRejectNullUsername() {
        assertThrows(
                IllegalArgumentException.class,
                () -> repository.findByUsername(null)
        );
    }

    @Test
    void shouldRejectNullUserId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> repository.findById(null)
        );
    }
}
