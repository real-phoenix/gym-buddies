package com.gymbuddies.service;

import com.gymbuddies.entity.Booking;
import com.gymbuddies.entity.User;
import com.gymbuddies.repository.BookingRepository;
import com.gymbuddies.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class BookingService {
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;

    public BookingService(BookingRepository bookingRepository, UserRepository userRepository) {
        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
    }

    /**
     * Create a 1-hour gym booking for a user at given start instant.
     * Business rule: one booking per user per day (UTC day).
     * Note: this booking does not require a Machine; it's a general gym slot.
     */
    @Transactional
    public Booking createGymBooking(Long userId, Instant start) {
        if (start == null) throw new IllegalArgumentException("Start instant required");

        // round/normalize start to seconds (optional)
        start = start.truncatedTo(ChronoUnit.SECONDS);

        Instant end = start.plus(1, ChronoUnit.HOURS);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        // Determine UTC day of the requested slot
        LocalDate dayUtc = LocalDate.ofInstant(start, ZoneOffset.UTC);
        Instant dayStart = dayUtc.atStartOfDay().toInstant(ZoneOffset.UTC);
        Instant dayEnd = dayUtc.plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC);

        // Check if the user already has a confirmed booking for the same UTC day
        List<Booking> userBookings = bookingRepository.findByUserIdOrderBySlotStartDesc(userId);
        boolean hasToday = userBookings.stream().anyMatch(b ->
                b.getSlotStart() != null &&
                !b.getSlotStart().isBefore(dayStart) &&
                b.getSlotStart().isBefore(dayEnd) &&
                b.getStatus() == Booking.Status.CONFIRMED
        );
        if (hasToday) {
            throw new IllegalStateException("User already has a booking for this day");
        }

        Booking b = new Booking();
        b.setUser(user);
        // leave machine as null for gym-wide booking
        b.setSlotStart(start);
        b.setSlotEnd(end);
        b.setStatus(Booking.Status.CONFIRMED);

        return bookingRepository.save(b);
    }

    public List<Booking> bookingsForUser(Long userId) {
        return bookingRepository.findByUserIdOrderBySlotStartDesc(userId);
    }

    public List<Booking> bookingsBetween(Instant from, Instant to) {
        return bookingRepository.findBetween(from, to, Booking.Status.CONFIRMED);
    }

    @Transactional
    public void cancel(Long bookingId, Long userId) {
        Booking b = bookingRepository.findById(bookingId).orElseThrow(() -> new IllegalArgumentException("Booking not found"));
        if (!b.getUser().getId().equals(userId)) throw new IllegalStateException("Not authorized");
        b.setStatus(Booking.Status.CANCELLED);
        bookingRepository.save(b);
    }
}
