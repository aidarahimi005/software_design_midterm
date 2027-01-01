package com.todolist.model.entity;

import com.todolist.model.valueobject.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserTest {

    private User createUser() {
        return new User(
                UserId.generate(),
                new Username("aida"),
                PasswordHash.create("password123")
        );
    }

    @Test
    void shouldStoreUserInformation() {
        User user = createUser();

        assertEquals("aida", user.getUsername().value());
        assertTrue(user.getTaskLists().isEmpty());
    }

    @Test
    void shouldAddAndRemoveTaskList() {
        User user = createUser();

        TaskList list = new TaskList(
                ListId.generate(),
                new ListName("Work")
        );

        user.addTaskList(list);
        assertEquals(1, user.getTaskLists().size());

        user.removeTaskList(list);
        assertTrue(user.getTaskLists().isEmpty());
    }

    @Test
    void shouldExposeTaskListsAsUnmodifiableCollection() {
        User user = createUser();

        assertThrows(
                UnsupportedOperationException.class,
                () -> user.getTaskLists().clear()
        );
    }

    @Test
    void shouldVerifyCorrectPassword() {
        User user = createUser();

        assertTrue(user.verifyPassword("password123"));
        assertFalse(user.verifyPassword("wrongpassword"));
    }
}
