package com.alexu.cse223.labyrinth.api;

import java.time.Instant;

/**
 * Structured JSON error response returned instead of raw stack traces.
 *
 * @param status    HTTP status code (e.g. 400, 404, 409)
 * @param error     short HTTP reason phrase (e.g. "Bad Request", "Not Found", "Conflict")
 * @param message   human-readable explanation of what went wrong
 * @param timestamp UTC time when the error occurred
 */
public record ApiErrorDto(int status, String error, String message, Instant timestamp) {
}