package com.eventhub;

import com.eventhub.entity.Event;
import com.eventhub.entity.User;
import com.eventhub.exception.GlobalExceptionHandler.SoldOutException;
import com.eventhub.repository.EventRepository;
import com.eventhub.repository.UserRepository;
import com.eventhub.service.BookingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
class BookingConcurrencyTest {
    @Autowired BookingService bookingService;
    @Autowired EventRepository eventRepo;
    @Autowired UserRepository userRepo;

    @Test
    void fiftyUsersFightingForTenSeats_neverOversells() throws Exception {
        User u = new User();
        u.setName("Load"); u.setEmail("load@test.com"); u.setPassword("x"); u.setRole("USER");
        userRepo.save(u);

        Event e = new Event();
        e.setTitle("Concurrency Test"); e.setVenue("Test"); e.setEventDate(LocalDateTime.now().plusDays(1));
        e.setPrice(new BigDecimal("100.00")); e.setCapacity(10); e.setAvailableSeats(10);
        Long eventId = eventRepo.save(e).getId();

        int threads = 50;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch start = new CountDownLatch(1);
        AtomicInteger ok = new AtomicInteger(), soldOut = new AtomicInteger();
        List<Future<Void>> futures = new ArrayList<>();

        for (int i = 0; i < threads; i++) {
            futures.add(pool.submit(() -> {
                start.await();
                try { bookingService.book(eventId, 1, "load@test.com"); ok.incrementAndGet(); }
                catch (SoldOutException ex) { soldOut.incrementAndGet(); }
                return null;
            }));
        }
        start.countDown();
        for (Future<Void> f : futures) f.get(60, TimeUnit.SECONDS);
        pool.shutdown();

        assertEquals(10, ok.get());
        assertEquals(40, soldOut.get());
        assertEquals(0, eventRepo.findById(eventId).orElseThrow().getAvailableSeats());
    }
}
