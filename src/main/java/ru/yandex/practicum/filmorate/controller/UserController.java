package ru.yandex.practicum.filmorate.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import ru.yandex.practicum.filmorate.dto.UserDTO;
import ru.yandex.practicum.filmorate.exception.EntityType;
import ru.yandex.practicum.filmorate.exception.NotFoundEntityException;
import ru.yandex.practicum.filmorate.model.User;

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
    public User createUser(@RequestBody UserDTO dto) {
        User user = User.of(getNextId(),
                dto.name(),
                dto.email(),
                dto.login(),
                dto.birthday());

        users.put(user.getId(), user);

        log.info("Created user {}", user);

        return user;
    }

    @PutMapping("/{id}")
    public User updateUser(@RequestBody UserDTO dto, @PathVariable Long id) {
        User user = getUser(id);

        user.updateUser(dto.name(), dto.email(), dto.login(), dto.birthday());

        log.info("Updated user {}", user);

        return users.put(user.getId(), user);
    }

}
