package com.eventhub.repository;

import com.eventhub.entity.Booking;
import org.springframework.data.jpa.repository.*;
import java.math.BigDecimal;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByUserEmailOrderByCreatedAtDesc(String email);
    long countByStatus(String status);

    @Query("select coalesce(sum(b.totalPrice), 0) from Booking b where b.status = 'CONFIRMED'")
    BigDecimal revenue();
}
