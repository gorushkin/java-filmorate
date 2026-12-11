package ru.yandex.practicum.filmorate.controller;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.yandex.practicum.filmorate.dto.UserDTO;
import ru.yandex.practicum.filmorate.dto.UserUpdateDTO;
import ru.yandex.practicum.filmorate.model.User;
import ru.yandex.practicum.filmorate.service.UserService;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/users")
public class UserController {
    private final UserService userService;

    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/{userId}")
    private User getUser(@PathVariable Long userId) {
        log.info("Getting user with id: {}", userId);
        return userService.getUserById(userId);
    }

    @PostMapping
    public User createUser(@Valid @RequestBody UserDTO dto) {
        User user = userService.createUser(dto);
        log.info("Created user {}", user);
        return user;
    }

    @PutMapping
    public User updateUser(@Valid @RequestBody UserUpdateDTO dto) {
        User user = userService.updateUser(dto);
        log.info("Updated user {}", user);
        return user;
    }

    @GetMapping
    public List<User> getAllUser() {
        log.info("Getting all users");
        return userService.getAllUsers();
    }

    @PutMapping("/{userId}/friends/{friendId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void addUserFriend(@PathVariable Long userId, @PathVariable Long friendId) {
        log.info("Adding friend {} to user {}", friendId, userId);
        userService.addFriend(userId, friendId);
    }

    @GetMapping("/{userId}/friends")
    public List<User> getUserFriends(@PathVariable Long userId) {
        log.info("Getting friends by user {}", userId);
        return userService.getFriends(userId);
    }

    @DeleteMapping("/{userId}/friends/{friendId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeUserFriend(@PathVariable Long userId, @PathVariable Long friendId) {
        log.info("Remove friend {} to user {}", friendId, userId);
        userService.removeFriend(userId, friendId);
    }

    @GetMapping("/{userId}/friends/common/{otherId}")
    public List<User> getCommonFriends(@PathVariable Long userId, @PathVariable Long otherId) {
        log.info("Getting common friends by user {}", userId);
        return userService.getCommonFriends(userId, otherId);
    }
}
