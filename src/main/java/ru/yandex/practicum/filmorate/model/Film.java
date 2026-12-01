package ru.yandex.practicum.filmorate.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import ru.yandex.practicum.filmorate.exception.EntityType;
import ru.yandex.practicum.filmorate.exception.FieldError;
import ru.yandex.practicum.filmorate.exception.ValidationException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Film.
 */
@Data
@AllArgsConstructor()
public class Film {
    private static final int MAX_DESCRIPTION_LENGTH = 200;
    private static final LocalDate MIN_RELEASE_DATE = LocalDate.of(1895, 12, 28);
    private long id;
    private String name;
    private String description;
    private LocalDate releaseDate;
    private int duration;

    private static void validate(String name, String description, LocalDate releaseDate, int duration) {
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

    public static Film of(long id, String name, String description, LocalDate releaseDate, int duration) {
        validate(name, description, releaseDate, duration);

        return new Film(id, name, description, releaseDate, duration);
    }

    public void updateFilm(String name, String description, LocalDate releaseDate, int duration) {
        validate(name, description, releaseDate, duration);

        setName(name);
        setDescription(description);
        setDuration(duration);
        setReleaseDate(releaseDate);
    }
}
