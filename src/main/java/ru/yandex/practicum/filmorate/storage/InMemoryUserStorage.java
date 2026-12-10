package ru.yandex.practicum.filmorate.storage;

import org.springframework.stereotype.Component;
import ru.yandex.practicum.filmorate.dto.UserDTO;
import ru.yandex.practicum.filmorate.dto.UserUpdateDTO;
import ru.yandex.practicum.filmorate.exception.EntityType;
import ru.yandex.practicum.filmorate.exception.NotFoundEntityException;
import ru.yandex.practicum.filmorate.model.User;
import ru.yandex.practicum.filmorate.validator.UserValidator;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class InMemoryUserStorage implements UserStorage {
    private final Map<Long, User> users = new HashMap<>();

    @Override
    public User getUser(long id) {
        if (!users.containsKey(id)) {
            throw new NotFoundEntityException(EntityType.USER, id);
        }

        return users.get(id);
    }

    @Override
    public List<User> getUsers() {
        return new ArrayList<>(users.values());
    }

    @Override
    public User addUser(UserDTO dto) {
        UserValidator.validate(dto.email(), dto.login(), dto.birthday());
        User user = User.of(getNextId(), dto.name(), dto.email(), dto.login(), dto.birthday());
        users.put(user.getId(), user);
        return user;
    }

    @Override
    public User updateUser(UserUpdateDTO dto) {
        User user = getUser(dto.id());
        UserValidator.validate(dto.email(), dto.login(), dto.birthday());
        user.updateUser(dto.name(), dto.email(), dto.login(), dto.birthday());
        return user;
    }

    private long getNextId() {
        long currentMaxId = users.keySet().stream().mapToLong(id -> id).max().orElse(0);
        return ++currentMaxId;
    }
}
