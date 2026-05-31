package com.undooschool.booking.exception;

import com.undooschool.booking.common.BookingMessage;
import com.undooschool.booking.payload.response.Error;
import com.undooschool.booking.payload.response.ServiceResponse;
import java.util.Collections;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(ResourceNotFoundException.class)
  @ResponseStatus(HttpStatus.NOT_FOUND)
  public ResponseEntity<ServiceResponse<Object>> handleResourceNotFound(ResourceNotFoundException ex) {
    log.warn("Resource not found: {}", ex.getMessage());
    return ResponseEntity.status(HttpStatus.NOT_FOUND)
        .body(
            ServiceResponse.error(
                BookingMessage.RESOURCE_NOT_FOUND.getMessage(),
                Collections.singletonList(
                    Error.builder().errorCode("RESOURCE_NOT_FOUND").message(ex.getMessage()).build())));
  }

  @ExceptionHandler(BookingConflictException.class)
  @ResponseStatus(HttpStatus.CONFLICT)
  public ResponseEntity<ServiceResponse<Object>> handleBookingConflict(BookingConflictException ex) {
    log.warn("Booking conflict: {}", ex.getMessage());
    return ResponseEntity.status(HttpStatus.CONFLICT)
        .body(
            ServiceResponse.error(
                BookingMessage.BOOKING_CONFLICT.getMessage(),
                Collections.singletonList(
                    Error.builder().errorCode("BOOKING_CONFLICT").message(ex.getMessage()).build())));
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public ResponseEntity<ServiceResponse<Object>> handleValidation(MethodArgumentNotValidException ex) {
    log.error("Validation failed: {}", ex.getMessage());
    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body(
            ServiceResponse.error(
                BookingMessage.VALIDATION_FAILED.getMessage(),
                ex.getAllErrors().stream()
                    .map(
                        err -> {
                          String field =
                              err instanceof org.springframework.validation.FieldError
                                  ? ((org.springframework.validation.FieldError) err).getField()
                                  : null;
                          return Error.builder()
                              .field(field)
                              .errorCode("VALIDATION_ERROR")
                              .message(err.getDefaultMessage())
                              .build();
                        })
                    .collect(java.util.stream.Collectors.toList())));
  }

  @ExceptionHandler(HttpMessageNotReadableException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public ResponseEntity<ServiceResponse<Object>> handleUnreadableMessage(HttpMessageNotReadableException ex) {
    log.error("Invalid JSON payload: {}", ex.getMessage());
    String detail = ex.getMostSpecificCause() != null ? ex.getMostSpecificCause().getMessage() : ex.getMessage();
    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body(
            ServiceResponse.error(
                BookingMessage.INVALID_REQUEST_BODY.getMessage(),
                Collections.singletonList(Error.builder().errorCode("INVALID_JSON").message(detail).build())));
  }

  @ExceptionHandler(MissingServletRequestParameterException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public ResponseEntity<ServiceResponse<Object>> handleMissingParam(MissingServletRequestParameterException ex) {
    log.error("Missing parameter: {}", ex.getParameterName());
    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body(
            ServiceResponse.error(
                BookingMessage.MISSING_PARAMETER.getMessage(),
                Collections.singletonList(
                    Error.builder()
                        .field(ex.getParameterName())
                        .errorCode("MISSING_PARAMETER")
                        .message(
                            String.format(
                                "Missing required parameter '%s' of type %s",
                                ex.getParameterName(), ex.getParameterType()))
                        .build())));
  }

  @ExceptionHandler(RuntimeException.class)
  @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
  public ResponseEntity<ServiceResponse<Object>> handleRuntime(RuntimeException ex) {
    log.error("Internal server error: {}", ex.getMessage(), ex);
    return ResponseEntity.internalServerError()
        .body(
            ServiceResponse.error(
                BookingMessage.INTERNAL_ERROR.getMessage(),
                Collections.singletonList(
                    Error.builder().errorCode("INTERNAL_ERROR").message(ex.getMessage()).build())));
  }
}
