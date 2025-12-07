package com.gymbuddies.service;

import com.gymbuddies.entity.Membership;
import com.gymbuddies.entity.User;
import com.gymbuddies.repository.MembershipRepository;
import com.gymbuddies.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final MembershipRepository membershipRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, MembershipRepository membershipRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.membershipRepository = membershipRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User registerUser(String name, String email, String rawPassword, boolean buyMembership, int planMonths) {
        if (userRepository.findByEmail(email).isPresent()) throw new IllegalArgumentException("Email already registered");
        User u = new User();
        u.setName(name);
        u.setEmail(email);
        u.setPassword(passwordEncoder.encode(rawPassword));
        u.setRole(User.Role.USER);
        User saved = userRepository.save(u);

        if (buyMembership) {
            createMembershipForUser(saved, planMonths, Instant.now());
        }

        return saved;
    }

    @Transactional
    public User createAdmin(String name, String email, String rawPassword) {
        if (userRepository.findByEmail(email).isPresent()) return userRepository.findByEmail(email).get();
        User u = new User();
        u.setName(name);
        u.setEmail(email);
        u.setPassword(passwordEncoder.encode(rawPassword));
        u.setRole(User.Role.ADMIN);
        return userRepository.save(u);
    }

    @Transactional
    public Membership createMembershipForUser(User user, int months, Instant start) {
        String membershipId = "MB-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Membership m = new Membership();
        m.setUser(user);
        m.setMembershipId(membershipId);
        m.setPlanMonths(months);
        m.setStartDate(start);
        // ✅ FIXED: Use DAYS instead of MONTHS
        m.setEndDate(start.plus(months * 30, ChronoUnit.DAYS));
        Membership saved = membershipRepository.save(m);

        if (user.getMemberId() == null) {
            user.setMemberId("U-" + UUID.randomUUID().toString().substring(0,8).toUpperCase());
            userRepository.save(user);
        }
        return saved;
    }

    public Optional<User> findByEmail(String email) { return userRepository.findByEmail(email); }
    public Optional<User> findById(Long id) { return userRepository.findById(id); }
}
