package ru.yandex.practicum.filmorate.validator;

import ru.yandex.practicum.filmorate.exception.EntityType;
import ru.yandex.practicum.filmorate.exception.FieldError;
import ru.yandex.practicum.filmorate.exception.ValidationException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class UserValidator {
    private UserValidator() {
    }

    public static void validate(String email, String login, LocalDate birthday) {
        List<FieldError> errors = new ArrayList<>();

        validateEmail(email, errors);
        validateLogin(login, errors);
        validateBirthday(birthday, errors);

        if (!errors.isEmpty()) {
            throw new ValidationException(errors, EntityType.USER);
        }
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
}
