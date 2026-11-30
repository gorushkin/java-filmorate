package ru.yandex.practicum.filmorate.dto;

import java.time.LocalDate;

public record UpdateFilmDTO(
        long id,
        String name,
        String description,
        LocalDate releaseDate,
        int duration
) {
}
