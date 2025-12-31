package com.example.hamsteralert.model;

import jakarta.persistence.*;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;

@Entity
@Table(name = "futoi")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Futoi {

    @Id
    private String id;
    
    @Column(name = "sess_id")
    private Integer sessId;
    
    @Column(name = "seqnum")
    private Integer seqnum;

    @Column(name = "tradedate")
    private LocalDate tradedate;

    @Column(name = "tradetime")
    private LocalTime tradetime;

    @Column(name = "ticker")
    @Enumerated(EnumType.STRING)
    private Ticker ticker;

    @Column(name = "clgroup")
    @Enumerated(EnumType.STRING)
    private Clgroup clgroup;
    
    @Column(name = "pos")
    private Long pos;
    
    @Column(name = "pos_long")
    private Long posLong;
    
    @Column(name = "pos_short")
    private Long posShort;
    
    @Column(name = "pos_long_num")
    private Long posLongNum;
    
    @Column(name = "pos_short_num")
    private Long posShortNum;
    
    @Column(name = "systime")
    private LocalDateTime systime;

    @Column(name = "subscription")
    private Boolean subscription;
}