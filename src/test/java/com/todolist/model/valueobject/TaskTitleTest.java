package com.todolist.model.valueobject;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TaskTitleTest {

    @Test
    void shouldTrimWhitespace() {
        assertEquals("Study", new TaskTitle("  Study  ").value());
    }

    @Test
    void shouldAcceptMinimumLength() {
        assertEquals("A", new TaskTitle("A").value());
    }

    @Test
    void shouldAcceptMaximumLength() {
        assertEquals(80, new TaskTitle("A".repeat(80)).value().length());
    }

    @Test
    void shouldRejectEmptyTitle() {
        assertThrows(IllegalArgumentException.class, () -> new TaskTitle("  "));
    }

    @Test
    void shouldRejectTitleLongerThan80Characters() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new TaskTitle("A".repeat(81))
        );
    }
}
