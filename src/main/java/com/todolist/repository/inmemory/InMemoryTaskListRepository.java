package com.todolist.repository.inmemory;

import com.todolist.model.entity.TaskList;
import com.todolist.model.entity.User;
import com.todolist.model.valueobject.ListId;
import com.todolist.model.valueobject.UserId;
import com.todolist.repository.interfaces.TaskListRepository;
import com.todolist.repository.interfaces.UserRepository;

import java.util.List;
import java.util.Optional;

/**
 * In-memory implementation of TaskListRepository.
 * Task lists remain owned by their User aggregate.
 */
public class InMemoryTaskListRepository implements TaskListRepository {

    private final UserRepository userRepository;

    public InMemoryTaskListRepository(UserRepository userRepository) {
        if (userRepository == null) {
            throw new IllegalArgumentException(
                    "User repository cannot be null."
            );
        }

        this.userRepository = userRepository;
    }

    @Override
    public void save(UserId ownerId, TaskList taskList) {
        if (ownerId == null || taskList == null) {
            throw new IllegalArgumentException(
                    "Owner ID and task list cannot be null."
            );
        }

        User owner = userRepository.findById(ownerId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Owner not found."
                ));

        boolean duplicate = owner.getTaskLists().stream()
                .anyMatch(existing ->
                        existing.getId().equals(taskList.getId()));

        if (duplicate) {
            throw new IllegalArgumentException(
                    "Task list ID already exists for this owner."
            );
        }

        owner.addTaskList(taskList);
    }

    @Override
    public Optional<TaskList> findByIdAndOwnerId(
            ListId listId,
            UserId ownerId
    ) {
        if (listId == null || ownerId == null) {
            throw new IllegalArgumentException(
                    "List ID and owner ID cannot be null."
            );
        }

        return userRepository.findById(ownerId)
                .flatMap(owner -> owner.getTaskLists().stream()
                        .filter(list -> list.getId().equals(listId))
                        .findFirst());
    }

    @Override
    public List<TaskList> findAllByOwnerId(UserId ownerId) {
        if (ownerId == null) {
            throw new IllegalArgumentException("Owner ID cannot be null.");
        }

        return userRepository.findById(ownerId)
                .map(User::getTaskLists)
                .orElseGet(List::of);
    }

    @Override
    public boolean delete(ListId listId, UserId ownerId) {
        if (listId == null || ownerId == null) {
            throw new IllegalArgumentException(
                    "List ID and owner ID cannot be null."
            );
        }

        Optional<TaskList> list =
                findByIdAndOwnerId(listId, ownerId);

        if (list.isEmpty()) {
            return false;
        }

        User owner = userRepository.findById(ownerId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Owner not found."
                ));

        return owner.removeTaskList(list.get());
    }
}
