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

    public List<Task> getTasks(ListId listId) {
        return findOwnedList(listId).getTasks();
    }

    public void editTask(
            ListId listId,
            TaskId taskId,
            String title,
            Priority priority,
            String dueDate
    ) {
        Task task = findOwnedTask(listId, taskId);
        TaskTitle validatedTitle = new TaskTitle(title);

        if (priority == null) {
            throw new IllegalArgumentException("Priority cannot be null.");
        }

        DueDate validatedDate = parseOptionalDueDate(dueDate);
        task.edit(validatedTitle, priority, validatedDate);
    }

    public void changeTaskStatus(
            ListId listId,
            TaskId taskId,
            TaskStatus status
    ) {
        findOwnedTask(listId, taskId).changeStatus(status);
    }

    public void deleteTask(ListId listId, TaskId taskId) {
        TaskList list = findOwnedList(listId);
        Task task = findOwnedTask(listId, taskId);
        list.removeTask(task);
    }

    public List<OverdueTask> getOverdueTasks() {
        User user = requireAuthenticatedUser();
        List<OverdueTask> result = new ArrayList<>();
        LocalDate today = LocalDate.now();

        for (TaskList list : user.getTaskLists()) {
            for (Task task : list.getTasks()) {
                if (task.getStatus() == TaskStatus.PENDING
                        && task.getDueDate().isPresent()
                        && task.getDueDate().get().isBefore(today)) {
                    result.add(new OverdueTask(task, list.getName()));
                }
            }
        }

        result.sort(
                Comparator.comparing(
                        (OverdueTask item) ->
                                item.task().getDueDate().orElseThrow().value()
                ).thenComparing(item -> item.task().getId().value())
        );

        return List.copyOf(result);
    }

    private DueDate parseOptionalDueDate(String date) {
        if (date == null || date.isBlank()) {
            return null;
        }

        DueDate result = DueDate.parse(date);

        if (!result.isTodayOrFuture()) {
            throw new IllegalArgumentException(
                    "Due date must be today or in the future."
            );
        }

        return result;
    }

    private TaskList findOwnedList(ListId listId) {
        User user = requireAuthenticatedUser();

        if (listId == null) {
            throw new IllegalArgumentException("Not found.");
        }

        return user.getTaskLists().stream()
                .filter(list -> list.getId().equals(listId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Not found."));
    }

    private Task findOwnedTask(ListId listId, TaskId taskId) {
        TaskList list = findOwnedList(listId);

        if (taskId == null) {
            throw new IllegalArgumentException("Not found.");
        }

        return list.getTasks().stream()
                .filter(task -> task.getId().equals(taskId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Not found."));
    }

    private User requireAuthenticatedUser() {
        return authenticationService.getCurrentUser()
                .orElseThrow(() -> new IllegalStateException(
                        "You must log in first."
                ));
    }

    public record OverdueTask(Task task, ListName listName) {
    }
}
