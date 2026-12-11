package ru.yandex.practicum.filmorate.storage;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.filmorate.dto.UserDTO;
import ru.yandex.practicum.filmorate.model.User;

import java.time.LocalDate;
import java.util.List;

public class InMemoryUserStorageTest {
    private final String email = "email@qwe.ru";
    private final String login = "login";
    private final String name = "name";
    private final LocalDate birthDate = LocalDate.now();
    private final UserDTO dto = new UserDTO(email, login, name, birthDate);

    @Test
    public void userCreateEmptyStorage() {
        InMemoryUserStorage inMemoryUserStorage = new InMemoryUserStorage();
        List<User> users = inMemoryUserStorage.getAllUsers();
        Assertions.assertTrue(users.isEmpty());
    }

    @Test
    public void shouldAddUser() {
        InMemoryUserStorage inMemoryUserStorage = new InMemoryUserStorage();
        User user = inMemoryUserStorage.addUser(dto);
        List<User> users = inMemoryUserStorage.getAllUsers();
        Assertions.assertFalse(users.isEmpty());
        Assertions.assertTrue(users.contains(user));
    }


    @Test
    public void shouldAddUsers() {
        InMemoryUserStorage inMemoryUserStorage = new InMemoryUserStorage();
        User user1 = inMemoryUserStorage.addUser(dto);
        User user2 = inMemoryUserStorage.addUser(dto);
        List<User> users = inMemoryUserStorage.getAllUsers();
        Assertions.assertFalse(users.isEmpty());
        Assertions.assertTrue(users.contains(user1));
        Assertions.assertTrue(users.contains(user2));
    }

    @Test
    public void shouldDeleteUser() {
        InMemoryUserStorage inMemoryUserStorage = new InMemoryUserStorage();
        User user1 = inMemoryUserStorage.addUser(dto);
        User user2 = inMemoryUserStorage.addUser(dto);

        List<User> usersBeforeDeleting = inMemoryUserStorage.getAllUsers();

        Assertions.assertTrue(usersBeforeDeleting.contains(user1));
        Assertions.assertTrue(usersBeforeDeleting.contains(user2));

        inMemoryUserStorage.deleteUserById(user1.getId());

        List<User> usersAfterDeleting = inMemoryUserStorage.getAllUsers();
        Assertions.assertFalse(usersAfterDeleting.contains(user1));
        Assertions.assertTrue(usersAfterDeleting.contains(user2));
    }
}
