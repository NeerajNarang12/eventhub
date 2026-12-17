package com.eventhub.repository;

import com.eventhub.entity.Event;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface EventRepository extends JpaRepository<Event, Long> {

    @Query("select e from Event e where lower(e.title) like lower(concat('%', :q, '%')) or lower(e.venue) like lower(concat('%', :q, '%'))")
    Page<Event> search(@Param("q") String q, Pageable pageable);

    /** Row lock (SELECT ... FOR UPDATE): concurrent bookings for one event queue up here. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Event e where e.id = :id")
    Optional<Event> findByIdForUpdate(@Param("id") Long id);

    /** Atomic increment used when a booking is cancelled. */
    @Modifying
    @Query("update Event e set e.availableSeats = e.availableSeats + :n where e.id = :id")
    int restoreSeats(@Param("id") Long id, @Param("n") int n);
}
