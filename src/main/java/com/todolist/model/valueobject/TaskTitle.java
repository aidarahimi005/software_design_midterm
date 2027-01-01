package com.todolist.model.valueobject;

public record TaskTitle(String value) {

    public TaskTitle {
        if (value == null) {
            throw new IllegalArgumentException("Task title cannot be null.");
        }

        value = value.trim();

        if (value.isEmpty() || value.length() > 80) {
            throw new IllegalArgumentException(
                    "Task title must contain between 1 and 80 characters."
            );
        }
    }

    @Override
    public String toString() {
        return value;
    }
}
