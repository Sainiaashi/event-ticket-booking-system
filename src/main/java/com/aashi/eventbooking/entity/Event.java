
package com.aashi.eventbooking.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "events",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_event_code",
            columnNames = "event_code"
        )
    }
)
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_code", nullable = false, unique = true)
    private String eventCode;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String venue;

    @Column(nullable = false)
    private String category;

    @Column(name = "date_time", nullable = false)
    private LocalDateTime dateTime;

    @Column(name = "ticket_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal ticketPrice;

    @Column(name = "available_seats", nullable = false)
    private Integer availableSeats;

    public Event() {}

    public Event(
            String eventCode,
            String name,
            String venue,
            String category,
            LocalDateTime dateTime,
            BigDecimal ticketPrice,
            Integer availableSeats) {
        this.eventCode = eventCode;
        this.name = name;
        this.venue = venue;
        this.category = category;
        this.dateTime = dateTime;
        this.ticketPrice = ticketPrice;
        this.availableSeats = availableSeats;
    }
    public void updateDetails(
        String eventCode,
        String name,
        String venue,
        String category,
        LocalDateTime dateTime,
        BigDecimal ticketPrice,
        Integer availableSeats) {

    this.eventCode = eventCode;
    this.name = name;
    this.venue = venue;
    this.category = category;
    this.dateTime = dateTime;
    this.ticketPrice = ticketPrice;
    this.availableSeats = availableSeats;
}

    public Long getId() { return id; }
    public String getEventCode() { return eventCode; }
    public String getName() { return name; }
    public String getVenue() { return venue; }
    public String getCategory() { return category; }
    public LocalDateTime getDateTime() { return dateTime; }
    public BigDecimal getTicketPrice() { return ticketPrice; }
    public Integer getAvailableSeats() { return availableSeats; }
    public void addSeats(Integer seats) {
    this.availableSeats += seats;
}
}
