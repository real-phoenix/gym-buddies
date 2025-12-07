package com.gymbuddies.controller;

import com.gymbuddies.dto.BookingRequest;
import com.gymbuddies.entity.Booking;
import com.gymbuddies.service.BookingService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;
    public BookingController(BookingService bookingService) { this.bookingService = bookingService; }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody BookingRequest req, Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        Instant start = Instant.parse(req.getSlotStartIso());
        Booking b = bookingService.createGymBooking(userId, start);
        return ResponseEntity.ok(b);
    }
}
