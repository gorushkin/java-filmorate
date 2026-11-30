package ru.yandex.practicum.filmorate.dto;

import java.time.LocalDate;

public record CreateFilmDTO(
        String name,
        String description,
        LocalDate releaseDate,
        int duration) {
}