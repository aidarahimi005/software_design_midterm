package com.todolist.ui;

import com.todolist.model.entity.Task;
import com.todolist.model.enums.Priority;
import com.todolist.model.enums.TaskStatus;
import com.todolist.model.valueobject.ListId;
import com.todolist.model.valueobject.TaskId;
import com.todolist.service.TaskService;

import java.util.UUID;

public class TaskMenu {

    private final TaskService taskService;
    private final InputReader input;
    private final ListId listId;

    public TaskMenu(TaskService taskService, InputReader input, ListId listId) {
        this.taskService = taskService;
        this.input = input;
        this.listId = listId;
    }

    public void run() {
        while (true) {
            System.out.println("\n========== TASK MENU ==========");
            System.out.println("1. Add task");
            System.out.println("2. View tasks");
            System.out.println("3. Edit task");
            System.out.println("4. Change task status");
            System.out.println("5. Delete task");
            System.out.println("0. Back");

            String choice = input.readLine("Choose an option: ");

            try {
                switch (choice) {
                    case "1" -> addTask();
                    case "2" -> viewTasks();
                    case "3" -> editTask();
                    case "4" -> changeStatus();
                    case "5" -> deleteTask();
                    case "0" -> {
                        return;
                    }
                    default -> System.out.println("Invalid option.");
                }
            } catch (IllegalArgumentException | IllegalStateException exception) {
                System.out.println("Operation failed: " + exception.getMessage());
            }
        }
    }

    private void addTask() {
        System.out.println("\n========== ADD TASK ==========");

        String title = input.readLine("Title: ");
        Priority priority = readPriority();
        String dueDate = input.readLine(
                "Due date (YYYY-MM-DD, leave empty for none): "
        );

        Task task = taskService.addTask(listId, title, priority, dueDate);

        System.out.println("Task created successfully.");
        OutputFormatter.printTask(task);
    }

    private void viewTasks() {
        OutputFormatter.printTasks(taskService.getTasks(listId));
    }

    private void editTask() {
        TaskId taskId = readTaskId();

        String title = input.readLine("New title: ");
        Priority priority = readPriority();
        String dueDate = input.readLine(
                "New due date (YYYY-MM-DD, empty to remove): "
        );

        taskService.editTask(listId, taskId, title, priority, dueDate);
        System.out.println("Task updated successfully.");
    }
    private void changeStatus() {
        TaskId taskId = readTaskId();

        System.out.println("1. Pending");
        System.out.println("2. Completed");

        String choice = input.readLine("New status: ");

        TaskStatus status = switch (choice) {
            case "1" -> TaskStatus.PENDING;
            case "2" -> TaskStatus.COMPLETED;
            default -> throw new IllegalArgumentException("Invalid status.");
        };

        taskService.changeTaskStatus(listId, taskId, status);
        System.out.println("Task status updated successfully.");
    }

    private void deleteTask() {
        TaskId taskId = readTaskId();

        System.out.println("Are you sure you want to delete this task?");
        String confirmation = input.readLine("Enter y to confirm: ");

        if (!confirmation.equalsIgnoreCase("y")) {
            System.out.println("Deletion cancelled.");
            return;
        }

        taskService.deleteTask(listId, taskId);
        System.out.println("Task deleted successfully.");
    }

    private TaskId readTaskId() {
        String value = input.readLine("Task ID: ");

        try {
            return new TaskId(UUID.fromString(value));
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("مورد یافت نشد");
        }
    }

    private Priority readPriority() {
        System.out.println("Priority:");
        System.out.println("1. Low");
        System.out.println("2. Medium");
        System.out.println("3. High");

        String choice = input.readLine("Choose priority: ");

        return switch (choice) {
            case "1" -> Priority.LOW;
            case "2" -> Priority.MEDIUM;
            case "3" -> Priority.HIGH;
            default -> throw new IllegalArgumentException("Invalid priority.");
        };
    }
}
