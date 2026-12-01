package ru.yandex.practicum.filmorate.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record FilmUpdateDTO(
        @NotNull Long id,
        @NotBlank String name,
        @Size(max = 200) String description,
        @NotNull LocalDate releaseDate,
        @Positive int duration
) {
}
