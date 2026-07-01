package ru.practice.planner.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler
    public ResponseEntity<AppError> catchUnprocessableEntityException(UnprocessableEntityException e) {
        log.error("Business logic error: {}", e.getMessage());
        return new ResponseEntity<>(new AppError(HttpStatus.UNPROCESSABLE_ENTITY.value(),
                e.getMessage()), HttpStatus.UNPROCESSABLE_ENTITY);
    }
}
