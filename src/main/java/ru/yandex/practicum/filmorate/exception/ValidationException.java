package ru.yandex.practicum.filmorate.exception;

import java.util.List;

public class ValidationException extends BaseException {
    List<FieldError> errors;

    public ValidationException(List<FieldError> errors) {
        super("Validation failed");
        this.errors = errors;
    }
}
