package com.todolist.model.entity;

import com.todolist.model.valueobject.ListId;
import com.todolist.model.valueobject.ListName;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class TaskList {

    private final ListId id;
    private final ListName name;
    private final List<Task> tasks;

    public TaskList(ListId id, ListName name) {
        if (id == null || name == null) {
            throw new IllegalArgumentException(
                    "List ID and name cannot be null."
            );
        }

        this.id = id;
        this.name = name;
        this.tasks = new ArrayList<>();
    }

    public ListId getId() {
        return id;
    }

    public ListName getName() {
        return name;
    }

    public List<Task> getTasks() {
        return Collections.unmodifiableList(tasks);
    }

    public void addTask(Task task) {
        if (task == null) {
            throw new IllegalArgumentException("Task cannot be null.");
        }

        tasks.add(task);
    }

    public boolean removeTask(Task task) {
        return tasks.remove(task);
    }

    public boolean isEmpty() {
        return tasks.isEmpty();
    }

    public long countPendingTasks() {
        return tasks.stream()
                .filter(task -> task.getStatus()
                        == com.todolist.model.enums.TaskStatus.PENDING)
                .count();
    }
}
