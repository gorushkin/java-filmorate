package ru.yandex.practicum.filmorate.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import ru.yandex.practicum.filmorate.dto.UserDTO;
import ru.yandex.practicum.filmorate.dto.UserUpdateDTO;
import ru.yandex.practicum.filmorate.model.User;
import ru.yandex.practicum.filmorate.service.UserService;
import ru.yandex.practicum.filmorate.storage.UserStorage;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {
    final UserStorage userStorage;
    final UserService userService;

    @GetMapping("/{userId}")
    private User getUser(@PathVariable Long userId) {
        log.info("Getting user with id: {}", userId);
        return userStorage.getUser(userId);
    }

    @PostMapping
    public User createUser(@Valid @RequestBody UserDTO dto) {
        User user = userStorage.addUser(dto);
        log.info("Created user {}", user);
        return user;
    }

    @PutMapping
    public User updateUser(@Valid @RequestBody UserUpdateDTO dto) {
        User user = userStorage.updateUser(dto);
        log.info("Updated user {}", user);
        return user;
    }

    @GetMapping
    public List<User> getUsers() {
        log.info("Getting all users");
        return userStorage.getUsers();
    }

    @PutMapping("/{userId}/friends/{friendId}")
    public void addUserFriend(@PathVariable Long userId, @PathVariable Long friendId) {
        log.info("Adding friend {} to user {}", friendId, userId);
        userService.addFriend(userId, friendId);
    }

    @GetMapping("/{userId}/friends")
    public List<User> getUserFriends(@PathVariable Long userId) {
        log.info("Getting friends by user {}", userId);
        return userService.getFriends(userId);
    }
}
