
package com.aashi.eventbooking.repository;

import com.aashi.eventbooking.entity.Event;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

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
}
