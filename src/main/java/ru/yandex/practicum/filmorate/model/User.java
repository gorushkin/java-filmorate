package ru.yandex.practicum.filmorate.model;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Data
@AllArgsConstructor()
public class User {
    private long id;
    private String email;
    private String login;
    private String name;
    private LocalDate birthday;
    private Set<Long> friends;

    private static String getUsername(String login, String name) {
        if (name == null || name.isBlank()) {
            return login;
        }

        return name;
    }

    public static User of(long id, String name, String email, String login, LocalDate birthday) {
        return new User(id, email, login, getUsername(login, name), birthday, new HashSet<>());
    }

    public void updateUser(String name, String email, String login, LocalDate birthday) {
        setName(getUsername(login, name));
        setEmail(email);
        setLogin(login);
        setBirthday(birthday);
    }

    public void addFriend(long friendId) {
        friends.add(friendId);
    }

    public void removeFriend(long friendId) {
        friends.remove(friendId);
    }

    public boolean hasFriend(User friend) {
        return friends.contains(friend.getId());
    }

    public List<Long> getFriendsIds() {
        return new ArrayList<>(friends);
    }
}
