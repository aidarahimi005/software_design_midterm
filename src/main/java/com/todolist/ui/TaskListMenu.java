package com.todolist.ui;

import com.todolist.model.entity.TaskList;
import com.todolist.model.valueobject.ListId;
import com.todolist.service.TaskListService;
import com.todolist.service.TaskService;

import java.util.UUID;

public class TaskListMenu {

    private final TaskListService taskListService;
    private final TaskService taskService;
    private final InputReader input;

    public TaskListMenu(
            TaskListService taskListService,
            TaskService taskService,
            InputReader input
    ) {
        this.taskListService = taskListService;
        this.taskService = taskService;
        this.input = input;
    }

    public void run() {
        while (true) {
            System.out.println("\n========== TASK LISTS ==========");
            System.out.println("1. Create list");
            System.out.println("2. View lists");
            System.out.println("3. Delete list");
            System.out.println("4. Open a list");
            System.out.println("0. Back");

            String choice = input.readLine("Choose an option: ");

            try {
                switch (choice) {
                    case "1" -> createList();
                    case "2" -> viewLists();
                    case "3" -> deleteList();
                    case "4" -> openList();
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

    private void createList() {
        String name = input.readLine("List name: ");

        TaskList list = taskListService.createList(name);

        System.out.println("List created successfully.");
        System.out.println("List ID: " + list.getId().value());
    }

    private void viewLists() {
        OutputFormatter.printLists(taskListService.getAllLists());
    }
    private void deleteList() {
        ListId listId = readListId();

        taskListService.deleteList(listId);

        System.out.println("List deleted successfully.");
    }

    private void openList() {
        ListId listId = readListId();

        // Verify that the selected list belongs to the current user.
        taskListService.getAllLists().stream()
                .filter(list -> list.getId().equals(listId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("مورد یافت نشد"));

        TaskMenu taskMenu = new TaskMenu(taskService, input, listId);
        taskMenu.run();
    }

    private ListId readListId() {
        String value = input.readLine("List ID: ");

        try {
            return new ListId(UUID.fromString(value));
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("مورد یافت نشد");
        }
    }
}
