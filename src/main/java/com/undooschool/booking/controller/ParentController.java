package com.undooschool.booking.controller;

import com.undooschool.booking.common.BookingConstants;
import com.undooschool.booking.common.BookingMessage;
import com.undooschool.booking.dto.request.BookOfferingRequest;
import com.undooschool.booking.payload.response.ServiceResponse;
import com.undooschool.booking.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(BookingConstants.API_V1 + "/parent")
@CrossOrigin("*")
@RequiredArgsConstructor
public class ParentController {

  private final BookingService bookingService;

  @GetMapping("/offerings")
  public ResponseEntity<ServiceResponse<Object>> getAvailableOfferings(
      @RequestParam String parentTimeZone) {
    return ResponseEntity.ok(
        ServiceResponse.ok(
            BookingMessage.OFFERING_FETCHED.getMessage(),
            bookingService.getAvailableOfferings(parentTimeZone)));
  }

  @PostMapping("/offerings/{offeringId}/book")
  public ResponseEntity<ServiceResponse<Object>> bookOffering(
      @PathVariable Long offeringId, @Valid @RequestBody BookOfferingRequest request) {
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(
            ServiceResponse.ok(
                BookingMessage.BOOKING_CREATED.getMessage(),
                bookingService.bookOffering(offeringId, request)));
  }

  @GetMapping("/bookings")
  public ResponseEntity<ServiceResponse<Object>> getParentBookings(
      @RequestParam String parentId, @RequestParam String parentTimeZone) {
    return ResponseEntity.ok(
        ServiceResponse.ok(
            BookingMessage.BOOKINGS_FETCHED.getMessage(),
            bookingService.getParentBookings(parentId, parentTimeZone)));
  }
}
