package net.lisanza.dropunit.server.mappers;

import lombok.extern.slf4j.Slf4j;
import net.lisanza.dropunit.server.services.exceptions.DropUnitBadRequest;
import net.lisanza.dropunit.server.services.exceptions.DropUnitNotFound;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(DropUnitNotFound.class)
    public ResponseEntity<String> toResponse(final DropUnitNotFound exception) {
        // Initial status to internal server error
        HttpStatusCode status = HttpStatus.NOT_FOUND;
        String body = String.format("response: 404 Not Found >> exception \"%s\"", exception.getMessage());
        log.warn("Exception resulting in HTTP {}", status.value(), exception);
        return ResponseEntity.status(status)
                .contentType(MediaType.TEXT_PLAIN)
                .body(body);
    }

    @ExceptionHandler(DropUnitBadRequest.class)
    public ResponseEntity<String> toResponse(final DropUnitBadRequest exception) {
        // Initial status to internal server error
        HttpStatusCode status = HttpStatus.BAD_REQUEST;

        String body = String.format(
                "response: %d %s >> exception \"%s\"",
                status.value(),
                "bad request",
                exception.getMessage());

        log.warn("Exception resulting in HTTP {}", status.value(), exception);
        return ResponseEntity.status(status)
                .contentType(MediaType.TEXT_PLAIN)
                .body(body);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> toResponse(final Exception exception) {

        // Initial status to internal server error
        HttpStatusCode status = HttpStatus.INTERNAL_SERVER_ERROR;

        // Determine the more specific HTTP status
        if (exception instanceof ErrorResponse errorResponse) {
            status = errorResponse.getStatusCode();
        }

        HttpStatus httpStatus = HttpStatus.resolve(status.value());

        String reasonPhrase = httpStatus != null
                ? httpStatus.getReasonPhrase()
                : "Unknown status";

        String body = String.format(
                "response: %d %s >> exception \"%s\"",
                status.value(),
                reasonPhrase,
                exception.getMessage());

        log.warn("Exception resulting in HTTP {}", status.value(), exception);

        return ResponseEntity.status(status)
                .contentType(MediaType.TEXT_PLAIN)
                .body(body);
    }
}