package com.alexu.cse223.labyrinth.api;

import com.alexu.cse223.labyrinth.domain.adapter.UnknownMazeException;
import com.alexu.cse223.labyrinth.domain.creation.InvalidMazeException;
import com.alexu.cse223.labyrinth.domain.engine.GameOverException;
import com.alexu.cse223.labyrinth.domain.engine.IllegalMoveException;
import com.alexu.cse223.labyrinth.domain.repository.GameNotFoundException;
import com.alexu.cse223.labyrinth.domain.strategy.UnknownLevelException;
import java.time.Instant;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Translates domain and request-parsing exceptions into clean HTTP 400 / 404 / 409 JSON bodies.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handles illegal moves, unknown levels, invalid maze definitions, and malformed JSON bodies.
     *
     * @param ex the thrown exception
     * @return HTTP 400 Bad Request with structured {@link ApiErrorDto}
     */
    @ExceptionHandler({
            IllegalMoveException.class,
            UnknownLevelException.class,
            InvalidMazeException.class,
            IllegalArgumentException.class,
            HttpMessageNotReadableException.class
    })
    public ResponseEntity<ApiErrorDto> handleBadRequest(Exception ex) {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    /**
     * Handles requests referencing an unknown game id or maze id.
     *
     * @param ex the thrown exception
     * @return HTTP 404 Not Found with structured {@link ApiErrorDto}
     */
    @ExceptionHandler({GameNotFoundException.class, UnknownMazeException.class})
    public ResponseEntity<ApiErrorDto> handleNotFound(RuntimeException ex) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    /**
     * Handles move attempts on a game that has already been won or lost.
     *
     * @param ex the thrown exception
     * @return HTTP 409 Conflict with structured {@link ApiErrorDto}
     */
    @ExceptionHandler(GameOverException.class)
    public ResponseEntity<ApiErrorDto> handleConflict(GameOverException ex) {
        return build(HttpStatus.CONFLICT, ex.getMessage());
    }

    private ResponseEntity<ApiErrorDto> build(HttpStatus status, String message) {
        ApiErrorDto error = new ApiErrorDto(
                status.value(),
                status.getReasonPhrase(),
                message != null ? message : status.getReasonPhrase(),
                Instant.now()
        );
        return ResponseEntity.status(status).body(error);
    }
}