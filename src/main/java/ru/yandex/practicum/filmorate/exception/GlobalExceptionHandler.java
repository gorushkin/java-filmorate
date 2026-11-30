package ru.yandex.practicum.filmorate.exception;

import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<ApiError<List<FieldError>>> handleValidationException(
            ValidationException e
    ) {
        log.error(e.getMessage());

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
            .body(new ApiError<>(
                    e.getMessage(),
                    e.errors
            ));
    }


    @ExceptionHandler(NotFoundEntityException.class)
    public ResponseEntity<ApiError<Void>> handleNotFoundException(
            NotFoundEntityException e
    ) {
        log.error(e.getMessage());

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(new ApiError<>(
                        e.getMessage(),
                        null
                ));
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ApiError<Void>> handleRuntimeException(
            RuntimeException e
    ) {
        log.error(e.getMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiError<>(
                "something went wrong",
                null
        ));
    }
}
