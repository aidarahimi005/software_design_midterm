package com.todolist.model.valueobject;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class DueDateTest {

    @Test
    void shouldParseValidDate() {
        DueDate date = DueDate.parse("2030-05-20");
        assertEquals(LocalDate.of(2030, 5, 20), date.value());
    }

    @Test
    void shouldRejectInvalidDate() {
        assertThrows(
                IllegalArgumentException.class,
                () -> DueDate.parse("2030-02-30")
        );
    }

    @Test
    void shouldRejectWrongDateFormat() {
        assertThrows(
                IllegalArgumentException.class,
                () -> DueDate.parse("20/05/2030")
        );
    }

    @Test
    void shouldRejectNullDate() {
        assertThrows(
                IllegalArgumentException.class,
                () -> DueDate.parse(null)
        );
    }

    @Test
    void todayShouldBeValid() {
        DueDate today = new DueDate(LocalDate.now());
        assertTrue(today.isTodayOrFuture());
    }

    @Test
    void yesterdayShouldNotBeTodayOrFuture() {
        DueDate yesterday = new DueDate(LocalDate.now().minusDays(1));
        assertFalse(yesterday.isTodayOrFuture());
    }
}
