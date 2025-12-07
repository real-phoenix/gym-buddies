package com.gymbuddies.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
@Entity
public class Booking {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // booking is for the gym slot (1 hour) — user level
    @ManyToOne
    private User user;

    private Instant slotStart;
    private Instant slotEnd;

    @Enumerated(EnumType.STRING)
    private Status status = Status.CONFIRMED;

    public enum Status { CONFIRMED, CANCELLED }
}
