
package com.aashi.eventbooking.repository;

import com.aashi.eventbooking.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import com.aashi.eventbooking.entity.Booking;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByUser_EmailOrderByBookingTimeDesc(String email);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
@Query("SELECT b FROM Booking b WHERE b.id = :id")
Optional<Booking> findByIdForUpdate(@Param("id") Long id);

boolean existsByEventId(Long eventId);
}
