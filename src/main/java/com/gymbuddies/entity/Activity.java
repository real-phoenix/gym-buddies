package com.gymbuddies.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
@Entity
public class Activity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private User user;

    @ManyToOne
    private Machine machine;

    private Instant performedAt = Instant.now();

    private int setsCount;
    private int repsCount;
    private double weight;
    private String notes;
}
