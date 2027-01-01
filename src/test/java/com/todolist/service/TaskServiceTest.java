package com.todolist.service;

import com.todolist.model.entity.Task;
import com.todolist.model.entity.TaskList;
import com.todolist.model.enums.Priority;
import com.todolist.model.enums.TaskStatus;
import com.todolist.model.valueobject.DueDate;
import com.todolist.model.valueobject.TaskId;
import com.todolist.repository.inmemory.InMemoryTaskListRepository;
import com.todolist.repository.inmemory.InMemoryTaskRepository;
import com.todolist.repository.inmemory.InMemoryUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TaskServiceTest {

        private AuthenticationService auth;
        private TaskListService listService;
        private TaskService taskService;
        private TaskList list;
        private InMemoryTaskRepository taskRepository;

        @BeforeEach
void setUp() {
    InMemoryUserRepository userRepository =
            new InMemoryUserRepository();

    InMemoryTaskListRepository taskListRepository =
            new InMemoryTaskListRepository(userRepository);

    taskRepository = new InMemoryTaskRepository(taskListRepository);

    auth = new AuthenticationService(userRepository);

    listService = new TaskListService(
            auth,
            taskListRepository
    );

    taskService = new TaskService(
            auth,
            taskListRepository,
            taskRepository
    );

    auth.register("alice", "password123");
    auth.login("alice", "password123");

    list = listService.createList("Work");
}

    @Test
    void shouldAddTask() {
        Task task = taskService.addTask(
                list.getId(), "Finish report", Priority.HIGH, null
        );

        assertNotNull(task);
        assertEquals("Finish report", task.getTitle().value());
        assertEquals(Priority.HIGH, task.getPriority());
        assertEquals(TaskStatus.PENDING, task.getStatus());
        assertTrue(task.getDueDate().isEmpty());
        assertEquals(1, taskService.getTasks(list.getId()).size());
    }

    @Test
    void shouldTrimTaskTitle() {
        Task task = taskService.addTask(
                list.getId(), "  Finish report  ", Priority.MEDIUM, null
        );

        assertEquals("Finish report", task.getTitle().value());
    }

    @Test
    void shouldRejectInvalidTaskTitle() {
        assertThrows(
                IllegalArgumentException.class,
                () -> taskService.addTask(
                        list.getId(), "   ", Priority.MEDIUM, null
                )
        );

        assertTrue(taskService.getTasks(list.getId()).isEmpty());
    }

    @Test
    void shouldRejectNullPriority() {
        assertThrows(
                IllegalArgumentException.class,
                () -> taskService.addTask(
                        list.getId(), "Task", null, null
                )
        );

        assertTrue(taskService.getTasks(list.getId()).isEmpty());
    }

    @Test
    void shouldAcceptTodayOrFutureDueDate() {
        String today = LocalDate.now().toString();

        Task task = taskService.addTask(
                list.getId(), "Task", Priority.MEDIUM, today
        );

        assertTrue(task.getDueDate().isPresent());
        assertEquals(LocalDate.now(), task.getDueDate().get().value());
    }

    @Test
    void shouldRejectPastDueDate() {
        String yesterday = LocalDate.now().minusDays(1).toString();

        assertThrows(
                IllegalArgumentException.class,
                () -> taskService.addTask(
                        list.getId(), "Task", Priority.MEDIUM, yesterday
                )
        );

        assertTrue(taskService.getTasks(list.getId()).isEmpty());
    }

    @Test
    void shouldReturnTasksOfRequestedList() {
        taskService.addTask(
                list.getId(), "Task 1", Priority.LOW, null
        );
        taskService.addTask(
                list.getId(), "Task 2", Priority.HIGH, null
        );

        assertEquals(2, taskService.getTasks(list.getId()).size());
    }

    @Test
    void shouldEditPendingTask() {
        Task task = taskService.addTask(
                list.getId(), "Old title", Priority.LOW, null
        );

        taskService.editTask(
                list.getId(),
                task.getId(),
                "New title",
                Priority.HIGH,
                LocalDate.now().plusDays(3).toString()
        );

        assertEquals("New title", task.getTitle().value());
        assertEquals(Priority.HIGH, task.getPriority());
        assertEquals(
                LocalDate.now().plusDays(3),
                task.getDueDate().orElseThrow().value()
        );
    }

    @Test
    void shouldRemoveDueDateWhenEditingWithBlankDate() {
        Task task = taskService.addTask(
                list.getId(),
                "Task",
                Priority.MEDIUM,
                LocalDate.now().plusDays(2).toString()
        );

        taskService.editTask(
                list.getId(), task.getId(), "Updated task",
                Priority.HIGH, null
        );

        assertTrue(task.getDueDate().isEmpty());
    }

    @Test
    void shouldNotPartiallyEditTaskWhenNewDateIsInvalid() {
        Task task = taskService.addTask(
                list.getId(), "Original", Priority.LOW, null
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> taskService.editTask(
                        list.getId(),
                        task.getId(),
                        "Changed",
                        Priority.HIGH,
                        LocalDate.now().minusDays(1).toString()
                )
        );

        assertEquals("Original", task.getTitle().value());
        assertEquals(Priority.LOW, task.getPriority());
    }

    @Test
    void shouldChangeTaskStatus() {
        Task task = taskService.addTask(
                list.getId(), "Task", Priority.MEDIUM, null
        );

        taskService.changeTaskStatus(
                list.getId(), task.getId(), TaskStatus.COMPLETED
        );

        assertEquals(TaskStatus.COMPLETED, task.getStatus());
    }

    @Test
    void shouldRejectChangingTaskToItsCurrentStatus() {
        Task task = taskService.addTask(
                list.getId(), "Task", Priority.MEDIUM, null
        );

        assertThrows(
                IllegalStateException.class,
                () -> taskService.changeTaskStatus(
                        list.getId(), task.getId(), TaskStatus.PENDING
                )
        );
    }

    @Test
    void shouldRejectEditingCompletedTask() {
        Task task = taskService.addTask(
                list.getId(), "Task", Priority.MEDIUM, null
        );
        taskService.changeTaskStatus(
                list.getId(), task.getId(), TaskStatus.COMPLETED
        );

        assertThrows(
                IllegalStateException.class,
                () -> taskService.editTask(
                        list.getId(), task.getId(),
                        "Changed", Priority.HIGH, null
                )
        );

        assertEquals("Task", task.getTitle().value());
        assertEquals(Priority.MEDIUM, task.getPriority());
    }

    @Test
    void shouldDeleteTask() {
        Task task = taskService.addTask(
                list.getId(), "Task", Priority.MEDIUM, null
        );

        taskService.deleteTask(list.getId(), task.getId());

        assertTrue(taskService.getTasks(list.getId()).isEmpty());
    }

    @Test
    void shouldRejectAccessToAnotherUsersList() {
        Task aliceTask = taskService.addTask(
                list.getId(), "Alice task", Priority.MEDIUM, null
        );

        auth.logout();
        auth.register("bob", "password123");
        auth.login("bob", "password123");

        assertThrows(
                IllegalArgumentException.class,
                () -> taskService.getTasks(list.getId())
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> taskService.deleteTask(list.getId(), aliceTask.getId())
        );
    }

    @Test
    void shouldReturnOverdueTasksInDueDateOrder() {
        Task laterOverdue = new Task(
                TaskId.generate(),
                new com.todolist.model.valueobject.TaskTitle("Later overdue"),
                Priority.HIGH,
                DueDate.parse(LocalDate.now().minusDays(2).toString())
        );

        Task earlierOverdue = new Task(
                TaskId.generate(),
                new com.todolist.model.valueobject.TaskTitle("Earlier overdue"),
                Priority.LOW,
                DueDate.parse(LocalDate.now().minusDays(5).toString())
        );

        var ownerId = auth.getCurrentUser().orElseThrow().getId();

taskRepository.save(ownerId, list.getId(), laterOverdue);
taskRepository.save(ownerId, list.getId(), earlierOverdue);

        List<TaskService.OverdueTask> overdue =
                taskService.getOverdueTasks();

        assertEquals(2, overdue.size());
        assertEquals(
                earlierOverdue.getId(),
                overdue.get(0).task().getId()
        );
        assertEquals(
                laterOverdue.getId(),
                overdue.get(1).task().getId()
        );
    }

    @Test
    void shouldExcludeCompletedTasksFromOverdueTasks() {
        Task task = new Task(
                TaskId.generate(),
                new com.todolist.model.valueobject.TaskTitle("Completed overdue"),
                Priority.HIGH,
                DueDate.parse(LocalDate.now().minusDays(2).toString())
        );

        task.changeStatus(TaskStatus.COMPLETED);
        var ownerId = auth.getCurrentUser().orElseThrow().getId();

taskRepository.save(ownerId, list.getId(), task);

        assertTrue(taskService.getOverdueTasks().isEmpty());
    }
}
