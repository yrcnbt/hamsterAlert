package com.example.hamsteralert.dto;

import lombok.*;

@AllArgsConstructor
@Getter
@Setter
@Builder
@ToString
public class FutoiDifferenceDto {

    private Long fiveMinutsLong;
    private Long fiveMinutsShort;
    private Long thirtyMinutsLong;
    private Long thirtyMinutsShort;
    private Long oneHourLong;
    private Long oneHourShort;
    private Long threeHoursLong;
    private Long threeHoursShort;
    private Long sixHoursLong;
    private Long sixHoursShort;
}
