package com.undooschool.booking.service;

import com.undooschool.booking.common.TimeZoneUtils;
import com.undooschool.booking.dto.request.AddSessionRequest;
import com.undooschool.booking.dto.request.CreateCourseRequest;
import com.undooschool.booking.dto.request.CreateOfferingRequest;
import com.undooschool.booking.dto.response.OfferingResponse;
import com.undooschool.booking.dto.response.SessionResponse;
import com.undooschool.booking.exception.ResourceNotFoundException;
import com.undooschool.booking.model.Course;
import com.undooschool.booking.model.Offering;
import com.undooschool.booking.model.Session;
import com.undooschool.booking.repository.CourseRepository;
import com.undooschool.booking.repository.OfferingRepository;
import com.undooschool.booking.repository.SessionRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OfferingService {

  private final CourseRepository courseRepository;
  private final OfferingRepository offeringRepository;
  private final SessionRepository sessionRepository;

  @Transactional
  public Course createCourse(CreateCourseRequest request) {
    Course course = new Course();
    course.setName(request.getName());
    course.setDescription(request.getDescription());
    return courseRepository.save(course);
  }

  @Transactional
  public OfferingResponse createOffering(CreateOfferingRequest request) {
    Course course =
        courseRepository
            .findById(request.getCourseId())
            .orElseThrow(
                () ->
                    new ResourceNotFoundException(
                        "Course not found with id: " + request.getCourseId()));

    Offering offering = new Offering();
    offering.setCourse(course);
    offering.setTeacherId(request.getTeacherId());
    offering.setTitle(request.getTitle());
    offering.setDescription(request.getDescription());
    offering.setTimeZone(request.getTimeZone());

    return toOfferingResponse(offeringRepository.save(offering), List.of(), offering.getTimeZone());
  }

  @Transactional
  public SessionResponse addSession(Long offeringId, AddSessionRequest request) {
    Offering offering =
        offeringRepository
            .findById(offeringId)
            .orElseThrow(
                () -> new ResourceNotFoundException("Offering not found with id: " + offeringId));

    Session session = new Session();
    session.setOffering(offering);
    session.setTeacherId(offering.getTeacherId());
    session.setStartTime(TimeZoneUtils.toUtcInstant(request.getStartTime(), offering.getTimeZone()));
    session.setEndTime(TimeZoneUtils.toUtcInstant(request.getEndTime(), offering.getTimeZone()));

    return toSessionResponse(sessionRepository.save(session), offering.getTimeZone());
  }

  @Transactional(readOnly = true)
  public List<OfferingResponse> getTeacherOfferings(String teacherId) {
    return offeringRepository.findByTeacherId(teacherId).stream()
        .map(
            offering -> {
              List<Session> sessions =
                  sessionRepository.findByOffering_IdOrderByStartTimeAsc(offering.getId());
              return toOfferingResponse(offering, sessions, offering.getTimeZone());
            })
        .toList();
  }

  public OfferingResponse toOfferingResponse(
      Offering offering, List<Session> sessions, String viewerTimeZone) {
    OfferingResponse response = new OfferingResponse();
    response.setId(offering.getId());
    response.setCourseId(offering.getCourse().getId());
    response.setTeacherId(offering.getTeacherId());
    response.setTitle(offering.getTitle());
    response.setDescription(offering.getDescription());
    response.setTimeZone(offering.getTimeZone());
    response.setSessions(sessions.stream().map(s -> toSessionResponse(s, viewerTimeZone)).toList());
    return response;
  }

  public SessionResponse toSessionResponse(Session session, String viewerTimeZone) {
    SessionResponse response = new SessionResponse();
    response.setId(session.getId());
    response.setStartTime(TimeZoneUtils.toZonedString(session.getStartTime(), viewerTimeZone));
    response.setEndTime(TimeZoneUtils.toZonedString(session.getEndTime(), viewerTimeZone));
    return response;
  }
}
