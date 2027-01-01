package com.todolist.repository.inmemory;

import com.todolist.model.entity.Task;
import com.todolist.model.entity.TaskList;
import com.todolist.model.entity.User;
import com.todolist.model.enums.Priority;
import com.todolist.model.valueobject.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryTaskRepositoryTest {

    private InMemoryUserRepository userRepository;
    private InMemoryTaskListRepository listRepository;
    private InMemoryTaskRepository taskRepository;

    private User firstUser;
    private User secondUser;
    private TaskList firstList;
    private TaskList secondList;

    @BeforeEach
    void setUp() {
        userRepository = new InMemoryUserRepository();
        listRepository = new InMemoryTaskListRepository(userRepository);
        taskRepository = new InMemoryTaskRepository(listRepository);

        firstUser = createUser("aida");
        secondUser = createUser("other");

        userRepository.save(firstUser);
        userRepository.save(secondUser);

        firstList = createList("Work");
        secondList = createList("Personal");

        listRepository.save(firstUser.getId(), firstList);
        listRepository.save(secondUser.getId(), secondList);
    }

    private User createUser(String username) {
        return new User(
                UserId.generate(),
                new Username(username),
                PasswordHash.create("password123")
        );
    }

    private TaskList createList(String name) {
        return new TaskList(
                ListId.generate(),
                new ListName(name)
        );
    }

    private Task createTask(String title) {
        return new Task(
                TaskId.generate(),
                new TaskTitle(title),
                Priority.MEDIUM,
                null
        );
    }

    @Test
    void shouldSaveAndFindTask() {
        Task task = createTask("Finish assignment");

        taskRepository.save(firstUser.getId(), firstList.getId(), task);

        assertEquals(
                task,
                taskRepository.findByIdAndListId(
                        task.getId(), firstList.getId(), firstUser.getId()
                ).orElseThrow()
        );
    }

    @Test
    void shouldReturnAllTasksInList() {
        Task first = createTask("Task 1");
        Task second = createTask("Task 2");

        taskRepository.save(firstUser.getId(), firstList.getId(), first);
        taskRepository.save(firstUser.getId(), firstList.getId(), second);

        List<Task> tasks = taskRepository.findAllByListId(
                firstList.getId(), firstUser.getId()
        );

        assertEquals(2, tasks.size());
        assertTrue(tasks.containsAll(List.of(first, second)));
    }

    @Test
    void shouldReturnEmptyWhenTaskDoesNotExist() {
        assertTrue(
                taskRepository.findByIdAndListId(
                        TaskId.generate(),
                        firstList.getId(),
                        firstUser.getId()
                ).isEmpty()
        );
    }

    @Test
    void shouldReturnEmptyListWhenListHasNoTasks() {
        assertTrue(
                taskRepository.findAllByListId(
                        firstList.getId(), firstUser.getId()
                ).isEmpty()
        );
    }

    @Test
    void shouldNotExposeTasksToAnotherUser() {
        Task task = createTask("Private task");

        taskRepository.save(firstUser.getId(), firstList.getId(), task);

        assertTrue(
                taskRepository.findByIdAndListId(
                        task.getId(), firstList.getId(), secondUser.getId()
                ).isEmpty()
        );

        assertTrue(
                taskRepository.findAllByListId(
                        firstList.getId(), secondUser.getId()
                ).isEmpty()
        );
    }

    @Test
    void shouldNotFindTaskInAnotherList() {
        Task task = createTask("Work task");

        taskRepository.save(firstUser.getId(), firstList.getId(), task);

        assertTrue(
                taskRepository.findByIdAndListId(
                        task.getId(), secondList.getId(), secondUser.getId()
                ).isEmpty()
        );
    }

    @Test
    void shouldDeleteTask() {
        Task task = createTask("Delete me");

        taskRepository.save(firstUser.getId(), firstList.getId(), task);

        assertTrue(
                taskRepository.delete(
                        task.getId(), firstList.getId(), firstUser.getId()
                )
        );

        assertTrue(
                taskRepository.findByIdAndListId(
                        task.getId(), firstList.getId(), firstUser.getId()
                ).isEmpty()
        );
    }

    @Test
    void shouldNotDeleteTaskOwnedByAnotherUser() {
        Task task = createTask("Private task");

        taskRepository.save(firstUser.getId(), firstList.getId(), task);

        assertFalse(
                taskRepository.delete(
                        task.getId(), firstList.getId(), secondUser.getId()
                )
        );

        assertTrue(
                taskRepository.findByIdAndListId(
                        task.getId(), firstList.getId(), firstUser.getId()
                ).isPresent()
        );
    }

    @Test
    void shouldRejectNullArgumentsWhenSaving() {
        Task task = createTask("Task");

        assertThrows(
                IllegalArgumentException.class,
                () -> taskRepository.save(null, firstList.getId(), task)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> taskRepository.save(
                        firstUser.getId(), null, task
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> taskRepository.save(
                        firstUser.getId(), firstList.getId(), null
                )
        );
    }

    @Test
    void shouldRejectNullArgumentsWhenSearching() {
        assertThrows(
                IllegalArgumentException.class,
                () -> taskRepository.findByIdAndListId(
                        null, firstList.getId(), firstUser.getId()
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> taskRepository.findByIdAndListId(
                        TaskId.generate(), null, firstUser.getId()
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> taskRepository.findByIdAndListId(
                        TaskId.generate(), firstList.getId(), null
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> taskRepository.findAllByListId(
                        firstList.getId(), null
                )
        );
    }

    @Test
    void shouldRejectNullArgumentsWhenDeleting() {
        assertThrows(
                IllegalArgumentException.class,
                () -> taskRepository.delete(
                        null, firstList.getId(), firstUser.getId()
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> taskRepository.delete(
                        TaskId.generate(), null, firstUser.getId()
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> taskRepository.delete(
                        TaskId.generate(), firstList.getId(), null
                )
        );
    }
}
