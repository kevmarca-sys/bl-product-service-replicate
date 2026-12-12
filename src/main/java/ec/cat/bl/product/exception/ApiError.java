package ec.cat.bl.product.exception;

import org.springframework.http.HttpStatus;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

/**
 * Formato de error común a los tres servicios (sección 4.3):
 * { "timestamp", "status", "error", "message", "path" }
 */
public record ApiError(String timestamp, int status, String error, String message, String path) {

    public static ApiError of(HttpStatus status, String message, String path) {
        return new ApiError(
                Instant.now().truncatedTo(ChronoUnit.SECONDS).toString(),
                status.value(),
                status.getReasonPhrase(),
                message,
                path);
    }
}
