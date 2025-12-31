package com.example.hamsteralert.model;

import jakarta.persistence.*;
import lombok.*;

@Table(name = "dynamic_pattern")
@Entity
@RequiredArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class DynamicPattern {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "timeframe")
    private Long timeframe;

    @Column(name = "difference")
    private Long difference;

    @JoinColumn(name = "user_id")
    @ManyToOne
    private User user;

    @Column(name = "ticker")
    private Ticker ticker;
}
