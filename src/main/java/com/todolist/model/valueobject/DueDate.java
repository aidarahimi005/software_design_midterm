package com.todolist.model.valueobject;

import java.time.LocalDate;

public record DueDate(LocalDate value) {

    public DueDate {
        if (value == null) {
            throw new IllegalArgumentException("Due date cannot be null.");
        }
    }

    public static DueDate parse(String date) {
        if (date == null || date.isBlank()) {
            throw new IllegalArgumentException("Due date cannot be empty.");
        }

        try {
            return new DueDate(LocalDate.parse(date.trim()));
        } catch (java.time.format.DateTimeParseException exception) {
            throw new IllegalArgumentException(
                    "Invalid date. Use YYYY-MM-DD format."
            );
        }
    }

    public boolean isBefore(LocalDate date) {
        return value.isBefore(date);
    }

    public boolean isTodayOrFuture() {
        return !value.isBefore(LocalDate.now());
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
