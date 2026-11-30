package ru.yandex.practicum.filmorate.dto;

import java.time.LocalDate;

public record FilmDTO(
        String name,
        String description,
        LocalDate releaseDate,
        int duration) {
}