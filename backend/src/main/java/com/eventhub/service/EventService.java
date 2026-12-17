package com.eventhub.service;

import com.eventhub.dto.Dtos.*;
import com.eventhub.entity.Event;
import com.eventhub.exception.GlobalExceptionHandler.NotFoundException;
import com.eventhub.repository.EventRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EventService {
    private final EventRepository repo;
    public EventService(EventRepository repo) { this.repo = repo; }

    @Transactional(readOnly = true)
    public Page<EventResponse> list(String q, int page, int size) {
        return repo.search(q, PageRequest.of(page, Math.min(size, 50), Sort.by("eventDate"))).map(EventResponse::from);
    }

    @Transactional(readOnly = true)
    public EventResponse get(Long id) { return EventResponse.from(find(id)); }

    @Transactional
    public EventResponse create(EventRequest r) {
        Event e = new Event();
        apply(e, r);
        e.setAvailableSeats(r.capacity());
        return EventResponse.from(repo.save(e));
    }

    @Transactional
    public EventResponse update(Long id, EventRequest r) {
        Event e = find(id);
        int sold = e.getCapacity() - e.getAvailableSeats();
        if (r.capacity() < sold) throw new IllegalArgumentException("Capacity can't be below tickets already sold (" + sold + ")");
        apply(e, r);
        e.setAvailableSeats(r.capacity() - sold);
        return EventResponse.from(e);
    }

    private void apply(Event e, EventRequest r) {
        e.setTitle(r.title()); e.setDescription(r.description()); e.setVenue(r.venue());
        e.setEventDate(r.eventDate()); e.setPrice(r.price()); e.setCapacity(r.capacity());
    }

    private Event find(Long id) { return repo.findById(id).orElseThrow(() -> new NotFoundException("Event not found")); }
}
