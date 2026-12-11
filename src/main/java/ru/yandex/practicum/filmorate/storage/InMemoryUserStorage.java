package ru.yandex.practicum.filmorate.storage;

import org.springframework.stereotype.Component;
import ru.yandex.practicum.filmorate.dto.UserDTO;
import ru.yandex.practicum.filmorate.dto.UserUpdateDTO;
import ru.yandex.practicum.filmorate.model.User;

import java.util.*;

@Component
public class InMemoryUserStorage implements UserStorage {
    private final Map<Long, User> users = new HashMap<>();

    @Override
    public Optional<User> getUserById(long id) {
        return Optional.ofNullable(users.get(id));
    }

    @Override
    public List<User> getAllUsers() {
        return new ArrayList<>(users.values());
    }

    @Override
    public User addUser(UserDTO dto) {
        User user = User.of(getNextId(), dto.name(), dto.email(), dto.login(), dto.birthday());
        users.put(user.getId(), user);
        return user;
    }

    @Override
    public User updateUser(User user, UserUpdateDTO dto) {
        user.updateUser(dto.name(), dto.email(), dto.login(), dto.birthday());
        return user;
    }

    @Override
    public void deleteUserById(long id) {
        users.remove(id);
    }

    private long getNextId() {
        long currentMaxId = users.keySet().stream().mapToLong(id -> id).max().orElse(0);
        return ++currentMaxId;
    }
}
