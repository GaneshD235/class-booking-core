package com.undooschool.booking.service;

import com.undooschool.booking.dto.request.BookOfferingRequest;
import com.undooschool.booking.dto.response.BookingResponse;
import com.undooschool.booking.dto.response.OfferingResponse;
import com.undooschool.booking.exception.BookingConflictException;
import com.undooschool.booking.exception.ResourceNotFoundException;
import com.undooschool.booking.model.Booking;
import com.undooschool.booking.model.Offering;
import com.undooschool.booking.model.Session;
import com.undooschool.booking.model.Status;
import com.undooschool.booking.repository.BookingRepository;
import com.undooschool.booking.repository.OfferingRepository;
import com.undooschool.booking.repository.SessionRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BookingService {

  private final BookingRepository bookingRepository;
  private final OfferingRepository offeringRepository;
  private final SessionRepository sessionRepository;
  private final OfferingService offeringService;

  @Transactional(readOnly = true)
  public List<OfferingResponse> getAvailableOfferings(String viewerTimeZone) {
    return offeringRepository.findAll().stream()
        .map(
            offering -> {
              List<Session> sessions =
                  sessionRepository.findByOffering_IdOrderByStartTimeAsc(offering.getId());
              return offeringService.toOfferingResponse(offering, sessions, viewerTimeZone);
            })
        .toList();
  }

  @Transactional
  public BookingResponse bookOffering(Long offeringId, BookOfferingRequest request) {
    Offering offering =
        offeringRepository
            .findById(offeringId)
            .orElseThrow(
                () -> new ResourceNotFoundException("Offering not found with id: " + offeringId));

    // acquire pessimistic write lock on parent's existing bookings to prevent concurrent conflicts
    bookingRepository.findByParentIdForUpdate(request.getParentId());

    if (bookingRepository.existsByParentIdAndOffering_Id(request.getParentId(), offeringId)) {
      throw new BookingConflictException("You have already booked this offering.");
    }

    if (bookingRepository.existsConflict(request.getParentId(), offeringId)) {
      throw new BookingConflictException(
          "One or more sessions in this offering conflict with your existing bookings.");
    }

    Booking booking = new Booking();
    booking.setParentId(request.getParentId());
    booking.setOffering(offering);
    booking.setStatus(Status.CONFIRMED);

    return toBookingResponse(bookingRepository.save(booking), request.getParentTimeZone());
  }

  @Transactional(readOnly = true)
  public List<BookingResponse> getParentBookings(String parentId, String parentTimeZone) {
    return bookingRepository.findByParentId(parentId).stream()
        .map(booking -> toBookingResponse(booking, parentTimeZone))
        .toList();
  }

  private BookingResponse toBookingResponse(Booking booking, String viewerTimeZone) {
    List<Session> sessions =
        sessionRepository.findByOffering_IdOrderByStartTimeAsc(booking.getOffering().getId());
    OfferingResponse offeringResponse =
        offeringService.toOfferingResponse(booking.getOffering(), sessions, viewerTimeZone);

    BookingResponse response = new BookingResponse();
    response.setId(booking.getId());
    response.setParentId(booking.getParentId());
    response.setOffering(offeringResponse);
    response.setStatus(booking.getStatus().name());
    response.setBookedAt(booking.getBookedAt() != null ? booking.getBookedAt().toString() : null);
    return response;
  }
}
