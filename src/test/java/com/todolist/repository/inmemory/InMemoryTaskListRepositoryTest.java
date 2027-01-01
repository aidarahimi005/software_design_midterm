package com.todolist.repository.inmemory;

import com.todolist.model.entity.TaskList;
import com.todolist.model.entity.User;
import com.todolist.model.valueobject.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryTaskListRepositoryTest {

    private InMemoryUserRepository userRepository;
    private InMemoryTaskListRepository listRepository;
    private User firstUser;
    private User secondUser;

    @BeforeEach
    void setUp() {
        userRepository = new InMemoryUserRepository();
        listRepository = new InMemoryTaskListRepository(userRepository);

        firstUser = createUser("aida");
        secondUser = createUser("other");

        userRepository.save(firstUser);
        userRepository.save(secondUser);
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

    @Test
    void shouldSaveAndFindListByOwner() {
        TaskList list = createList("Work");

        listRepository.save(firstUser.getId(), list);

        assertEquals(
                list,
                listRepository.findByIdAndOwnerId(
                        list.getId(), firstUser.getId()
                ).orElseThrow()
        );
    }

    @Test
    void shouldReturnAllListsOfOwner() {
        TaskList first = createList("Work");
        TaskList second = createList("Personal");

        listRepository.save(firstUser.getId(), first);
        listRepository.save(firstUser.getId(), second);

        List<TaskList> lists =
                listRepository.findAllByOwnerId(firstUser.getId());

        assertEquals(2, lists.size());
        assertTrue(lists.containsAll(List.of(first, second)));
    }

    @Test
    void shouldReturnEmptyListWhenOwnerHasNoLists() {
        assertTrue(
                listRepository.findAllByOwnerId(secondUser.getId()).isEmpty()
        );
    }

    @Test
    void shouldReturnEmptyWhenListDoesNotExist() {
        assertTrue(
                listRepository.findByIdAndOwnerId(
                        ListId.generate(), firstUser.getId()
                ).isEmpty()
        );
    }

    @Test
    void shouldPreventAccessToAnotherUsersList() {
        TaskList list = createList("Private");

        listRepository.save(firstUser.getId(), list);

        assertTrue(
                listRepository.findByIdAndOwnerId(
                        list.getId(), secondUser.getId()
                ).isEmpty()
        );
    }

    @Test
    void shouldDeleteOwnedList() {
        TaskList list = createList("Work");
        listRepository.save(firstUser.getId(), list);

        assertTrue(
                listRepository.delete(list.getId(), firstUser.getId())
        );

        assertTrue(
                listRepository.findByIdAndOwnerId(
                        list.getId(), firstUser.getId()
                ).isEmpty()
        );
    }

    @Test
    void shouldNotDeleteAnotherUsersList() {
        TaskList list = createList("Private");
        listRepository.save(firstUser.getId(), list);

        assertFalse(
                listRepository.delete(list.getId(), secondUser.getId())
        );

        assertTrue(
                listRepository.findByIdAndOwnerId(
                        list.getId(), firstUser.getId()
                ).isPresent()
        );
    }

    @Test
    void shouldRejectNullArgumentsWhenSaving() {
        TaskList list = createList("Work");

        assertThrows(
                IllegalArgumentException.class,
                () -> listRepository.save(null, list)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> listRepository.save(firstUser.getId(), null)
        );
    }

    @Test
    void shouldRejectNullArgumentsWhenSearching() {
        assertThrows(
                IllegalArgumentException.class,
                () -> listRepository.findByIdAndOwnerId(
                        null, firstUser.getId()
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> listRepository.findByIdAndOwnerId(
                        ListId.generate(), null
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> listRepository.findAllByOwnerId(null)
        );
    }

    @Test
    void shouldRejectNullArgumentsWhenDeleting() {
        assertThrows(
                IllegalArgumentException.class,
                () -> listRepository.delete(null, firstUser.getId())
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> listRepository.delete(ListId.generate(), null)
        );
    }
}
