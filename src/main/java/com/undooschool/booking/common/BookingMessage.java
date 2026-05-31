package com.undooschool.booking.common;

public enum BookingMessage {
  OFFERING_CREATED("Offering created successfully."),
  OFFERING_FETCHED("Offerings fetched successfully."),
  SESSION_ADDED("Session added successfully."),
  SESSIONS_FETCHED("Sessions fetched successfully."),
  BOOKING_CREATED("Offering booked successfully."),
  BOOKINGS_FETCHED("Bookings fetched successfully."),
  RESOURCE_NOT_FOUND("The requested resource was not found."),
  BOOKING_CONFLICT("This offering conflicts with an existing booking."),
  VALIDATION_FAILED("Validation failed. Please check the request."),
  INVALID_REQUEST_BODY("Invalid request body."),
  MISSING_PARAMETER("Missing required request parameter."),
  INTERNAL_ERROR("Oops! Something went wrong. Please try again later.");

  private final String message;

  BookingMessage(String message) {
    this.message = message;
  }

  public String getMessage() {
    return message;
  }
}
