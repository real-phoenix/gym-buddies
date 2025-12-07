package com.gymbuddies.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
@Entity
public class Membership {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private User user;

    @Column(unique = true, nullable = false)
    private String membershipId; // generated unique id (string)

    private int planMonths; // 1,3,6,12

    private Instant startDate;
    private Instant endDate;

    private Instant createdAt = Instant.now();
}
