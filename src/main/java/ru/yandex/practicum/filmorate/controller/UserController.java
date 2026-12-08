package ru.yandex.practicum.filmorate.controller;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import ru.yandex.practicum.filmorate.dto.UserDTO;
import ru.yandex.practicum.filmorate.dto.UserUpdateDTO;
import ru.yandex.practicum.filmorate.exception.EntityType;
import ru.yandex.practicum.filmorate.exception.NotFoundEntityException;
import ru.yandex.practicum.filmorate.model.User;
import ru.yandex.practicum.filmorate.validator.UserValidator;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/users")
public class UserController {
    private final Map<Long, User> users = new HashMap<>();

    private User getUser(Long id) {
        if  (!users.containsKey(id)) {
            throw new NotFoundEntityException(EntityType.USER, id);
        }

        return users.get(id);
    }

    private long getNextId() {
        long currentMaxId = users.keySet()
                .stream()
                .mapToLong(id -> id)
                .max()
                .orElse(0);

        return ++currentMaxId;
    }

    @PostMapping
    public User createUser(@Valid  @RequestBody UserDTO dto) {
        UserValidator.validate(dto.email(), dto.login(), dto.birthday());
        User user = User.of(getNextId(),
                dto.name(),
                dto.email(),
                dto.login(),
                dto.birthday());

        users.put(user.getId(), user);

        log.info("Created user {}", user);

        return user;
    }

    @PutMapping
    public User updateUser(@Valid @RequestBody UserUpdateDTO dto) {
        User user = getUser(dto.id());

        UserValidator.validate(dto.email(), dto.login(), dto.birthday());
        user.updateUser(dto.name(), dto.email(), dto.login(), dto.birthday());

        log.info("Updated user {}", user);

        return user;
    }

    @GetMapping
    public Collection<User> getUsers() {
        log.info("Getting all users");
        return users.values();
    }
}
