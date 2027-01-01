package com.todolist.repository.inmemory;

import com.todolist.model.entity.Task;
import com.todolist.model.entity.TaskList;
import com.todolist.model.valueobject.ListId;
import com.todolist.model.valueobject.TaskId;
import com.todolist.model.valueobject.UserId;
import com.todolist.repository.interfaces.TaskListRepository;
import com.todolist.repository.interfaces.TaskRepository;

import java.util.List;
import java.util.Optional;

/**
 * In-memory implementation of TaskRepository.
 *
 * Tasks remain inside their owning TaskList.
 * No mutable user or authentication context is stored here.
 */
public class InMemoryTaskRepository implements TaskRepository {

    private final TaskListRepository taskListRepository;

    public InMemoryTaskRepository(
            TaskListRepository taskListRepository
    ) {
        if (taskListRepository == null) {
            throw new IllegalArgumentException(
                    "Task list repository cannot be null."
            );
        }

        this.taskListRepository = taskListRepository;
    }

    @Override
    public void save(UserId ownerId, ListId listId, Task task) {
        if (ownerId == null || listId == null || task == null) {
            throw new IllegalArgumentException(
                    "Owner ID, list ID, and task cannot be null."
            );
        }

        TaskList list = findOwnedList(listId, ownerId);

        boolean duplicate = list.getTasks().stream()
                .anyMatch(existing ->
                        existing.getId().equals(task.getId()));

        if (duplicate) {
            throw new IllegalArgumentException(
                    "Task ID already exists in this list."
            );
        }

        list.addTask(task);
    }

    @Override
    public Optional<Task> findByIdAndListId(
            TaskId taskId,
            ListId listId,
            UserId ownerId
    ) {
        if (taskId == null || listId == null || ownerId == null) {
            throw new IllegalArgumentException(
                    "Task ID, list ID, and owner ID cannot be null."
            );
        }

        return taskListRepository
                .findByIdAndOwnerId(listId, ownerId)
                .flatMap(list -> list.getTasks().stream()
                        .filter(task -> task.getId().equals(taskId))
                        .findFirst());
    }

    @Override
    public List<Task> findAllByListId(
            ListId listId,
            UserId ownerId
    ) {
        if (listId == null || ownerId == null) {
            throw new IllegalArgumentException(
                    "List ID and owner ID cannot be null."
            );
        }

        return taskListRepository
                .findByIdAndOwnerId(listId, ownerId)
                .map(TaskList::getTasks)
                .orElseGet(List::of);
    }

    @Override
    public boolean delete(
            TaskId taskId,
            ListId listId,
            UserId ownerId
    ) {
        if (taskId == null || listId == null || ownerId == null) {
            throw new IllegalArgumentException(
                    "Task ID, list ID, and owner ID cannot be null."
            );
        }

        Optional<TaskList> list =
                taskListRepository.findByIdAndOwnerId(listId, ownerId);

        if (list.isEmpty()) {
            return false;
        }

        Optional<Task> task = list.get().getTasks().stream()
                .filter(existing -> existing.getId().equals(taskId))
                .findFirst();

        return task.map(list.get()::removeTask).orElse(false);
    }

    private TaskList findOwnedList(ListId listId, UserId ownerId) {
        return taskListRepository
                .findByIdAndOwnerId(listId, ownerId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Task list not found."
                ));
    }
}
