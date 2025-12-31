package com.example.hamsteralert.model;


import io.github.natanimn.telebof.types.updates.Message;
import jakarta.persistence.criteria.CriteriaBuilder;
import lombok.Data;

import java.time.Instant;
import java.util.List;


@Data
public class SubscriptionSession {
    private ChatState state;
    private Long userId;
    private Ticker ticker;
    private Long timeFrame;
    private Long interval;
    private Instant expiresAt;
    private List<Integer> messagesForDelete;
 }
