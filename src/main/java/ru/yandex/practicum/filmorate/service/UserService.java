package ru.yandex.practicum.filmorate.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.filmorate.model.User;
import ru.yandex.practicum.filmorate.storage.UserStorage;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {
    final UserStorage userStorage;

    public void addFriend(long userId1, long userId2) {
        User user1 = userStorage.getUser(userId1);
        User user2 = userStorage.getUser(userId2);
        user1.addFriend(user2.getId());
        user2.addFriend(user1.getId());
    }

    public void removeFriend(long userId1, long userId2) {
        User user1 = userStorage.getUser(userId1);
        User user2 = userStorage.getUser(userId2);
        user1.removeFriend(user2.getId());
        user2.removeFriend(user1.getId());
    }

    public List<User> getCommonFriends(long userId1, long userId2) {
        User user1 = userStorage.getUser(userId1);
        User user2 = userStorage.getUser(userId2);

        List<Long> user1FriendsIds = user1.getFriendsIds();
        List<Long> use2rFriendsIds = user2.getFriendsIds();

        return user1FriendsIds.stream()
                .filter(use2rFriendsIds::contains).map(userStorage::getUser).toList();
    }

    public List<User> getFriends(long userId) {
        User user = userStorage.getUser(userId);

        return user.getFriendsIds().stream().map(userStorage::getUser).toList();
    }
}
