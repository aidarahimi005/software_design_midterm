package com.todolist.model.entity;

import com.todolist.model.enums.Priority;
import com.todolist.model.enums.TaskStatus;
import com.todolist.model.valueobject.*;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class TaskTest {

    private Task createTask() {
        return new Task(
                TaskId.generate(),
                new TaskTitle("Study"),
                Priority.MEDIUM,
                new DueDate(LocalDate.now().plusDays(2))
        );
    }

    @Test
    void shouldStartAsPending() {
        Task task = createTask();
        assertEquals(TaskStatus.PENDING, task.getStatus());
    }

    @Test
    void shouldStoreInitialValues() {
        Task task = createTask();

        assertEquals("Study", task.getTitle().value());
        assertEquals(Priority.MEDIUM, task.getPriority());
        assertTrue(task.getDueDate().isPresent());
    }

    @Test
    void shouldEditPendingTask() {
        Task task = createTask();

        task.edit(
                new TaskTitle("Finish project"),
                Priority.HIGH,
                new DueDate(LocalDate.now().plusDays(5))
        );

        assertEquals("Finish project", task.getTitle().value());
        assertEquals(Priority.HIGH, task.getPriority());
        assertEquals(
                LocalDate.now().plusDays(5),
                task.getDueDate().orElseThrow().value()
        );
    }

    @Test
    void shouldAllowRemovingDueDate() {
        Task task = createTask();

        task.edit(
                new TaskTitle("Study"),
                Priority.LOW,
                null
        );

        assertTrue(task.getDueDate().isEmpty());
    }

    @Test
    void shouldRejectEditingCompletedTask() {
        Task task = createTask();
        task.changeStatus(TaskStatus.COMPLETED);

        assertThrows(
                IllegalStateException.class,
                () -> task.edit(
                        new TaskTitle("Changed"),
                        Priority.HIGH,
                        null
                )
        );
    }

    @Test
    void shouldRejectChangingToSameStatus() {
        Task task = createTask();
        assertThrows(
                IllegalStateException.class,
                () -> task.changeStatus(TaskStatus.PENDING)
        );
    }

    @Test
    void shouldAllowChangingStatusInBothDirections() {
        Task task = createTask();

        task.changeStatus(TaskStatus.COMPLETED);
        assertEquals(TaskStatus.COMPLETED, task.getStatus());

        task.changeStatus(TaskStatus.PENDING);
        assertEquals(TaskStatus.PENDING, task.getStatus());
    }
}




