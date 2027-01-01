package com.todolist.repository.interfaces;

import com.todolist.model.entity.TaskList;
import com.todolist.model.valueobject.ListId;
import com.todolist.model.valueobject.UserId;

import java.util.List;
import java.util.Optional;

/**
 * Persistence contract for TaskList entities.
 *
 * All operations are scoped to the owning user.
 *
 * Contract:
 * - save associates a list with an existing owner.
 * - findByIdAndOwnerId returns empty if the list does not exist
 *   or does not belong to the specified owner.
 * - findAllByOwnerId returns an empty list when no lists exist.
 * - delete returns false when the owned list does not exist.
 * - RepositoryException represents a data-access failure.
 */
public interface TaskListRepository {

    void save(UserId ownerId, TaskList taskList);

    Optional<TaskList> findByIdAndOwnerId(
            ListId listId,
            UserId ownerId
    );

    List<TaskList> findAllByOwnerId(UserId ownerId);

    boolean delete(ListId listId, UserId ownerId);
}
