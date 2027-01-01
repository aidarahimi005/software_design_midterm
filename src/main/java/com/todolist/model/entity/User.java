package com.todolist.model.entity;

import com.todolist.model.valueobject.UserId;
import com.todolist.model.valueobject.Username;
import com.todolist.model.valueobject.PasswordHash;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class User {

    private final UserId id;
    private final Username username;
    private final PasswordHash passwordHash;
    private final List<TaskList> taskLists;

    public User(UserId id, Username username, PasswordHash passwordHash) {
        if (id == null || username == null || passwordHash == null) {
            throw new IllegalArgumentException(
                    "User ID, username, and password hash cannot be null."
            );
        }

        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.taskLists = new ArrayList<>();
    }

    public UserId getId() {
        return id;
    }

    public Username getUsername() {
        return username;
    }

    public boolean verifyPassword(String password) {
        return passwordHash.matches(password);
    }

    public List<TaskList> getTaskLists() {
        return Collections.unmodifiableList(taskLists);
    }

    public void addTaskList(TaskList taskList) {
        if (taskList == null) {
            throw new IllegalArgumentException("Task list cannot be null.");
        }

        taskLists.add(taskList);
    }

    public boolean removeTaskList(TaskList taskList) {
        return taskLists.remove(taskList);
    }
}
