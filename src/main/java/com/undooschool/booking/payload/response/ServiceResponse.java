package com.undooschool.booking.payload.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import java.util.List;
import java.util.stream.Collectors;
import lombok.Builder;
import lombok.Value;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;

@Value
@Builder
public class ServiceResponse<T> {

  boolean success;

  @JsonInclude(Include.NON_NULL)
  String message;

  @JsonInclude(Include.NON_NULL)
  T data;

  @JsonInclude(Include.NON_NULL)
  List<Error> errors;

  public static <T> ServiceResponse<T> ok(T data) {
    return ServiceResponse.<T>builder().success(true).data(data).build();
  }

  public static <T> ServiceResponse<T> ok(String message, T data) {
    return ServiceResponse.<T>builder().success(true).message(message).data(data).build();
  }

  public static ServiceResponse<Object> error(String message, List<Error> errors) {
    return ServiceResponse.builder().success(false).message(message).errors(errors).build();
  }

  public static ServiceResponse<Object> validationError(List<ObjectError> allErrors) {
    List<Error> errors =
        allErrors.stream()
            .map(
                e -> {
                  if (e instanceof FieldError fe) {
                    return Error.builder().field(fe.getField()).message(fe.getDefaultMessage()).build();
                  }
                  return Error.builder()
                      .field(e.getObjectName())
                      .message(e.getDefaultMessage())
                      .build();
                })
            .collect(Collectors.toList());
    return ServiceResponse.builder().success(false).message("Validation failed").errors(errors).build();
  }
}
