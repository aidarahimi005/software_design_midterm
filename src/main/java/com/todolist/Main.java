package com.todolist;

import com.todolist.service.AuthenticationService;
import com.todolist.service.TaskListService;
import com.todolist.service.TaskService;
import com.todolist.storage.InMemoryStore;
import com.todolist.ui.AuthenticationMenu;
import com.todolist.ui.InputReader;
import com.todolist.ui.MainMenu;

public class Main {

    public static void main(String[] args) {
        InMemoryStore store = new InMemoryStore();

        AuthenticationService authenticationService =
                new AuthenticationService(store);

        TaskListService taskListService =
                new TaskListService(authenticationService);

        TaskService taskService =
                new TaskService(authenticationService);

        InputReader input = new InputReader();

        AuthenticationMenu authenticationMenu =
                new AuthenticationMenu(authenticationService, input);

        MainMenu mainMenu = new MainMenu(
                authenticationService,
                taskListService,
                taskService,
                input
        );

        System.out.println("Welcome to the To-Do List Application!");

        boolean exit = false;

        while (!exit) {
            if (authenticationService.isLoggedIn()) {
                mainMenu.run();
            } else {
                exit = authenticationMenu.run();
            }
        }

        input.close();
        System.out.println("Goodbye!");
    }
}
