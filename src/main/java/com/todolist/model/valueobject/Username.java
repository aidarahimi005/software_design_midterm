package com.todolist.model.valueobject;

public record Username(String value) {

    public Username {
        if (value == null) {
            throw new IllegalArgumentException("Username cannot be null.");
        }

        value = value.trim();

        if (value.isEmpty()) {
            throw new IllegalArgumentException("Username cannot be empty.");
        }
    }

    @Override
    public String toString() {
        return value;
    }
}
