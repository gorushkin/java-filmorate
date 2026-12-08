package ru.yandex.practicum.filmorate.exception;

import java.util.List;

public class ValidationException extends BaseException {
    List<FieldError> errors;

    public ValidationException(List<FieldError> errors, EntityType entity) {
        super("Validation failed in entity: " + entity);
        this.errors = errors;
    }
}
