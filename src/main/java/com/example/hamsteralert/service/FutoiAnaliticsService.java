package com.example.hamsteralert.service;

import com.example.hamsteralert.dto.FutoiDifferenceDto;
import com.example.hamsteralert.model.Futoi;
import com.example.hamsteralert.model.Ticker;
import com.example.hamsteralert.repository.FutoiRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.example.hamsteralert.model.Clgroup.FIZ;
import static com.example.hamsteralert.model.Clgroup.YUR;

@Service
@AllArgsConstructor
@Slf4j
public class FutoiAnaliticsService {

    private final FutoiRepository futoiRepository;
    private final FutoiCommonService futoiCommonService;

    public void signalSearch(List<Ticker> tickers) {
        for(Ticker ticker : tickers) {
            FutoiDifferenceDto differenceDto = futoiCommonService.differencePosition(ticker);
            if (differenceDto.getFiveMinutsLong() >= 100 || differenceDto.getFiveMinutsShort() >= 100) {

            }
            if (differenceDto.getThirtyMinutsLong() >= 500 || differenceDto.getThirtyMinutsShort() >= 500) {

            }
            if (differenceDto.getOneHourLong() >= 1000 || differenceDto.getOneHourShort() >= 1000) {

            }
            if (differenceDto.getThreeHoursLong() >= 3000|| differenceDto.getThreeHoursShort() >= 3000) {

            }
            if (differenceDto.getSixHoursLong() >= 6000|| differenceDto.getSixHoursShort() >= 6000) {

            }
        }

    }


}
