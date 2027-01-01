package com.todolist.service;

import com.todolist.model.entity.TaskList;
import com.todolist.model.entity.User;
import com.todolist.model.valueobject.ListId;
import com.todolist.model.valueobject.ListName;

import java.util.List;

public class TaskListService {

    private final AuthenticationService authenticationService;

    public TaskListService(AuthenticationService authenticationService) {
        if (authenticationService == null) {
            throw new IllegalArgumentException(
                    "Authentication service cannot be null."
            );
        }

        this.authenticationService = authenticationService;
    }

    public TaskList createList(String name) {
        User currentUser = requireAuthenticatedUser();
        ListName validatedName = new ListName(name);

        boolean duplicateExists = currentUser.getTaskLists().stream()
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

        currentUser.addTaskList(taskList);

        return taskList;
    }

    public List<TaskList> getAllLists() {
        User currentUser = requireAuthenticatedUser();

        return currentUser.getTaskLists();
    }

    public void deleteList(ListId listId) {
        User currentUser = requireAuthenticatedUser();

        if (listId == null) {
            throw new IllegalArgumentException("List ID cannot be null.");
        }

        TaskList taskList = currentUser.getTaskLists().stream()
                .filter(list -> list.getId().equals(listId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Not found."
                ));

        if (!taskList.isEmpty()) {
            throw new IllegalStateException(
                    "Cannot delete a list that contains tasks."
            );
        }

        currentUser.removeTaskList(taskList);
    }

    private User requireAuthenticatedUser() {
        return authenticationService.getCurrentUser()
                .orElseThrow(() -> new IllegalStateException(
                        "You must log in first."
                ));
    }
}
