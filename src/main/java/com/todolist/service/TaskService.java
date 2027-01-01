
package com.todolist.service;

import com.todolist.model.entity.Task;
import com.todolist.model.entity.TaskList;
import com.todolist.model.entity.User;
import com.todolist.model.enums.Priority;
import com.todolist.model.enums.TaskStatus;
import com.todolist.model.valueobject.*;
import com.todolist.repository.interfaces.TaskListRepository;
import com.todolist.repository.interfaces.TaskRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class TaskService {

    private final AuthenticationService authenticationService;
    private final TaskListRepository taskListRepository;
    private final TaskRepository taskRepository;

    public TaskService(
            AuthenticationService authenticationService,
            TaskListRepository taskListRepository,
            TaskRepository taskRepository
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

        if (taskRepository == null) {
            throw new IllegalArgumentException(
                    "Task repository cannot be null."
            );
        }

        this.authenticationService = authenticationService;
        this.taskListRepository = taskListRepository;
        this.taskRepository = taskRepository;
    }

    public Task addTask(
            ListId listId,
            String title,
            Priority priority,
            String dueDate
    ) {
        UserId ownerId = requireAuthenticatedUser().getId();
        findOwnedList(listId, ownerId);

        TaskTitle validatedTitle = new TaskTitle(title);

        if (priority == null) {
            throw new IllegalArgumentException("Priority cannot be null.");
        }

        DueDate validatedDate = parseOptionalDueDate(dueDate);

        Task task = new Task(
                TaskId.generate(),
                validatedTitle,
                priority,
                validatedDate
        );

        taskRepository.save(ownerId, listId, task);

        return task;
    }

    public List<Task> getTasks(ListId listId) {
        UserId ownerId = requireAuthenticatedUser().getId();
        findOwnedList(listId, ownerId);

        return taskRepository.findAllByListId(listId, ownerId);
    }

    public void editTask(
            ListId listId,
            TaskId taskId,
            String title,
            Priority priority,
            String dueDate
    ) {
        UserId ownerId = requireAuthenticatedUser().getId();
        Task task = findOwnedTask(listId, taskId, ownerId);

        // Validate all input before mutating the task.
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
        UserId ownerId = requireAuthenticatedUser().getId();

        findOwnedTask(listId, taskId, ownerId).changeStatus(status);
    }

    public void deleteTask(ListId listId, TaskId taskId) {
        UserId ownerId = requireAuthenticatedUser().getId();

        findOwnedList(listId, ownerId);
        findOwnedTask(listId, taskId, ownerId);

        if (!taskRepository.delete(taskId, listId, ownerId)) {
            throw new IllegalArgumentException("Not found.");
        }
    }

    public List<OverdueTask> getOverdueTasks() {
        UserId ownerId = requireAuthenticatedUser().getId();

        List<OverdueTask> result = new ArrayList<>();
        LocalDate today = LocalDate.now();

        List<TaskList> lists =
                taskListRepository.findAllByOwnerId(ownerId);

        for (TaskList list : lists) {
            List<Task> tasks = taskRepository.findAllByListId(
                    list.getId(),
                    ownerId
            );

            for (Task task : tasks) {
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

    private TaskList findOwnedList(ListId listId, UserId ownerId) {
        if (listId == null) {
            throw new IllegalArgumentException("Not found.");
        }

        return taskListRepository.findByIdAndOwnerId(listId, ownerId)
                .orElseThrow(() -> new IllegalArgumentException("Not found."));
    }

    private Task findOwnedTask(
            ListId listId,
            TaskId taskId,
            UserId ownerId
    ) {
        findOwnedList(listId, ownerId);

        if (taskId == null) {
            throw new IllegalArgumentException("Not found.");
        }

        return taskRepository.findByIdAndListId(
                taskId,
                listId,
                ownerId
        ).orElseThrow(() -> new IllegalArgumentException("Not found."));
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
