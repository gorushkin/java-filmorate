package ru.yandex.practicum.filmorate.validator;

import ru.yandex.practicum.filmorate.exception.EntityType;
import ru.yandex.practicum.filmorate.exception.FieldError;
import ru.yandex.practicum.filmorate.exception.ValidationException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class FilmValidator {
    private static final int MAX_DESCRIPTION_LENGTH = 200;
    private static final LocalDate MIN_RELEASE_DATE = LocalDate.of(1895, 12, 28);

    private FilmValidator() {
    }

    public static void validate(String name, String description, LocalDate releaseDate, int duration) {
        List<FieldError> errors = new ArrayList<>();

        if (name == null || name.isBlank()) {
            errors.add(new FieldError("name", "name is empty"));
        }

        if (description != null && description.length() > MAX_DESCRIPTION_LENGTH) {
            errors.add(new FieldError("description", "description is too long"));
        }

        if (releaseDate == null) {
            errors.add(new FieldError("releaseDate", "release date is missing"));
        } else if (releaseDate.isBefore(MIN_RELEASE_DATE)) {
            errors.add(new FieldError("releaseDate", "release date is before " + MIN_RELEASE_DATE));
        }

        if (duration <= 0) {
            errors.add(new FieldError("duration", "duration is zero"));
        }

        if (!errors.isEmpty()) {
            throw new ValidationException(errors, EntityType.FILM);
        }
    }
}
