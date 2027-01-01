package com.todolist.ui;

import java.util.Scanner;

public class InputReader {

    private final Scanner scanner;

    public InputReader() {
        this.scanner = new Scanner(System.in);
    }

    public String readLine(String prompt) {
        System.out.print(prompt);

        if (!scanner.hasNextLine()) {
            return "";
        }

        return scanner.nextLine().trim();
    }

    public void close() {
        scanner.close();
    }
}
