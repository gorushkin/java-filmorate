package ru.yandex.practicum.filmorate.exception;

public record ApiError<T>(
        String message,
        T details
) {}
