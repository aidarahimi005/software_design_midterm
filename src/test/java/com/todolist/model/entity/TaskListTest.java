package com.todolist.model.entity;

import com.todolist.model.enums.Priority;
import com.todolist.model.enums.TaskStatus;
import com.todolist.model.valueobject.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TaskListTest {

    private TaskList createList() {
        return new TaskList(
                ListId.generate(),
                new ListName("Work")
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
    void shouldStartEmpty() {
        TaskList list = createList();

        assertTrue(list.isEmpty());
        assertEquals(0, list.countPendingTasks());
    }

    @Test
    void shouldAddTask() {
        TaskList list = createList();
        Task task = createTask("Study");

        list.addTask(task);

        assertEquals(1, list.getTasks().size());
        assertFalse(list.isEmpty());
    }

    @Test
    void shouldCountOnlyPendingTasks() {
        TaskList list = createList();

        Task pending = createTask("Pending task");
        Task completed = createTask("Completed task");

        list.addTask(pending);
        list.addTask(completed);
        completed.changeStatus(TaskStatus.COMPLETED);

        assertEquals(1, list.countPendingTasks());
    }

    @Test
    void shouldRemoveTask() {
        TaskList list = createList();
        Task task = createTask("Study");

        list.addTask(task);
        list.removeTask(task);

        assertTrue(list.isEmpty());
    }

    @Test
    void shouldExposeTasksAsUnmodifiableCollection() {
        TaskList list = createList();
        list.addTask(createTask("Study"));

        assertThrows(
                UnsupportedOperationException.class,
                () -> list.getTasks().clear()
        );
    }
}
