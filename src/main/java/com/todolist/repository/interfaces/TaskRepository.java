package com.todolist.repository.interfaces;

import com.todolist.model.entity.Task;
import com.todolist.model.valueobject.ListId;
import com.todolist.model.valueobject.TaskId;
import com.todolist.model.valueobject.UserId;

import java.util.List;
import java.util.Optional;

/**
 * Persistence contract for Task entities.
 *
 * Every operation is scoped by both owner and task-list IDs.
 *
 * Contract:
 * - save associates a task with an existing list owned by ownerId.
 * - findByIdAndListId returns empty if the task does not exist
 *   in the specified list or the list is not owned by ownerId.
 * - findAllByListId returns an empty list if no matching tasks exist.
 * - delete returns false if the task does not exist in that owned list.
 * - RepositoryException represents a data-access failure.
 */
public interface TaskRepository {

    void save(UserId ownerId, ListId listId, Task task);

    Optional<Task> findByIdAndListId(
            TaskId taskId,
            ListId listId,
            UserId ownerId
    );

    List<Task> findAllByListId(ListId listId, UserId ownerId);

    boolean delete(TaskId taskId, ListId listId, UserId ownerId);
}
