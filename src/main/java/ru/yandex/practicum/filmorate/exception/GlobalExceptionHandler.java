package ru.yandex.practicum.filmorate.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.List;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError<Void>> handleUnreadableRequest(HttpMessageNotReadableException e) {
        log.warn("Invalid request body: {}", e.getMessage());

        return ResponseEntity.badRequest().body(new ApiError<>("Invalid request body", null));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiError<List<FieldError>>> handleInvalidParameter(
            MethodArgumentTypeMismatchException e
    ) {
        log.warn("Invalid request parameter {}: {}", e.getName(), e.getValue());

        return ResponseEntity.badRequest().body(new ApiError<>(
                "Invalid request parameter: " + e.getName(),
                List.of(new FieldError(e.getName(), "Invalid value"))
        ));
    }

    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<ApiError<List<FieldError>>> handleValidationException(
            ValidationException e
    ) {
        log.error("{}: {}", e.getMessage(), e.errors);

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
                "Something went wrong",
                null
        ));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError<List<FieldError>>> handleDtoValidation(
            MethodArgumentNotValidException e
    ) {
        List<FieldError> errors = e.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> new FieldError(
                        error.getField(),
                        error.getDefaultMessage()
                ))
                .toList();

        log.error("{}: {}", e.getMessage(), errors);

        ApiError<List<FieldError>> response =
                new ApiError<>("Validation failed", errors);

        return ResponseEntity.badRequest().body(response);
    }
}
