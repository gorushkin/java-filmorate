package ru.yandex.practicum.filmorate.dto;

import java.time.LocalDate;

public record CreateUserDTO(
        String email,
        String login,
        String name,
        LocalDate birthday
) {
}
