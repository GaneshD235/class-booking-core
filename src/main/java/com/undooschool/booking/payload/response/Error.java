package com.undooschool.booking.payload.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class Error {

  @JsonInclude(Include.NON_NULL)
  String field;

  @JsonInclude(Include.NON_NULL)
  String message;

  @JsonInclude(Include.NON_NULL)
  String errorCode;
}
