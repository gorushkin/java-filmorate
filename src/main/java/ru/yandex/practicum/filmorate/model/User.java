package ru.yandex.practicum.filmorate.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.time.LocalDate;

@Data
@AllArgsConstructor()
public class User {
    private long id;
    private String email;
    private String login;
    private String name;
    private LocalDate birthday;

    private static String getUsername(String login, String name) {
        if (name == null || name.isBlank()) {
            return login;
        }

        return name;
    }

    public static User of(long id, String name, String email, String login, LocalDate birthday) {
        return new User(id, email, login, getUsername(login, name), birthday);
    }

    public void updateUser(String name, String email, String login, LocalDate birthday) {
        setName(getUsername(login, name));
        setEmail(email);
        setLogin(login);
        setBirthday(birthday);
    }
}
