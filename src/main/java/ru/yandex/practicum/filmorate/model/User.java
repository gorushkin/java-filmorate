package ru.yandex.practicum.filmorate.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import ru.yandex.practicum.filmorate.exception.EntityType;
import ru.yandex.practicum.filmorate.exception.FieldError;
import ru.yandex.practicum.filmorate.exception.ValidationException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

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

    private static void validateEmail(String email, List<FieldError> errors) {
        if (email == null || email.isEmpty()) {
            errors.add(new FieldError("email", "email is empty"));
            return;
        }

        if (!email.contains("@")) {
            errors.add(new FieldError("email", "invalid email"));
        }
    }

    private static void validateLogin(String login, List<FieldError> errors) {
        if (login == null || login.isBlank()) {
            errors.add(new FieldError("login", "login is empty"));
            return;
        }

        if (login.contains(" ")) {
            errors.add(new FieldError("login", "invalid login"));
        }

    }

    private static void validateBirthday(LocalDate birthday, List<FieldError> errors) {
        if (birthday == null) {
            errors.add(new FieldError("birthday", "birthday is missing"));
        } else if (birthday.isAfter(LocalDate.now())) {
            errors.add(new FieldError("birthday", "birthday is in the future"));
        }
    }

    private static void validate(String email, String login, LocalDate birthday) {
        List<FieldError> errors = new ArrayList<>();

        validateEmail(email, errors);
        validateLogin(login, errors);
        validateBirthday(birthday, errors);

        if (!errors.isEmpty()) {
            throw new ValidationException(errors, EntityType.USER);
        }
    }

    public static User of(long id, String name, String email, String login, LocalDate birthday) {
        validate(email, login, birthday);

        return new User(id, email, login, getUsername(login, name), birthday);
    }

    public void updateUser(String name, String email, String login, LocalDate birthday) {
        validate(email, login, birthday);

        setName(getUsername(login, name));
        setEmail(email);
        setLogin(login);
        setBirthday(birthday);
    }
}
