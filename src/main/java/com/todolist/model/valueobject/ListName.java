package com.todolist.model.valueobject;

public record ListName(String value) {

    public ListName {
        if (value == null) {
            throw new IllegalArgumentException("List name cannot be null.");
        }

        value = value.trim();

        if (value.isEmpty() || value.length() > 40) {
            throw new IllegalArgumentException(
                    "List name must contain between 1 and 40 characters."
            );
        }
    }

    @Override
    public String toString() {
        return value;
    }
}
