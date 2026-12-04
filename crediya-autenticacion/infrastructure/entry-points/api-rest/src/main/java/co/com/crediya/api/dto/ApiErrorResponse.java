package co.com.crediya.api.dto;

import java.time.Instant;
import java.util.List;

/**
 * Formato único de error que recibe quien usa la API (nunca un stacktrace).
 */
public record ApiErrorResponse(
        String timestamp,
        int status,
        String error,
        String message,
        List<String> details
) {
    public static ApiErrorResponse of(int status, String error, String message, List<String> details) {
        return new ApiErrorResponse(Instant.now().toString(), status, error, message, details);
    }
}
