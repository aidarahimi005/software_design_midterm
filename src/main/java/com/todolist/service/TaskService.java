package com.todolist.service;

import com.todolist.model.entity.*;
import com.todolist.model.enums.*;
import com.todolist.model.valueobject.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class TaskService {

    private final AuthenticationService authenticationService;

    public TaskService(AuthenticationService authenticationService) {
        if (authenticationService == null) {
            throw new IllegalArgumentException("Authentication service cannot be null.");
        }
        this.authenticationService = authenticationService;
    }

    public Task addTask(ListId listId, String title, Priority priority, String dueDate) {
        TaskList list = findOwnedList(listId);
        TaskTitle validatedTitle = new TaskTitle(title);

        if (priority == null) {
            throw new IllegalArgumentException("Priority cannot be null.");
        }

        DueDate validatedDate = parseOptionalDueDate(dueDate);
        Task task = new Task(TaskId.generate(), validatedTitle, priority, validatedDate);
        list.addTask(task);
        return task;
    }
