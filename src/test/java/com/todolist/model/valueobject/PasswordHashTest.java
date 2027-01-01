package com.todolist.model.valueobject;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordHashTest {

    @Test
    void shouldVerifyCorrectPassword() {
        PasswordHash hash = PasswordHash.create("password123");
        assertTrue(hash.matches("password123"));
    }

    @Test
    void shouldRejectIncorrectPassword() {
        PasswordHash hash = PasswordHash.create("password123");
        assertFalse(hash.matches("wrongpassword"));
    }

    @Test
    void shouldRejectShortPassword() {
        assertThrows(
                IllegalArgumentException.class,
                () -> PasswordHash.create("short")
        );
    }

    @Test
    void shouldNotExposePasswordHashInToString() {
        PasswordHash hash = PasswordHash.create("password123");
        assertEquals("[PROTECTED]", hash.toString());
    }
}
