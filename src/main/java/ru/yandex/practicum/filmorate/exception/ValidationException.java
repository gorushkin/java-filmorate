package ru.yandex.practicum.filmorate.exception;

import java.util.List;

public class ValidationException extends BaseException {
    List<FieldError> errors;

    public ValidationException(List<FieldError> errors, EntityType entity) {
        this(errors, "Validation failed in entity: " + entity);
    }

    public ValidationException(List<FieldError> errors, String message) {
        super(message);
        this.errors = errors;
    }
}
