package com.eventhub;

import com.eventhub.entity.Event;
import com.eventhub.entity.User;
import com.eventhub.repository.EventRepository;
import com.eventhub.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Creates a demo admin (admin@eventhub.com / admin123) and sample events on first run. */
@Component
public class DataSeeder implements CommandLineRunner {
    private final UserRepository users;
    private final EventRepository events;
    private final PasswordEncoder encoder;

    public DataSeeder(UserRepository users, EventRepository events, PasswordEncoder encoder) {
        this.users = users; this.events = events; this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        if (!users.existsByEmail("admin@eventhub.com")) {
            User a = new User();
            a.setName("Admin"); a.setEmail("admin@eventhub.com"); a.setPassword(encoder.encode("admin123")); a.setRole("ADMIN");
            users.save(a);
        }
        if (events.count() == 0) {
            add("Indie Rock Night", "Three bands, one stage.", "Hard Rock Cafe, Pune", 30, "799.00", 120);
            add("Stand-up Comedy Live", "An evening of stand-up.", "Phoenix Marketcity, Pune", 45, "499.00", 80);
            add("Tech Meetup: Spring Boot", "Talks and networking.", "Hinjewadi Tech Park", 20, "0.00", 5);
        }
    }

    private void add(String t, String d, String v, int days, String price, int cap) {
        Event e = new Event();
        e.setTitle(t); e.setDescription(d); e.setVenue(v);
        e.setEventDate(LocalDateTime.now().plusDays(days).withHour(19).withMinute(0).withSecond(0).withNano(0));
        e.setPrice(new BigDecimal(price)); e.setCapacity(cap); e.setAvailableSeats(cap);
        events.save(e);
    }
}
