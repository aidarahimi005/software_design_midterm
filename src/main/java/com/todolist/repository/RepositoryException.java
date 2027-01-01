package com.todolist.repository;

/**
 * Indicates that a repository operation failed because of a
 * data-access or persistence problem.
 *
 * An empty search result must not be represented by this exception.
 */
public class RepositoryException extends RuntimeException {

    public RepositoryException(String message) {
        super(message);
    }

    public RepositoryException(String message, Throwable cause) {
        super(message, cause);
    }
}
