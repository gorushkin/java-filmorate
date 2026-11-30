package ru.yandex.practicum.filmorate.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<ApiError<List<FieldError>>> handleValidationException(
            ValidationException e
    ) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
            .body(new ApiError<>(
                    e.getMessage(),
                    HttpStatus.BAD_REQUEST.value(),
                    e.errors
            ));
    }


    @ExceptionHandler(NotFoundEntityException.class)
    public ResponseEntity<ApiError<Void>> handleNotFoundException(
            NotFoundEntityException e
    ) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(new ApiError<>(
                        e.getMessage(),
                        HttpStatus.NOT_FOUND.value(),
                        null
                ));
    }
}
