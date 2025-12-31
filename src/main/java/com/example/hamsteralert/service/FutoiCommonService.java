package com.example.hamsteralert.service;

import com.example.hamsteralert.dto.FutoiDifferenceDto;
import com.example.hamsteralert.model.Futoi;
import com.example.hamsteralert.model.Ticker;
import com.example.hamsteralert.repository.FutoiRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

import static com.example.hamsteralert.model.Clgroup.FIZ;
import static com.example.hamsteralert.model.Clgroup.YUR;

@Service
@AllArgsConstructor
@Slf4j
public class FutoiCommonService {

    private final FutoiRepository futoiRepository;

    public FutoiDifferenceDto differencePosition(Ticker ticker) {
        Futoi currentFutoiLegal = futoiRepository.findByClgroupAndTickerOrderBySystime(YUR.name(), ticker.name());
        Futoi currentFutoiIndividual = futoiRepository.findByClgroupAndTickerOrderBySystime(FIZ.name(), ticker.name());
        Futoi fiveMinutsFutoiLegal = futoiRepository.findByClgroupAndTickerAndTimeInterval(YUR.name(), ticker.name(), 2L).getLast();
        Futoi thirtyMinutsFutoiLegal = futoiRepository.findByClgroupAndTickerAndTimeInterval(YUR.name(), ticker.name(), 7L).getLast();
        Futoi oneHourFutoiLegal = futoiRepository.findByClgroupAndTickerAndTimeInterval(YUR.name(), ticker.name(), 13L).getLast();
        Futoi threeHoursFutoiLegal = futoiRepository.findByClgroupAndTickerAndTimeInterval(YUR.name(), ticker.name(), 37L).getLast();
        Futoi sixHoursFutoiLegal = futoiRepository.findByClgroupAndTickerAndTimeInterval(YUR.name(), ticker.name(), 73L).getLast();

        Long fiveMinutsLongDiff = currentFutoiLegal.getPosLong() - fiveMinutsFutoiLegal.getPosLong();
        Long fiveMinutsShortDiff = fiveMinutsFutoiLegal.getPosShort() - currentFutoiLegal.getPosShort();
        Long thirtyMinutsLongDiff = currentFutoiLegal.getPosLong() - thirtyMinutsFutoiLegal.getPosLong();
        Long thirtyMinutsShortDiff = thirtyMinutsFutoiLegal.getPosShort() - currentFutoiLegal.getPosShort();
        Long oneHourLongDiff = currentFutoiLegal.getPosLong() - oneHourFutoiLegal.getPosLong();
        Long oneHourShortDiff = oneHourFutoiLegal.getPosShort() - currentFutoiLegal.getPosShort();
        Long threeHoursLongDiff = currentFutoiLegal.getPosLong() - threeHoursFutoiLegal.getPosLong();
        Long threeHoursShortDiff = threeHoursFutoiLegal.getPosShort() - currentFutoiLegal.getPosShort();
        Long sixHoursLongDiff = currentFutoiLegal.getPosLong() - sixHoursFutoiLegal.getPosLong();
        Long sixHoursShortDiff = sixHoursFutoiLegal.getPosShort() - currentFutoiLegal.getPosShort();

        return FutoiDifferenceDto.builder()
                .fiveMinutsLong(fiveMinutsLongDiff)
                .fiveMinutsShort(fiveMinutsShortDiff)
                .thirtyMinutsLong(thirtyMinutsLongDiff)
                .thirtyMinutsShort(thirtyMinutsShortDiff)
                .oneHourLong(oneHourLongDiff)
                .oneHourShort(oneHourShortDiff)
                .threeHoursLong(threeHoursLongDiff)
                .threeHoursShort(threeHoursShortDiff)
                .sixHoursLong(sixHoursLongDiff)
                .sixHoursShort(sixHoursShortDiff)
                .build();
    }

    public List<Ticker> getAllTickers() {
        return futoiRepository.selectAllTickers();
    }
}
