package ru.yandex.practicum.filmorate;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.filmorate.dto.UserDTO;
import ru.yandex.practicum.filmorate.model.User;
import ru.yandex.practicum.filmorate.storage.InMemoryUserStorage;

import java.time.LocalDate;
import java.util.List;

public class InMemoryUserStorageTest {
    private final String email = "email@qwe.ru";
    private final String login = "login";
    private final String name = "name";
    private final LocalDate birthDate = LocalDate.now();
    private final UserDTO dto = new UserDTO(email, login, name, birthDate);

    @Test
    public void userStorage() {
        InMemoryUserStorage inMemoryUserStorage = new InMemoryUserStorage();
        List<User> users = inMemoryUserStorage.getUsers();
        Assertions.assertTrue(users.isEmpty());
    }

    @Test
    public void shouldAddUser() {
        InMemoryUserStorage inMemoryUserStorage = new InMemoryUserStorage();
        User user = inMemoryUserStorage.addUser(dto);
        List<User> users = inMemoryUserStorage.getUsers();
        Assertions.assertFalse(users.isEmpty());
        Assertions.assertTrue(inMemoryUserStorage.getUsers().contains(user));
    }


    @Test
    public void shouldAddUsers() {
        InMemoryUserStorage inMemoryUserStorage = new InMemoryUserStorage();
        User user1 = inMemoryUserStorage.addUser(dto);
        User user2 = inMemoryUserStorage.addUser(dto);
        List<User> users = inMemoryUserStorage.getUsers();
        Assertions.assertFalse(users.isEmpty());

        Assertions.assertTrue(inMemoryUserStorage.getUsers().contains(user1));
        Assertions.assertTrue(inMemoryUserStorage.getUsers().contains(user2));
    }
}
