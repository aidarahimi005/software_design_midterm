package com.todolist.model.valueobject;

import java.util.UUID;

public record ListId(UUID value) {

    public ListId {
        if (value == null) {
            throw new IllegalArgumentException("List ID cannot be null.");
        }
    }

    public static ListId generate() {
        return new ListId(UUID.randomUUID());
    }
}
