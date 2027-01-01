package com.todolist.model.valueobject;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ListNameTest {

    @Test
    void shouldTrimWhitespace() {
        assertEquals("Work", new ListName("  Work  ").value());
    }

    @Test
    void shouldAcceptMinimumLength() {
        assertEquals("A", new ListName("A").value());
    }

    @Test
    void shouldAcceptMaximumLength() {
        assertEquals(40, new ListName("A".repeat(40)).value().length());
    }

    @Test
    void shouldRejectEmptyName() {
        assertThrows(IllegalArgumentException.class, () -> new ListName("  "));
    }

    @Test
    void shouldRejectNameLongerThan40Characters() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new ListName("A".repeat(41))
        );
    }
}
