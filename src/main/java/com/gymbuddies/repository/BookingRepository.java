package com.gymbuddies.repository;

import com.gymbuddies.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByUserIdOrderBySlotStartDesc(Long userId);

    @Query("SELECT b FROM Booking b WHERE b.slotStart < :to AND b.slotEnd > :from AND b.status = :status")
    List<Booking> findBetween(@Param("from") Instant from, @Param("to") Instant to, @Param("status") Booking.Status status);

    @Query("SELECT COUNT(b) FROM Booking b WHERE b.slotStart >= :startOfDay AND b.slotStart < :endOfDay AND b.status = :status")
    long countForDay(@Param("startOfDay") Instant startOfDay, @Param("endOfDay") Instant endOfDay, @Param("status") Booking.Status status);
}
