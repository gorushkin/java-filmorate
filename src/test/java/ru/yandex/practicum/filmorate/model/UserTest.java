package ru.yandex.practicum.filmorate.model;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

public class UserTest {
    private final Long id = 1L;
    private final String name = "ivan";
    private final String email = "qwe@rt.y";
    private final String login = "ivan";
    private final LocalDate birthDate = LocalDate.of(1980, 1, 1);

    private User getUser() {
        return User.of(id, name, email, login, birthDate);
    }

    private User getFriend() {
        return User.of(2L, "Maria", "m@m.m", "m", birthDate);
    }

    @Test
    void shouldCreateUser() {
        User user = User.of(id, name, email, login, birthDate);

        Assertions.assertNotNull(user);
        Assertions.assertEquals(id, user.getId());
        Assertions.assertEquals(name, user.getName());
        Assertions.assertEquals(email, user.getEmail());
        Assertions.assertEquals(login, user.getLogin());
        Assertions.assertEquals(birthDate, user.getBirthday());
    }

    @Test
    void shouldUpdateUser() {
        User user = getUser();

        String newName = "Maria";

        user.updateUser(newName, email, login, birthDate);
        Assertions.assertEquals(newName, user.getName());
        Assertions.assertEquals(email, user.getEmail());
        Assertions.assertEquals(login, user.getLogin());
        Assertions.assertEquals(birthDate, user.getBirthday());
    }

    @Test
    void shouldAddFriendToUser() {
        User user = getUser();
        User friend = getFriend();
        user.addFriend(friend.getId());

        Assertions.assertTrue(user.hasFriend(friend));
    }

    @Test
    void shouldRemoveFriendFromUser() {
        User user = getUser();

        User friend = getFriend();
        user.addFriend(friend.getId());
        user.removeFriend(friend.getId());

        Assertions.assertFalse(user.hasFriend(friend));
    }
}
