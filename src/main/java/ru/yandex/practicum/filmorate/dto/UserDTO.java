package ru.yandex.practicum.filmorate.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Email;

import java.time.LocalDate;

public record UserDTO(
        @Email
        @NotBlank String email,
        @NotBlank  String login,
        String name,
        @NotNull LocalDate birthday
) {
}
