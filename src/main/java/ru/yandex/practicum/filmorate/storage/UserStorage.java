package ru.yandex.practicum.filmorate.storage;

import ru.yandex.practicum.filmorate.dto.UserDTO;
import ru.yandex.practicum.filmorate.dto.UserUpdateDTO;
import ru.yandex.practicum.filmorate.model.User;

import java.util.List;
import java.util.Optional;

public interface UserStorage {
    Optional<User> getUserById(long id);

    List<User> getAllUsers();

    User addUser(UserDTO dto);

    User updateUser(User user, UserUpdateDTO dto);

    void deleteUserById(long id);
}
