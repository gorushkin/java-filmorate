package ru.yandex.practicum.filmorate.dto;

import java.time.LocalDate;

public record UserDTO(
        String email,
        String login,
        String name,
        LocalDate birthday
) {
}
