package com.eventhub.dto;

import com.eventhub.entity.Booking;
import com.eventhub.entity.Event;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Dtos {
    public record RegisterRequest(@NotBlank String name, @NotBlank @Email String email, @NotBlank @Size(min = 6) String password) {}
    public record LoginRequest(@NotBlank String email, @NotBlank String password) {}
    public record AuthResponse(String token, String name, String role) {}

    public record EventRequest(@NotBlank String title, String description, @NotBlank String venue,
                               @NotNull @Future LocalDateTime eventDate,
                               @NotNull @DecimalMin("0.0") BigDecimal price, @Min(1) int capacity) {}

    public record EventResponse(Long id, String title, String description, String venue, LocalDateTime eventDate,
                                BigDecimal price, int capacity, int availableSeats) {
        public static EventResponse from(Event e) {
            return new EventResponse(e.getId(), e.getTitle(), e.getDescription(), e.getVenue(), e.getEventDate(),
                    e.getPrice(), e.getCapacity(), e.getAvailableSeats());
        }
    }

    public record BookingRequest(@NotNull Long eventId, @Min(1) @Max(10) int quantity) {}

    public record BookingResponse(Long id, Long eventId, String eventTitle, String userEmail, int quantity,
                                  BigDecimal totalPrice, String status, LocalDateTime createdAt) {
        public static BookingResponse from(Booking b) {
            return new BookingResponse(b.getId(), b.getEvent().getId(), b.getEvent().getTitle(), b.getUser().getEmail(),
                    b.getQuantity(), b.getTotalPrice(), b.getStatus(), b.getCreatedAt());
        }
    }

    public record Stats(long confirmed, long cancelled, BigDecimal revenue) {}
}
