package uao.edu.co.scouts_project.badge.config;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.Optional;

@RestControllerAdvice(basePackages = "uao.edu.co.scouts_project.badge")
public class BadgeExceptionHandler {

    public record ApiError(String timestamp, int status, String error, String message, String path) {}

    private ResponseEntity<ApiError> build(HttpStatus status, String msg, String path) {
        var body = new ApiError(Instant.now().toString(), status.value(), status.getReasonPhrase(), msg, path);
        return ResponseEntity.status(status).body(body);
    }

    @ExceptionHandler(java.util.NoSuchElementException.class)
    public ResponseEntity<ApiError> onNotFound(java.util.NoSuchElementException ex, HttpServletRequest req) {
        return build(HttpStatus.NOT_FOUND, Optional.ofNullable(ex.getMessage()).orElse("Resource not found"), req.getRequestURI());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> onDataIntegrity(DataIntegrityViolationException ex, HttpServletRequest req) {
        return build(HttpStatus.CONFLICT, Optional.ofNullable(ex.getMostSpecificCause()).map(Throwable::getMessage).orElse("Data integrity violation"), req.getRequestURI());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> onInvalidBody(MethodArgumentNotValidException ex, HttpServletRequest req) {
        String msg = ex.getBindingResult().getFieldErrors().stream().map(fe -> fe.getField() + ": " + fe.getDefaultMessage()).findFirst().orElse("Invalid request body");
        return build(HttpStatus.BAD_REQUEST, msg, req.getRequestURI());
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ApiError> onRSE(ResponseStatusException ex, HttpServletRequest req) {
        return build(HttpStatus.valueOf(ex.getStatusCode().value()), Optional.ofNullable(ex.getReason()).orElse("Business error"), req.getRequestURI());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> onGeneric(Exception ex, HttpServletRequest req) {
        return build(HttpStatus.INTERNAL_SERVER_ERROR, Optional.ofNullable(ex.getMessage()).orElse("Internal server error"), req.getRequestURI());
    }
}
