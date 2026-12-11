package ru.yandex.practicum.filmorate.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.filmorate.dto.UserDTO;
import ru.yandex.practicum.filmorate.dto.UserUpdateDTO;
import ru.yandex.practicum.filmorate.exception.EntityType;
import ru.yandex.practicum.filmorate.exception.NotFoundEntityException;
import ru.yandex.practicum.filmorate.model.User;
import ru.yandex.practicum.filmorate.storage.UserStorage;
import ru.yandex.practicum.filmorate.validator.UserValidator;

import java.util.List;

@Service
public class UserService {
    private final UserStorage userStorage;

    @Autowired
    public UserService(UserStorage userStorage) {
        this.userStorage = userStorage;
    }

    public User createUser(UserDTO dto) {
        UserValidator.validate(dto.email(), dto.login(), dto.birthday());
        return userStorage.addUser(dto);
    }

    public User updateUser(UserUpdateDTO dto) {
        UserValidator.validate(dto.email(), dto.login(), dto.birthday());
        User user = getUserById(dto.id());
        return userStorage.updateUser(user, dto);
    }

    public List<User> getAllUsers() {
        return userStorage.getAllUsers();
    }

    public User getUserById(long id) {
        var user = userStorage.getUserById(id);

        if (user.isEmpty()) {
            throw new NotFoundEntityException(EntityType.USER, id);
        }

        return user.get();
    }

    public void addFriend(long userId1, long userId2) {
        User user1 = getUserById(userId1);
        User user2 = getUserById(userId2);
        user1.addFriend(user2.getId());
        user2.addFriend(user1.getId());
    }

    public void removeFriend(long userId1, long userId2) {
        User user1 = getUserById(userId1);
        User user2 = getUserById(userId2);
        user1.removeFriend(user2.getId());
        user2.removeFriend(user1.getId());
    }

    public List<User> getCommonFriends(long userId1, long userId2) {
        User user1 = getUserById(userId1);
        User user2 = getUserById(userId2);

        List<Long> user1FriendsIds = user1.getFriendsIds();
        List<Long> use2rFriendsIds = user2.getFriendsIds();

        return user1FriendsIds.stream()
                .filter(use2rFriendsIds::contains).map(this::getUserById).toList();
    }

    public List<User> getFriends(long userId) {
        User user = getUserById(userId);

        return user.getFriendsIds().stream().map(this::getUserById).toList();
    }
}
