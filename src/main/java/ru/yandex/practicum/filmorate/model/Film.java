package ru.yandex.practicum.filmorate.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.time.LocalDate;

/**
 * Film.
 */
@Data
@AllArgsConstructor()
public class Film {
    private long id;
    private String name;
    private String description;
    private LocalDate releaseDate;
    private int duration;

    public static Film of(long id, String name, String description, LocalDate releaseDate, int duration) {
        return new Film(id, name, description, releaseDate, duration);
    }

    public void updateFilm(String name, String description, LocalDate releaseDate, int duration) {
        setName(name);
        setDescription(description);
        setDuration(duration);
        setReleaseDate(releaseDate);
    }
}
