
package com.todolist.service;

import com.todolist.model.entity.TaskList;
import com.todolist.model.entity.User;
import com.todolist.model.valueobject.ListId;
import com.todolist.model.valueobject.ListName;
import com.todolist.model.valueobject.UserId;
import com.todolist.repository.interfaces.TaskListRepository;

import java.util.List;

public class TaskListService {

    private final AuthenticationService authenticationService;
    private final TaskListRepository taskListRepository;

    public TaskListService(
            AuthenticationService authenticationService,
            TaskListRepository taskListRepository
    ) {
        if (authenticationService == null) {
            throw new IllegalArgumentException(
                    "Authentication service cannot be null."
            );
        }

        if (taskListRepository == null) {
            throw new IllegalArgumentException(
                    "Task list repository cannot be null."
            );
        }

        this.authenticationService = authenticationService;
        this.taskListRepository = taskListRepository;
    }

    public TaskList createList(String name) {
        UserId ownerId = requireAuthenticatedUser().getId();
        ListName validatedName = new ListName(name);

        boolean duplicateExists = taskListRepository
                .findAllByOwnerId(ownerId)
                .stream()
                .anyMatch(list -> list.getName().equals(validatedName));

        if (duplicateExists) {
            throw new IllegalArgumentException(
                    "A list with this name already exists."
            );
        }

        TaskList taskList = new TaskList(
                ListId.generate(),
                validatedName
        );

        taskListRepository.save(ownerId, taskList);

        return taskList;
    }

    public List<TaskList> getAllLists() {
        UserId ownerId = requireAuthenticatedUser().getId();

        return taskListRepository.findAllByOwnerId(ownerId);
    }

    public void deleteList(ListId listId) {
        UserId ownerId = requireAuthenticatedUser().getId();

        if (listId == null) {
            throw new IllegalArgumentException("List ID cannot be null.");
        }

        TaskList taskList = taskListRepository
                .findByIdAndOwnerId(listId, ownerId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Not found."
                ));

        if (!taskList.isEmpty()) {
            throw new IllegalStateException(
                    "Cannot delete a list that contains tasks."
            );
        }

        if (!taskListRepository.delete(listId, ownerId)) {
            throw new IllegalArgumentException("Not found.");
        }
    }

    private User requireAuthenticatedUser() {
        return authenticationService.getCurrentUser()
                .orElseThrow(() -> new IllegalStateException(
                        "You must log in first."
                ));
    }
}
