package com.undooschool.booking.repository;

import com.undooschool.booking.model.Offering;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OfferingRepository extends JpaRepository<Offering, Long> {

  List<Offering> findByTeacherId(String teacherId);
}
