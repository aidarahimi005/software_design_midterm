package com.todolist.model.valueobject;

import java.util.UUID;

public record TaskId(UUID value) {

    public TaskId {
        if (value == null) {
            throw new IllegalArgumentException("Task ID cannot be null.");
        }
    }

    public static TaskId generate() {
        return new TaskId(UUID.randomUUID());
    }
}
