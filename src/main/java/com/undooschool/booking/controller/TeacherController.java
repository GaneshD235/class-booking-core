package com.undooschool.booking.controller;

import com.undooschool.booking.common.BookingConstants;
import com.undooschool.booking.common.BookingMessage;
import com.undooschool.booking.dto.request.AddSessionRequest;
import com.undooschool.booking.dto.request.CreateCourseRequest;
import com.undooschool.booking.dto.request.CreateOfferingRequest;
import com.undooschool.booking.payload.response.ServiceResponse;
import com.undooschool.booking.service.OfferingService;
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
@RequestMapping(BookingConstants.API_V1 + "/teacher")
@CrossOrigin("*")
@RequiredArgsConstructor
public class TeacherController {

  private final OfferingService offeringService;

  @PostMapping("/courses")
  public ResponseEntity<ServiceResponse<Object>> createCourse(
      @Valid @RequestBody CreateCourseRequest request) {
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(
            ServiceResponse.ok(
                BookingMessage.OFFERING_CREATED.getMessage(),
                offeringService.createCourse(request)));
  }

  @PostMapping("/offerings")
  public ResponseEntity<ServiceResponse<Object>> createOffering(
      @Valid @RequestBody CreateOfferingRequest request) {
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(
            ServiceResponse.ok(
                BookingMessage.OFFERING_CREATED.getMessage(),
                offeringService.createOffering(request)));
  }

  @PostMapping("/offerings/{offeringId}/sessions")
  public ResponseEntity<ServiceResponse<Object>> addSession(
      @PathVariable Long offeringId, @Valid @RequestBody AddSessionRequest request) {
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(
            ServiceResponse.ok(
                BookingMessage.SESSION_ADDED.getMessage(),
                offeringService.addSession(offeringId, request)));
  }

  @GetMapping("/offerings")
  public ResponseEntity<ServiceResponse<Object>> getTeacherOfferings(
      @RequestParam String teacherId) {
    return ResponseEntity.ok(
        ServiceResponse.ok(
            BookingMessage.OFFERING_FETCHED.getMessage(),
            offeringService.getTeacherOfferings(teacherId)));
  }
}
