package com.todolist.service;

import com.todolist.model.entity.Task;
import com.todolist.model.entity.TaskList;
import com.todolist.model.entity.User;
import com.todolist.model.enums.Priority;
import com.todolist.model.enums.TaskStatus;
import com.todolist.model.valueobject.TaskId;
import com.todolist.model.valueobject.TaskTitle;
import com.todolist.repository.inmemory.InMemoryTaskListRepository;
import com.todolist.repository.inmemory.InMemoryUserRepository;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TaskListServiceTest {

    private AuthenticationService auth;
    private TaskListService service;

@BeforeEach
    void setUp() {
    InMemoryUserRepository userRepository =
            new InMemoryUserRepository();

    InMemoryTaskListRepository taskListRepository =
            new InMemoryTaskListRepository(userRepository);

    auth = new AuthenticationService(userRepository);
    service = new TaskListService(auth, taskListRepository);

    auth.register("alice", "password123");
    auth.login("alice", "password123");
}

    @Test
    void shouldCreateList() {
        TaskList list = service.createList("Work");

        assertNotNull(list);
        assertEquals("Work", list.getName().value());
        assertEquals(1, service.getAllLists().size());
    }

    @Test
    void shouldTrimListName() {
        TaskList list = service.createList("  Work  ");

        assertEquals("Work", list.getName().value());
    }

    @Test
    void shouldRejectDuplicateListName() {
        service.createList("Work");

        assertThrows(
                IllegalArgumentException.class,
                () -> service.createList("  Work  ")
        );

        assertEquals(1, service.getAllLists().size());
    }

    @Test
    void shouldRejectInvalidListName() {
        assertThrows(
                IllegalArgumentException.class,
                () -> service.createList("   ")
        );

        assertTrue(service.getAllLists().isEmpty());
    }

    @Test
    void shouldReturnOnlyCurrentUsersLists() {
        TaskList aliceList = service.createList("Alice list");

        auth.logout();
        auth.register("bob", "password123");
        auth.login("bob", "password123");

        TaskList bobList = service.createList("Bob list");

        assertEquals(1, service.getAllLists().size());
        assertEquals(bobList.getId(), service.getAllLists().get(0).getId());

        auth.logout();
        auth.login("alice", "password123");

        assertEquals(1, service.getAllLists().size());
        assertEquals(aliceList.getId(), service.getAllLists().get(0).getId());
    }

    @Test
    void shouldDeleteEmptyList() {
        TaskList list = service.createList("Work");

        service.deleteList(list.getId());

        assertTrue(service.getAllLists().isEmpty());
    }

    @Test
    void shouldRejectDeletingNonEmptyList() {
        TaskList list = service.createList("Work");
        list.addTask(new Task(
                TaskId.generate(),
                new TaskTitle("Finish report"),
                Priority.HIGH,
                null
        ));

        assertThrows(
                IllegalStateException.class,
                () -> service.deleteList(list.getId())
        );

        assertEquals(1, service.getAllLists().size());
    }

    @Test
    void shouldRejectDeletingListContainingCompletedTask() {
        TaskList list = service.createList("Work");
        Task task = new Task(
                TaskId.generate(),
                new TaskTitle("Finish report"),
                Priority.HIGH,
                null
        );
        task.changeStatus(TaskStatus.COMPLETED);
        list.addTask(task);

        assertThrows(
                IllegalStateException.class,
                () -> service.deleteList(list.getId())
        );

        assertEquals(1, service.getAllLists().size());
    }

    @Test
    void shouldRejectDeletingAnotherUsersList() {
        TaskList aliceList = service.createList("Alice list");

        auth.logout();
        auth.register("bob", "password123");
        auth.login("bob", "password123");

        assertThrows(
                IllegalArgumentException.class,
                () -> service.deleteList(aliceList.getId())
        );

        assertTrue(service.getAllLists().isEmpty());
    }
}

