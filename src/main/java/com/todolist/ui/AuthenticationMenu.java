package com.todolist.ui;

import com.todolist.service.AuthenticationService;

public class AuthenticationMenu {

    private final AuthenticationService authenticationService;
    private final InputReader input;

    public AuthenticationMenu(
            AuthenticationService authenticationService,
            InputReader input
    ) {
        this.authenticationService = authenticationService;
        this.input = input;
    }

    // Returns true when the user chooses to exit.
    public boolean run() {
        while (!authenticationService.isLoggedIn()) {
            System.out.println("\n========== TO-DO LIST ==========");
            System.out.println("1. Register");
            System.out.println("2. Login");
            System.out.println("0. Exit");

            String choice = input.readLine("Choose an option: ");

            switch (choice) {
                case "1" -> register();
                case "2" -> login();
                case "0" -> {
                    return true;
                }
                default -> System.out.println("Invalid option.");
            }
        }

        return false;
    }

    private void register() {
        System.out.println("\n========== REGISTER ==========");

        String username = input.readLine("Username: ");
        String password = input.readLine("Password: ");

        try {
            authenticationService.register(username, password);
            System.out.println("Registration successful. You can now log in.");
        } catch (IllegalArgumentException exception) {
            System.out.println("Registration failed: " + exception.getMessage());
        }
    }

    private void login() {
        System.out.println("\n========== LOGIN ==========");

        String username = input.readLine("Username: ");
        String password = input.readLine("Password: ");

        if (authenticationService.login(username, password).isPresent()) {
            System.out.println("Login successful. Welcome!");
        } else {
            System.out.println("Invalid username or password.");
        }
    }
}
