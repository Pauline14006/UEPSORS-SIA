package com.uep.sors.exception;

import com.uep.sors.dto.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.web.WebProperties;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.util.StreamUtils;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;


/**
 * Turns every error into the same JSON shape { success, message, timestamp }.
 * Stack traces go to the (masked) log only, never to the user.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final String FALLBACK_404 = "<!DOCTYPE html><html><head><meta charset=\"UTF-8\">"
            + "<title>404 Not Found — UEP SORS</title></head><body style=\"font-family:sans-serif;text-align:center;padding:60px\">"
            + "<h1>404</h1><h2>Page Not Found</h2><p>The page you are looking for doesn't exist or has been moved.</p>"
            + "<a href=\"dashboard.html\">Go Back Home</a></body></html>";

    private final ResourceLoader resourceLoader;
    private final WebProperties webProperties;
    private volatile String notFoundPage;

    public GlobalExceptionHandler(ResourceLoader resourceLoader, WebProperties webProperties) {
        this.resourceLoader = resourceLoader;
        this.webProperties = webProperties;
    }

    @ExceptionHandler({RegistrationClosedException.class, DuplicateApplicationException.class,
            IllegalArgumentException.class})
    public ResponseEntity<ApiResponse<Object>> handleBusinessRule(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse<>(false, ex.getMessage()));
    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ApiResponse<Object>> handleNotFound(NotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse<>(false, ex.getMessage()));
    }

    /** Rejected form: one message per field (the first rule it broke), so the page can mark each field. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Object>> handleValidation(MethodArgumentNotValidException ex) {
        java.util.Map<String, String> errors = new java.util.LinkedHashMap<>();
        // An empty field breaks both "required" and format rules: show the "required" message for it.
        ex.getBindingResult().getFieldErrors().forEach(error -> {
            boolean required = "NotBlank".equals(error.getCode()) || "NotNull".equals(error.getCode());
            if (required) errors.put(error.getField(), error.getDefaultMessage());
            else errors.putIfAbsent(error.getField(), error.getDefaultMessage());
        });
        ApiResponse<Object> body = new ApiResponse<>(false, "Please fix the highlighted fields: "
                + String.join(", ", errors.values()) + ".");
        body.setErrors(errors);
        return ResponseEntity.badRequest().body(body);
    }

    @ExceptionHandler(FieldValidationException.class)
    public ResponseEntity<ApiResponse<Object>> handleFieldRule(FieldValidationException ex) {
        ApiResponse<Object> body = new ApiResponse<>(false, ex.getMessage());
        body.setErrors(java.util.Map.of(ex.getField(), ex.getMessage()));
        return ResponseEntity.badRequest().body(body);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse<Object>> handleUnreadable(HttpMessageNotReadableException ex) {
        return ResponseEntity.badRequest().body(new ApiResponse<>(false, "Request body is missing or malformed."));
    }

    /** Database constraint (FK or UNIQUE) rejected the write. */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiResponse<Object>> handleIntegrity(DataIntegrityViolationException ex) {
        log.warn("Data integrity violation: {}", ex.getMostSpecificCause().getMessage());
        return ResponseEntity.badRequest().body(new ApiResponse<>(false,
                "The request conflicts with existing data (duplicate or invalid reference)."));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<Object>> handleAccessDenied(AccessDeniedException ex) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth instanceof AnonymousAuthenticationToken) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ApiResponse<>(false, "Please log in first."));
        }
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(new ApiResponse<>(false, "You do not have permission to do this."));
    }

    /**
     * A file or page that does not exist (for example /favicon.ico): 404, not an "unexpected error".
     * A browser asking for a page gets the site's own 404 page; scripts and the API get JSON.
     */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<?> handleNotFound(NoResourceFoundException ex, HttpServletRequest request) {
        log.debug("Not found: {}", ex.getResourcePath());
        String accept = request.getHeader(HttpHeaders.ACCEPT);
        boolean browserPage = accept != null && accept.contains(MediaType.TEXT_HTML_VALUE)
                && !request.getRequestURI().startsWith("/api/");
        if (browserPage) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).contentType(MediaType.TEXT_HTML).body(notFoundPage());
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse<>(false, "Not found."));
    }

    /** The site's 404.html from the static folder, read once; a plain built-in page if it is missing. */
    private String notFoundPage() {
        if (notFoundPage == null) {
            String page = FALLBACK_404;
            for (String location : webProperties.getResources().getStaticLocations()) {
                Resource file = resourceLoader.getResource(location + (location.endsWith("/") ? "" : "/") + "404.html");
                try (InputStream in = file.getInputStream()) {
                    page = StreamUtils.copyToString(in, StandardCharsets.UTF_8);
                    break;
                } catch (IOException notThere) {
                    // try the next location
                }
            }
            notFoundPage = page;
        }
        return notFoundPage;
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Object>> handleUnexpected(Exception ex) {
        log.error("Unexpected error", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ApiResponse<>(false, "Something went wrong on our side. Please try again."));
    }
}
