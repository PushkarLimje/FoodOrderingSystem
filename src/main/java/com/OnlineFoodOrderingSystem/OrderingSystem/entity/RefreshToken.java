package com.OnlineFoodOrderingSystem.OrderingSystem.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "refresh_tokens")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RefreshToken {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // The actual token string sent to the client
    @Column(nullable = false, unique = true)
    private String token;

    // When this token expires (e.g. 7 days from creation)
    @Column(nullable = false)
    private Instant expiryDate;

    // Which user this token belongs to
    @OneToOne
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    private AppUser appUser;
}
