package com.undooschool.booking.repository;

import com.undooschool.booking.model.Booking;
import jakarta.persistence.LockModeType;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BookingRepository extends JpaRepository<Booking, Long> {

  List<Booking> findByParentId(String parentId);

  boolean existsByParentIdAndOffering_Id(String parentId, Long offeringId);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("SELECT b FROM Booking b WHERE b.parentId = :parentId")
  List<Booking> findByParentIdForUpdate(@Param("parentId") String parentId);

  @Query(
      "SELECT CASE WHEN COUNT(s1) > 0 THEN true ELSE false END "
          + "FROM Session s1 "
          + "WHERE s1.offering IN (SELECT b.offering FROM Booking b WHERE b.parentId = :parentId) "
          + "AND EXISTS ("
          + "  SELECT s2 FROM Session s2 "
          + "  WHERE s2.offering.id = :offeringId "
          + "  AND s1.startTime < s2.endTime "
          + "  AND s1.endTime > s2.startTime"
          + ")")
  boolean existsConflict(@Param("parentId") String parentId, @Param("offeringId") Long offeringId);
}
