package ru.yandex.practicum.filmorate.service;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.filmorate.dto.UserDTO;
import ru.yandex.practicum.filmorate.dto.UserUpdateDTO;
import ru.yandex.practicum.filmorate.exception.NotFoundEntityException;
import ru.yandex.practicum.filmorate.model.User;
import ru.yandex.practicum.filmorate.storage.InMemoryUserStorage;
import ru.yandex.practicum.filmorate.storage.UserStorage;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;

public class UserServiceTest {
    private UserDTO getUserDTO(int index) {
        return new UserDTO(
                index + "@mail.com",
                "login" + index,
                "name" + index,
                LocalDate.of(2014, 11, 7)
        );
    }

    private List<UserDTO> getUsersDTO(int count) {
        List<UserDTO> userDTOS = new ArrayList<>();

        for (int i = 0; i < count; i++) {
            userDTOS.add(getUserDTO(i));
        }

        return userDTOS;
    }

    private UserStorage getStorage() {
        return new InMemoryUserStorage();
    }

    @Test
    void shouldReturnEmptyListWhenUserIsEmpty() {
        UserService userService = new UserService(getStorage());

        List<User> users = userService.getAllUsers();

        Assertions.assertTrue(users.isEmpty());
    }

    @Test
    void shouldReturnProperUserList() {
        UserService userService = new UserService(getStorage());

        List<UserDTO> userDTOS = getUsersDTO(5);

        List<User> createdUsers = userDTOS.stream().map(userService::createUser).toList();

        List<User> users = userService.getAllUsers();

        Assertions.assertFalse(users.isEmpty());
        Assertions.assertTrue(createdUsers.containsAll(users));
    }

    @Test
    void shouldReturnUserById() {
        UserService userService = new UserService(getStorage());

        List<UserDTO> userDTOS = getUsersDTO(5);

        List<User> createdUsers = userDTOS.stream().map(userService::createUser).toList();

        List<User> users = userService.getAllUsers();

        Assertions.assertFalse(users.isEmpty());
        Assertions.assertTrue(createdUsers.containsAll(users));
    }

    @Test
    void shouldRejectUserNotFound() {
        UserService userService = new UserService(getStorage());
        assertThrows(NotFoundEntityException.class, () -> userService.getUserById(1));
    }

    @Test
    void shouldUpdateUser() {
        UserService userService = new UserService(getStorage());

        String newName = "newName";

        User initialUser = userService.createUser(getUserDTO(0));
        Long initialId = initialUser.getId();
        String initialEmail = initialUser.getEmail();
        String initialLogin = initialUser.getLogin();
        LocalDate initialBirthday = initialUser.getBirthday();

        UserUpdateDTO userUpdateDTO = new UserUpdateDTO(
                initialUser.getId(),
                initialUser.getEmail(),
                initialUser.getLogin(),
                newName,
                initialUser.getBirthday());

        User updatedUser = userService.updateUser(userUpdateDTO);

        Assertions.assertNotNull(updatedUser);
        Assertions.assertEquals(initialId, updatedUser.getId());
        Assertions.assertEquals(newName, updatedUser.getName());
        Assertions.assertEquals(initialEmail, updatedUser.getEmail());
        Assertions.assertEquals(initialLogin, updatedUser.getLogin());
        Assertions.assertEquals(initialBirthday, updatedUser.getBirthday());

    }

    @Test
    void shouldRejectUserNotFoundDuringUpdatingIfUserNotExist() {
        UserService userService = new UserService(getStorage());

        UserDTO userDTO = getUserDTO(0);

        UserUpdateDTO userUpdateDTO = new UserUpdateDTO(1L,
                userDTO.email(),
                userDTO.login(),
                userDTO.name(),
                userDTO.birthday());

        assertThrows(NotFoundEntityException.class, () -> userService.updateUser(userUpdateDTO));
    }


    @Test
    public void shouldAddFriend() {
        UserStorage userStorage = getStorage();

        List<UserDTO> userDTOS = getUsersDTO(2);
        User user1 = userStorage.addUser(userDTOS.get(0));
        User user2 = userStorage.addUser(userDTOS.get(1));

        UserService userService = new UserService(userStorage);
        userService.addFriend(user1.getId(), user2.getId());

        Assertions.assertTrue(user1.getFriendsIds().contains(user2.getId()));
        Assertions.assertTrue(user2.getFriendsIds().contains(user1.getId()));
    }

    @Test
    public void shouldRemoveFriend() {
        UserStorage userStorage = getStorage();

        List<UserDTO> userDTOS = getUsersDTO(2);
        User user1 = userStorage.addUser(userDTOS.get(0));
        User user2 = userStorage.addUser(userDTOS.get(1));

        user1.addFriend(user2.getId());
        user2.addFriend(user1.getId());

        UserService userService = new UserService(userStorage);
        userService.removeFriend(user1.getId(), user2.getId());

        Assertions.assertFalse(user1.getFriendsIds().contains(user2.getId()));
        Assertions.assertFalse(user2.getFriendsIds().contains(user1.getId()));
    }

    @Test
    public void shouldGetUserFriends() {
        UserStorage userStorage = getStorage();

        List<UserDTO> userDTOS = getUsersDTO(5);

        User user = userStorage.addUser(userDTOS.get(0));

        User friend1 = userStorage.addUser(userDTOS.get(1));
        User friend2 = userStorage.addUser(userDTOS.get(2));
        User friend3 = userStorage.addUser(userDTOS.get(3));
        User friend4 = userStorage.addUser(userDTOS.get(4));

        UserService userService = new UserService(userStorage);

        User[] friendsToAdd = {friend1, friend2, friend3, friend4};

        for (User friend : friendsToAdd) {
            userService.addFriend(user.getId(), friend.getId());
        }

        List<User> friends = userService.getFriends(user.getId());

        for (User friend : friends) {
            Assertions.assertTrue(Arrays.asList(friendsToAdd).contains(friend));
        }

        Assertions.assertEquals(friends.size(), friendsToAdd.length);
    }

    @Test
    public void shouldReturnCommonFriends() {
        UserStorage userStorage = getStorage();

        List<UserDTO> userDTOS = getUsersDTO(6);

        User user1 = userStorage.addUser(userDTOS.get(0));
        User user2 = userStorage.addUser(userDTOS.get(1));

        User friend1 = userStorage.addUser(userDTOS.get(2));
        User friend2 = userStorage.addUser(userDTOS.get(3));
        User friend3 = userStorage.addUser(userDTOS.get(4));
        User friend4 = userStorage.addUser(userDTOS.get(5));

        User[] user1OnlyFriendsToAdd = new User[]{friend1};
        User[] user2OnlyFriendsToAdd = new User[]{friend4};
        User[] commonFriendsToAdd = new User[]{friend2, friend3};

        UserService userService = new UserService(userStorage);

        for (User friend : user1OnlyFriendsToAdd) {
            userService.addFriend(user1.getId(), friend.getId());
        }

        for (User friend : user2OnlyFriendsToAdd) {
            userService.addFriend(user2.getId(), friend.getId());
        }

        for (User friend : commonFriendsToAdd) {
            userService.addFriend(user1.getId(), friend.getId());
            userService.addFriend(user2.getId(), friend.getId());
        }

        List<User> commonFriends = userService.getCommonFriends(user1.getId(), user2.getId());

        for (User commonFriend : commonFriends) {
            Assertions.assertTrue(Arrays.asList(commonFriendsToAdd).contains(commonFriend));
        }

        Assertions.assertEquals(commonFriends.size(), commonFriendsToAdd.length);
    }
}
