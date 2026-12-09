package ru.yandex.practicum.filmorate.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import ru.yandex.practicum.filmorate.dto.UserDTO;
import ru.yandex.practicum.filmorate.dto.UserUpdateDTO;
import ru.yandex.practicum.filmorate.model.User;
import ru.yandex.practicum.filmorate.storage.InMemoryUserStorage;

import java.util.Collection;

@Slf4j
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {
    final InMemoryUserStorage userStorage;

    @GetMapping("/{userId}")
    private User getUser(@PathVariable Long userId) {
        log.info("Getting user with id: {}", userId);
        return userStorage.getUser(userId);
    }

    @PostMapping
    public User createUser(@Valid @RequestBody UserDTO dto) {
        User user = userStorage.addtUser(dto);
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
    public Collection<User> getUsers() {
        log.info("Getting all users");
        return userStorage.getUsers();
    }
}
