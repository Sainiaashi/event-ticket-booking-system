
package com.aashi.eventbooking.repository;

import com.aashi.eventbooking.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventRepository extends JpaRepository<Event, Long> {

    boolean existsByEventCode(String eventCode);
}
