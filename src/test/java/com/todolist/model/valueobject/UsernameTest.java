package com.todolist.model.valueobject;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UsernameTest {

    @Test
    void shouldTrimWhitespace() {
        Username username = new Username("  aida  ");
        assertEquals("aida", username.value());
    }

    @Test
    void shouldRejectNullUsername() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Username(null)
        );
    }

    @Test
    void shouldRejectEmptyUsername() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Username("   ")
        );
    }
}
