package ru.yandex.practicum.filmorate.dto;

import java.time.LocalDate;

public record UpdateUserDTO(
        long id,
        String email,
        String login,
        String name,
        LocalDate birthday
) {
}
