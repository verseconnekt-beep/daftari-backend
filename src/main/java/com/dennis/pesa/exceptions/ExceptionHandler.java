package com.dennis.pesa.exceptions;

import com.dennis.pesa.api.ApiErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;

import java.util.Date;

@ControllerAdvice
public class ExceptionHandler {
    @org.springframework.web.bind.annotation.ExceptionHandler(NotFoundException.class)
    public ResponseEntity<?> handleNotFoundException(NotFoundException ex, HttpServletRequest request) {
        if (isAuthRequest(request)) {
            ErrorObject errorObject = new ErrorObject();

            errorObject.setStatusCode(HttpStatus.NOT_FOUND.value());
            errorObject.setMessage(ex.getMessage());
            errorObject.setTimestamp(new Date());

            return new ResponseEntity<>(errorObject, HttpStatus.NOT_FOUND);
        }

        return new ResponseEntity<>(
                ApiErrorResponse.builder()
                        .status(HttpStatus.NOT_FOUND.value())
                        .message(ex.getMessage())
                        .data(null)
                        .build(),
                HttpStatus.NOT_FOUND
        );
    }

    @org.springframework.web.bind.annotation.ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<?> handleBadRequest(IllegalArgumentException ex, HttpServletRequest request) {
        if (isAuthRequest(request)) {
            ErrorObject errorObject = new ErrorObject();
            errorObject.setStatusCode(HttpStatus.BAD_REQUEST.value());
            errorObject.setMessage(ex.getMessage());
            errorObject.setTimestamp(new Date());
            return new ResponseEntity<>(errorObject, HttpStatus.BAD_REQUEST);
        }

        return new ResponseEntity<>(
                ApiErrorResponse.builder()
                        .status(HttpStatus.BAD_REQUEST.value())
                        .message(ex.getMessage())
                        .data(null)
                        .build(),
                HttpStatus.BAD_REQUEST
        );
    }

    @org.springframework.web.bind.annotation.ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<?> handleConfigError(IllegalStateException ex, HttpServletRequest request) {
        if (isAuthRequest(request)) {
            ErrorObject errorObject = new ErrorObject();
            errorObject.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            errorObject.setMessage(ex.getMessage());
            errorObject.setTimestamp(new Date());
            return new ResponseEntity<>(errorObject, HttpStatus.INTERNAL_SERVER_ERROR);
        }

        return new ResponseEntity<>(
                ApiErrorResponse.builder()
                        .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                        .message(ex.getMessage())
                        .data(null)
                        .build(),
                HttpStatus.INTERNAL_SERVER_ERROR
        );
    }

    @org.springframework.web.bind.annotation.ExceptionHandler(ForbiddenException.class)
    public ResponseEntity<?> handleForbiddenException(ForbiddenException ex, HttpServletRequest request) {
        if (isAuthRequest(request)) {
            ErrorObject errorObject = new ErrorObject();

            errorObject.setStatusCode(HttpStatus.FORBIDDEN.value());
            errorObject.setMessage(ex.getMessage());
            errorObject.setTimestamp(new Date());

            return new ResponseEntity<>(errorObject, HttpStatus.FORBIDDEN);
        }

        return new ResponseEntity<>(
                ApiErrorResponse.builder()
                        .status(HttpStatus.FORBIDDEN.value())
                        .message(ex.getMessage())
                        .data(null)
                        .build(),
                HttpStatus.FORBIDDEN
        );
    }

    @org.springframework.web.bind.annotation.ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleUnexpectedException(Exception ex, HttpServletRequest request) {
        if (isAuthRequest(request)) {
            ErrorObject errorObject = new ErrorObject();
            errorObject.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            errorObject.setMessage(ex.getMessage());
            errorObject.setTimestamp(new Date());
            return new ResponseEntity<>(errorObject, HttpStatus.INTERNAL_SERVER_ERROR);
        }

        return new ResponseEntity<>(
                ApiErrorResponse.builder()
                        .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                        .message(ex.getMessage())
                        .data(null)
                        .build(),
                HttpStatus.INTERNAL_SERVER_ERROR
        );
    }

    private boolean isAuthRequest(HttpServletRequest request) {
        String uri = request.getRequestURI();
        return uri != null && uri.startsWith("/api/auth");
    }
}
