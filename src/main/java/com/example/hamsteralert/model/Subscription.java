package com.example.hamsteralert.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Table(name = "subscription")
@Entity
@RequiredArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class Subscription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JoinColumn(name = "user_id")
    @ManyToOne
    private User user;

    @Column(name = "timeframe")
    private Long timeframe;

    @Column(name = "difference")
    private Long difference;

    @Column(name = "ticker")
    @Enumerated(EnumType.STRING)
    private Ticker ticker;

}
