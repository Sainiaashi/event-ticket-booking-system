
package com.aashi.eventbooking.repository;

import com.aashi.eventbooking.entity.Event;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.math.BigDecimal;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import java.util.Optional;

public interface EventRepository extends JpaRepository<Event, Long> {

    boolean existsByEventCode(String eventCode);

    @Query("""
        SELECT e FROM Event e
        WHERE e.dateTime > :currentTime
        ORDER BY e.dateTime ASC
    """)
    Page<Event> findUpcomingEvents(
            @Param("currentTime") LocalDateTime currentTime,
            Pageable pageable
    );

@Query("""
    SELECT e FROM Event e
    WHERE e.dateTime > :currentTime
      AND (:name IS NULL OR LOWER(e.name) LIKE LOWER(CONCAT('%', :name, '%')))
      AND (:venue IS NULL OR LOWER(e.venue) LIKE LOWER(CONCAT('%', :venue, '%')))
      AND (:category IS NULL OR LOWER(e.category) LIKE LOWER(CONCAT('%', :category, '%')))
      AND (:dateFrom IS NULL OR e.dateTime >= :dateFrom)
      AND (:dateTo IS NULL OR e.dateTime <= :dateTo)
      AND (:minPrice IS NULL OR e.ticketPrice >= :minPrice)
      AND (:maxPrice IS NULL OR e.ticketPrice <= :maxPrice)
    ORDER BY e.dateTime ASC
""")
Page<Event> searchUpcomingEvents(
        @Param("name") String name,
        @Param("venue") String venue,
        @Param("category") String category,
        @Param("dateFrom") LocalDateTime dateFrom,
        @Param("dateTo") LocalDateTime dateTo,
        @Param("minPrice") BigDecimal minPrice,
        @Param("maxPrice") BigDecimal maxPrice,
        @Param("currentTime") LocalDateTime currentTime,
        Pageable pageable
);
boolean existsByEventCodeAndIdNot(String eventCode, Long id);

@Lock(LockModeType.PESSIMISTIC_WRITE)
@Query("SELECT e FROM Event e WHERE e.id = :id")
Optional<Event> findByIdForUpdate(@Param("id") Long id);
}
