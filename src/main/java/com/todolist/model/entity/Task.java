package com.todolist.model.entity;

import com.todolist.model.enums.Priority;
import com.todolist.model.enums.TaskStatus;
import com.todolist.model.valueobject.DueDate;
import com.todolist.model.valueobject.TaskId;
import com.todolist.model.valueobject.TaskTitle;

import java.util.Optional;

public class Task {

    private final TaskId id;
    private TaskTitle title;
    private Priority priority;
    private DueDate dueDate;
    private TaskStatus status;

    public Task(
            TaskId id,
            TaskTitle title,
            Priority priority,
            DueDate dueDate
    ) {
        if (id == null || title == null || priority == null) {
            throw new IllegalArgumentException(
                    "Task ID, title, and priority cannot be null."
            );
        }

        this.id = id;
        this.title = title;
        this.priority = priority;
        this.dueDate = dueDate;
        this.status = TaskStatus.PENDING;
    }

    public TaskId getId() {
        return id;
    }

    public TaskTitle getTitle() {
        return title;
    }

    public Priority getPriority() {
        return priority;
    }

    public Optional<DueDate> getDueDate() {
        return Optional.ofNullable(dueDate);
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void edit(
            TaskTitle newTitle,
            Priority newPriority,
            DueDate newDueDate
    ) {
        if (status != TaskStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending tasks can be edited."
            );
        }

        if (newTitle == null || newPriority == null) {
            throw new IllegalArgumentException(
                    "Task title and priority cannot be null."
            );
        }

        this.title = newTitle;
        this.priority = newPriority;
        this.dueDate = newDueDate;
    }

    public void changeStatus(TaskStatus newStatus) {
        if (newStatus == null) {
            throw new IllegalArgumentException(
                    "Task status cannot be null."
            );
        }

        if (this.status == newStatus) {
            throw new IllegalStateException(
                    "Task already has the requested status."
            );
        }

        this.status = newStatus;
    }
}
