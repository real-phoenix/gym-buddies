package com.gymbuddies.controller;

import com.gymbuddies.entity.Booking;
import com.gymbuddies.entity.Membership;
import com.gymbuddies.entity.User;
import com.gymbuddies.service.BookingService;
import com.gymbuddies.service.MembershipService;
import com.gymbuddies.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final BookingService bookingService;
    private final MembershipService membershipService;

    public UserController(UserService userService, BookingService bookingService, MembershipService membershipService) {
        this.userService = userService;
        this.bookingService = bookingService;
        this.membershipService = membershipService;
    }

    @PostMapping("/me/book")
    public ResponseEntity<?> bookSlot(@RequestBody String isoStart, Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        Instant start = Instant.parse(isoStart);
        Booking b = bookingService.createGymBooking(userId, start);
        return ResponseEntity.ok(b);
    }

    @GetMapping("/me/bookings")
    public ResponseEntity<?> myBookings(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        return ResponseEntity.ok(bookingService.bookingsForUser(userId));
    }

    @GetMapping("/me/memberships")
    public ResponseEntity<?> myMemberships(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        User u = userService.findById(userId).orElseThrow();
        return ResponseEntity.ok(membershipService.allMemberships().stream().filter(m -> m.getUser().getId().equals(userId)).toList());
    }
}
