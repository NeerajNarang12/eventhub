package com.eventhub.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity @Table(name = "events") @Getter @Setter
public class Event {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private String title;
    @Column(length = 2000) private String description;
    private String venue;
    private LocalDateTime eventDate;
    private BigDecimal price;
    private int capacity;
    private int availableSeats;
}
