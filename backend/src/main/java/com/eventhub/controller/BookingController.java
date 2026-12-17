package com.eventhub.controller;

import com.eventhub.dto.Dtos.*;
import com.eventhub.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController @RequestMapping("/api/bookings")
public class BookingController {
    private final BookingService service;
    public BookingController(BookingService service) { this.service = service; }

    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public BookingResponse book(@Valid @RequestBody BookingRequest r, Authentication auth) {
        return service.book(r.eventId(), r.quantity(), auth.getName());
    }

    @GetMapping("/my") public List<BookingResponse> mine(Authentication auth) { return service.mine(auth.getName()); }

    @DeleteMapping("/{id}") public BookingResponse cancel(@PathVariable Long id, Authentication auth) { return service.cancel(id, auth.getName()); }

    @GetMapping("/admin/all") @PreAuthorize("hasRole('ADMIN')") public List<BookingResponse> all() { return service.all(); }

    @GetMapping("/admin/stats") @PreAuthorize("hasRole('ADMIN')") public Stats stats() { return service.stats(); }
}
