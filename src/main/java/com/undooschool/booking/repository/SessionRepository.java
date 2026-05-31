package com.undooschool.booking.repository;

import com.undooschool.booking.model.Session;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SessionRepository extends JpaRepository<Session, Long> {

  List<Session> findByOffering_IdOrderByStartTimeAsc(Long offeringId);
}
