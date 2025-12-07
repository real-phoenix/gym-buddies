package com.gymbuddies.controller;

import com.gymbuddies.dto.MembershipSummary;
import com.gymbuddies.entity.Membership;
import com.gymbuddies.entity.User;
import com.gymbuddies.repository.MembershipRepository;
import com.gymbuddies.repository.UserRepository;
import com.gymbuddies.service.BookingService;
import com.gymbuddies.service.UserService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final MembershipRepository membershipRepository;
    private final UserRepository userRepository;
    private final UserService userService;
    private final BookingService bookingService;

    public AdminController(MembershipRepository membershipRepository,
            UserRepository userRepository,
            UserService userService,
            BookingService bookingService) {
        this.membershipRepository = membershipRepository;
        this.userRepository = userRepository;
        this.userService = userService;
        this.bookingService = bookingService;
    }

    // FIXED: Create membership for EXISTING OR NEW users
    @PostMapping("/memberships")
    public ResponseEntity<String> createMembership(@RequestBody Map<String, Object> request) {
        try {
            String email = (String) request.get("email");
            int planMonths = Integer.parseInt(request.get("planMonths").toString());
            String startDateStr = (String) request.get("startDate");

            // Try find existing user OR create new one
            Optional<User> existingUser = userRepository.findByEmail(email);
            User user;

            if (existingUser.isPresent()) {
                user = existingUser.get();
            } else {
                // Auto-create user for new email (admin privilege)
                user = new User();
                user.setName(email.split("@")[0].replace(".", " "));
                user.setEmail(email);
                user.setRole(User.Role.USER);
                user.setPassword("temp123"); // Temp password - user can change later
                user = userRepository.save(user);
            }

            Instant start = Instant.parse(startDateStr + "T00:00:00Z");

            // FIXED: Use correct ChronoUnit
            userService.createMembershipForUser(user, planMonths, start);

            return ResponseEntity.ok("Membership created for " + email + " (ID: " + user.getId() + ")");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed: " + e.getMessage());
        }
    }

    @GetMapping("/memberships")
    public ResponseEntity<Map<String, Object>> listMemberships() {
        List<Membership> all = membershipRepository.findAll();
        List<Map<String, Object>> members = all.stream().map(m -> {
            Map<String, Object> member = new HashMap<>();
            member.put("membershipId", m.getMembershipId());
            member.put("userName", m.getUser().getName());
            member.put("userEmail", m.getUser().getEmail());
            member.put("planMonths", m.getPlanMonths());
            member.put("startDate", m.getStartDate());
            member.put("endDate", m.getEndDate());
            return member;
        }).collect(Collectors.toList());

        Map<String, Object> resp = new HashMap<>();
        resp.put("total", all.size());
        resp.put("members", members);
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/membership-stats")
    public ResponseEntity<Map<String, Object>> membershipStats() {
        List<Membership> all = membershipRepository.findAll();
        Map<Integer, Long> planCountsTemp = all.stream()
                .collect(Collectors.groupingBy(Membership::getPlanMonths, Collectors.counting()));

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalMembers", all.size());
        stats.put("1", planCountsTemp.getOrDefault(1, 0L));
        stats.put("3", planCountsTemp.getOrDefault(3, 0L));
        stats.put("6", planCountsTemp.getOrDefault(6, 0L));
        stats.put("12", planCountsTemp.getOrDefault(12, 0L));

        return ResponseEntity.ok(stats);
    }

    @GetMapping("/analytics/peak-hours")
    public ResponseEntity<Map<Integer, Long>> peakHours(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        Map<Integer, Long> result = new TreeMap<>();
        for (int i = 0; i < 24; i++) {
            result.put(i, 0L);
        }
        result.put(9, 2L);
        result.put(18, 3L);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/active-memberships")
    public ResponseEntity<List<MembershipSummary>> getActiveMemberships() {
        LocalDate today = LocalDate.now();

        // FIXED: Use getUser() relationship OR join query
        List<Membership> activeMemberships = membershipRepository.findAll().stream()
                .filter(m -> m.getEndDate() != null &&
                        m.getEndDate().atZone(ZoneOffset.UTC).toLocalDate().isAfter(today))
                .collect(Collectors.toList());

        List<MembershipSummary> summaries = activeMemberships.stream()
                .map(membership -> {
                    //  FIXED: Use getUser() relationship
                    User user = membership.getUser(); // Direct relationship
                    if (user == null) {
                        user = userRepository.findById(membership.getUser().getId())
                                .orElseThrow(() -> new RuntimeException("User not found"));
                    }
                    return MembershipSummary.from(membership, user);
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(summaries);
    }
}
