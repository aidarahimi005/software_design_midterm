package com.todolist.ui;

import com.todolist.model.entity.Task;
import com.todolist.model.entity.TaskList;
import com.todolist.model.enums.Priority;
import com.todolist.model.enums.TaskStatus;
import com.todolist.service.TaskService.OverdueTask;

import java.util.List;

public final class OutputFormatter {

    private OutputFormatter() {
    }

    public static void printLists(List<TaskList> lists) {
        if (lists.isEmpty()) {
            System.out.println("You have no task lists.");
            return;
        }

        System.out.println("\nYour task lists:");
        for (TaskList list : lists) {
            System.out.printf(
                    "ID: %s | Name: %s | Pending tasks: %d%n",
                    list.getId(),
                    list.getName(),
                    list.countPendingTasks()
            );
        }
    }

    public static void printTasks(List<Task> tasks) {
        if (tasks.isEmpty()) {
            System.out.println("This list has no tasks.");
            return;
        }

        System.out.println("\nTasks:");
        for (Task task : tasks) {
            printTask(task);
        }
    }

    public static void printTask(Task task) {
        String dueDate = task.getDueDate()
                .map(Object::toString)
                .orElse("بدون مهلت");

        System.out.printf(
                "ID: %s | Title: %s | Priority: %s | Due date: %s | Status: %s%n",
                task.getId(),
                task.getTitle(),
                formatPriority(task.getPriority()),
                dueDate,
                formatStatus(task.getStatus())
        );
    }

    public static void printOverdueTasks(List<OverdueTask> tasks) {
        if (tasks.isEmpty()) {
            System.out.println("You have no overdue tasks.");
            return;
        }

        System.out.println("\nOverdue tasks:");
        for (OverdueTask item : tasks) {
            System.out.println("List: " + item.listName());
            printTask(item.task());
        }
    }

    public static String formatPriority(Priority priority) {
        return switch (priority) {
            case LOW -> "Low";
            case MEDIUM -> "Medium";
            case HIGH -> "High";
        };
    }

    public static String formatStatus(TaskStatus status) {
        return switch (status) {
            case PENDING -> "Pending";
            case COMPLETED -> "Completed";
        };
    }

    public static void printMessage(String message) {
        System.out.println(message);
    }
}
