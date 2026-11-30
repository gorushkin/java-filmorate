package ru.yandex.practicum.filmorate.controller;

import org.springframework.web.bind.annotation.*;
import ru.yandex.practicum.filmorate.dto.CreateUserDTO;
import ru.yandex.practicum.filmorate.dto.UpdateUserDTO;
import ru.yandex.practicum.filmorate.exception.NotFoundEntityException;
import ru.yandex.practicum.filmorate.model.User;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/users")
public class UserController {
    private final Map<Long, User> users = new HashMap<>();

    private User getUser(Long id) {
        if  (!users.containsKey(id)) {
            throw new NotFoundEntityException("User not found");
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
    public User createUser(@RequestBody CreateUserDTO dto) {
        User user = User.of(getNextId(),
                dto.name(),
                dto.email(),
                dto.login(),
                dto.birthday());

        users.put(user.getId(), user);

        return user;
    }

    @PutMapping
    public User updateUser(@RequestBody UpdateUserDTO dto) {
        User user = getUser(dto.id());
        return users.put(user.getId(), user);
    }

}
