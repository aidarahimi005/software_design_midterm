
package com.todolist;

import com.todolist.repository.RepositoryException;
import com.todolist.repository.inmemory.InMemoryTaskListRepository;
import com.todolist.repository.inmemory.InMemoryTaskRepository;
import com.todolist.repository.inmemory.InMemoryUserRepository;
import com.todolist.repository.interfaces.TaskListRepository;
import com.todolist.repository.interfaces.TaskRepository;
import com.todolist.repository.interfaces.UserRepository;
import com.todolist.service.AuthenticationService;
import com.todolist.service.TaskListService;
import com.todolist.service.TaskService;
import com.todolist.ui.AuthenticationMenu;
import com.todolist.ui.InputReader;
import com.todolist.ui.MainMenu;

import java.util.logging.Level;
import java.util.logging.Logger;

public class Main {

    private static final Logger LOGGER =
            Logger.getLogger(Main.class.getName());

    public static void main(String[] args) {
        UserRepository userRepository = new InMemoryUserRepository();

        TaskListRepository taskListRepository =
                new InMemoryTaskListRepository(userRepository);

        TaskRepository taskRepository =
                new InMemoryTaskRepository(taskListRepository);

        AuthenticationService authenticationService =
                new AuthenticationService(userRepository);

        TaskListService taskListService =
                new TaskListService(
                        authenticationService,
                        taskListRepository
                );

        TaskService taskService =
                new TaskService(
                        authenticationService,
                        taskListRepository,
                        taskRepository
                );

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

        try {
            while (!exit) {
                try {
                    if (authenticationService.isLoggedIn()) {
                        mainMenu.run();
                    } else {
                        exit = authenticationMenu.run();
                    }
                } catch (RepositoryException exception) {
                    LOGGER.log(
                            Level.SEVERE,
                            "A repository operation failed.",
                            exception
                    );

                    System.out.println(
                            "A data-access error occurred. Please try again."
                    );
                }
            }
        } finally {
            input.close();
            System.out.println("Goodbye!");
        }
    }
}
