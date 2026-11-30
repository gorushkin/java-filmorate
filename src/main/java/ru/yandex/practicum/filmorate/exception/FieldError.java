package ru.yandex.practicum.filmorate.exception;

public record FieldError(
        String field,
        String message
) {}
