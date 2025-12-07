package com.gymbuddies.controller;

import com.gymbuddies.config.JwtUtil;
import com.gymbuddies.dto.LoginRequest;
import com.gymbuddies.dto.LoginResponse;
import com.gymbuddies.dto.RegisterRequest;
import com.gymbuddies.entity.User;
import com.gymbuddies.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthController(UserService userService, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    /**
     * Register new user.
     */
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest req) {
        try {
            // Corrected: pass all required parameters
            User u = userService.registerUser(
                    req.getName(),
                    req.getEmail(),
                    req.getPassword(),
                    req.isBuyMembership(),
                    req.getMembershipMonths()
            );
            return ResponseEntity.ok().body("registered");
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req) {
        return userService.findByEmail(req.getEmail())
                .map(user -> {
                    if (passwordEncoder.matches(req.getPassword(), user.getPassword())) {
                        String token = jwtUtil.generateToken(user.getId(), user.getRole().name());
                        // Include userId in response
                        return ResponseEntity.ok(new LoginResponse(token, user.getRole().name(), user.getId()));
                    } else return ResponseEntity.status(401).body("invalid credentials");
                })
                .orElse(ResponseEntity.status(401).body("invalid credentials"));
    }
}
