package ru.yandex.practicum.filmorate.exception;

public record ApiError<T>(
        String message,
        int status,
        T details
) {}
