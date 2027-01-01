package com.todolist.ui;

import com.todolist.service.AuthenticationService;
import com.todolist.service.TaskListService;
import com.todolist.service.TaskService;

public class MainMenu {

    private final AuthenticationService authenticationService;
    private final TaskService taskService;
    private final TaskListMenu taskListMenu;
    private final InputReader input;

    public MainMenu(
            AuthenticationService authenticationService,
            TaskListService taskListService,
            TaskService taskService,
            InputReader input
    ) {
        this.authenticationService = authenticationService;
        this.taskService = taskService;
        this.input = input;

        this.taskListMenu = new TaskListMenu(
                taskListService,
                taskService,
                input
        );
    }

    public void run() {
        while (authenticationService.isLoggedIn()) {
            System.out.println("\n========== MAIN MENU ==========");
            System.out.println("1. Manage task lists");
            System.out.println("2. View overdue tasks");
            System.out.println("3. Logout");

            String choice = input.readLine("Choose an option: ");

            try {
                switch (choice) {
                    case "1" -> taskListMenu.run();

                    case "2" -> OutputFormatter.printOverdueTasks(
                            taskService.getOverdueTasks()
                    );

                    case "3" -> {
                        authenticationService.logout();
                        System.out.println("You have been logged out.");
                    }

                    default -> System.out.println("Invalid option.");
                }
            } catch (IllegalArgumentException | IllegalStateException exception) {
                System.out.println("Operation failed: " + exception.getMessage());
            }
        }
    }
}

