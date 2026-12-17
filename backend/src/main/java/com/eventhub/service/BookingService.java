package com.eventhub.service;

import com.eventhub.dto.Dtos.*;
import com.eventhub.entity.Booking;
import com.eventhub.entity.Event;
import com.eventhub.entity.User;
import com.eventhub.exception.GlobalExceptionHandler.NotFoundException;
import com.eventhub.exception.GlobalExceptionHandler.SoldOutException;
import com.eventhub.repository.BookingRepository;
import com.eventhub.repository.EventRepository;
import com.eventhub.repository.UserRepository;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;

@Service
public class BookingService {
    private final BookingRepository bookings;
    private final EventRepository events;
    private final UserRepository users;

    public BookingService(BookingRepository bookings, EventRepository events, UserRepository users) {
        this.bookings = bookings; this.events = events; this.users = users;
    }

    /** Locks the event row first, so two requests can never both take the last seat. */
    @Transactional
    public BookingResponse book(Long eventId, int qty, String email) {
        Event event = events.findByIdForUpdate(eventId).orElseThrow(() -> new NotFoundException("Event not found"));
        if (event.getAvailableSeats() < qty) {
            throw new SoldOutException("Only " + event.getAvailableSeats() + " seat(s) left");
        }
        User user = users.findByEmail(email).orElseThrow(() -> new NotFoundException("User not found"));
        event.setAvailableSeats(event.getAvailableSeats() - qty);

        Booking b = new Booking();
        b.setUser(user); b.setEvent(event); b.setQuantity(qty);
        b.setTotalPrice(event.getPrice().multiply(BigDecimal.valueOf(qty)));
        b.setStatus("CONFIRMED");
        return BookingResponse.from(bookings.save(b));
    }

    @Transactional
    public BookingResponse cancel(Long bookingId, String email) {
        Booking b = bookings.findById(bookingId).orElseThrow(() -> new NotFoundException("Booking not found"));
        if (!b.getUser().getEmail().equals(email)) throw new AccessDeniedException("Not your booking");
        if (!"CONFIRMED".equals(b.getStatus())) throw new IllegalArgumentException("Booking is already cancelled");
        b.setStatus("CANCELLED");
        bookings.saveAndFlush(b);
        events.restoreSeats(b.getEvent().getId(), b.getQuantity());
        return BookingResponse.from(b);
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> mine(String email) {
        return bookings.findByUserEmailOrderByCreatedAtDesc(email).stream().map(BookingResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> all() {
        return bookings.findAll(Sort.by(Sort.Direction.DESC, "createdAt")).stream().map(BookingResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public Stats stats() {
        return new Stats(bookings.countByStatus("CONFIRMED"), bookings.countByStatus("CANCELLED"), bookings.revenue());
    }
}
