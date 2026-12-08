package ru.yandex.practicum.filmorate.validator;

import org.junit.jupiter.api.Test;
import ru.yandex.practicum.filmorate.exception.ValidationException;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FilmValidatorTest {
    private static final LocalDate VALID_RELEASE_DATE = LocalDate.of(2006, 6, 3);

    @Test
    void shouldAcceptBoundaryValues() {
        assertDoesNotThrow(() -> FilmValidator.validate(
                "Film", "x".repeat(200), LocalDate.of(1895, 12, 28), 1));
    }

    @Test
    void shouldRejectInvalidFilmData() {
        assertThrows(ValidationException.class,
                () -> FilmValidator.validate("", "Description", VALID_RELEASE_DATE, 15));
        assertThrows(ValidationException.class,
                () -> FilmValidator.validate("Film", "x".repeat(201), VALID_RELEASE_DATE, 15));
        assertThrows(ValidationException.class,
                () -> FilmValidator.validate("Film", "Description", LocalDate.of(1895, 12, 27), 15));
        assertThrows(ValidationException.class,
                () -> FilmValidator.validate("Film", "Description", VALID_RELEASE_DATE, 0));
    }
}
