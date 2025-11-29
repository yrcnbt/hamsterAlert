package com.example.hamsteralert.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity()
@Table(name = "user_table")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "chat_id")
    private Long chatId;

    @Column(name = "first_name")
    private String firstName;

    @Column(name = "last_name")
    private String lastName;

    @Column(name = "username")
    private String username;

    @Column(name = "is_active")
    private Boolean isActive;

    @Column(name = "subscription_type")
    private String subscriptionType;

    @Column(name = "registered_at")
    private LocalDateTime registeredAt;

    @Column(name = "last_activity")
    private LocalDateTime lastActivity;

}
