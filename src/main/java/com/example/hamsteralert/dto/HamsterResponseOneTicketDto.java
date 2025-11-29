package com.example.hamsteralert.dto;

import com.example.hamsteralert.model.Clgroup;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class HamsterResponseOneTicketDto {
    private LocalDate tradedate;

    private LocalTime tradetime;

    private String ticker;

    private Clgroup clgroup;

    private Long pos;

    private Long posLong;

    private Long posShort;

    private Long posLongNum;

    private Long posShortNum;

    private LocalDateTime systime;
}
