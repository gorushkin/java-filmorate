package ru.yandex.practicum.filmorate.validator;

import org.junit.jupiter.api.Test;
import ru.yandex.practicum.filmorate.exception.ValidationException;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class UserValidatorTest {
    private static final LocalDate VALID_BIRTHDAY = LocalDate.of(1970, 1, 1);

    @Test
    void shouldAcceptBirthdayToday() {
        assertDoesNotThrow(() -> UserValidator.validate("user@example.com", "login", LocalDate.now()));
    }

    @Test
    void shouldRejectInvalidUserData() {
        assertThrows(ValidationException.class,
                () -> UserValidator.validate("invalidEmail", "login", VALID_BIRTHDAY));
        assertThrows(ValidationException.class,
                () -> UserValidator.validate("", "login", VALID_BIRTHDAY));
        assertThrows(ValidationException.class,
                () -> UserValidator.validate("user@example.com", "", VALID_BIRTHDAY));
        assertThrows(ValidationException.class,
                () -> UserValidator.validate("user@example.com", "login with spaces", VALID_BIRTHDAY));
        assertThrows(ValidationException.class,
                () -> UserValidator.validate("user@example.com", "login", LocalDate.now().plusDays(1)));
    }
}
