package com.example.hamsteralert.service;

import com.example.hamsteralert.dto.FutoiOneResponse;
import com.example.hamsteralert.dto.FutoiResponseDto;
import com.example.hamsteralert.integration.MoexClient;
import com.example.hamsteralert.model.Clgroup;
import com.example.hamsteralert.model.Futoi;
import com.example.hamsteralert.repository.FutoiRepository;
import com.example.hamsteralert.util.HashIdGenerator;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.example.hamsteralert.model.Clgroup.FIZ;
import static com.example.hamsteralert.model.Clgroup.YUR;

@Service
@AllArgsConstructor
@Slf4j
public class FutoiProcessorService {
    private final MoexClient moexWebClient;
    private final FutoiRepository futoiRepository;
    private final HashIdGenerator hashIdGenerator;

    public FutoiOneResponse futoiOneTickerExchangeAndSave(String ticker) {
        FutoiResponseDto responseDto = moexWebClient.getFutoiInfoForOneTicket(ticker).block();
        log.info("С мосбиржи получен следующий ответ: " + responseDto);
        List<Futoi> futoiList = fillFutoi(responseDto).stream()
                .filter(futoi -> !futoiRepository.existsById(futoi.getId()))
                .toList();
        futoiRepository.saveAll(futoiList);
        Futoi fiz = futoiRepository.findByClgroupAndTickerOrderBySystime(FIZ.name(), ticker);
        log.info("Сохранено {} записей", futoiList.size());
        return FutoiOneResponse.builder()
                .ticker(fiz.getTicker())
                .posLong(fiz.getPosLong().toString())
                .build();
    }

    public void futoiExchangeAndSave() {
        FutoiResponseDto responseDto = moexWebClient.getFutoiInfoForEveryoneTickers().block();
        log.info("С мосбиржи получен следующий ответ: " + responseDto);
        List<Futoi> futoiList = fillFutoi(responseDto).stream()
                .filter(futoi -> !futoiRepository.existsById(futoi.getId()))
                .toList();
        futoiRepository.saveAll(futoiList);
        log.info("Сохранено {} записей", futoiList.size());
    }

    public String futoiMainReport(String ticker) {
        Futoi currentFutoiLegal = futoiRepository.findByClgroupAndTickerOrderBySystime(YUR.name(), ticker);
        Futoi currentFutoiIndividual = futoiRepository.findByClgroupAndTickerOrderBySystime(FIZ.name(), ticker);
        Futoi fiveMinutsFutoiLegal = futoiRepository.findByClgroupAndTickerAndTimeInterval(YUR.name(), ticker, "10 minutes");
        Futoi oneHourFutoiLegal = futoiRepository.findByClgroupAndTickerAndTimeInterval(YUR.name(), ticker, "1 hours 6 minutes");
        if (fiveMinutsFutoiLegal == null || oneHourFutoiLegal == null) {
            return "Свежих записей не найдено, запрос сделан вне времени работы биржи";
        }
        StringBuilder resultBuilder = new StringBuilder();
        resultBuilder.append("Статистика изменения по тикеру: ");
        resultBuilder.append(ticker);
        resultBuilder.append("\n");
        resultBuilder.append("5 минут:").append("\n");
        resultBuilder.append("Long: ").append(currentFutoiLegal.getPosLong() - fiveMinutsFutoiLegal.getPosLong());
        resultBuilder.append("\n");
        resultBuilder.append("Short: ").append(currentFutoiLegal.getPosShort() - fiveMinutsFutoiLegal.getPosShort());
        resultBuilder.append("\n");
        resultBuilder.append("\n");
        resultBuilder.append("1 час:").append("\n");
        resultBuilder.append("Long: ").append(currentFutoiLegal.getPosLong() - oneHourFutoiLegal.getPosLong());
        resultBuilder.append("\n");
        resultBuilder.append("Short: ").append(currentFutoiLegal.getPosShort() - oneHourFutoiLegal.getPosShort());
        resultBuilder.append("\n");

        String result = """
                Статистика по тикеру {}
                """;


        return resultBuilder.toString();
    }

    private List<Futoi> fillFutoi(FutoiResponseDto responseDto) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        List<String> columns = responseDto.getFutoi().getColumns();
        List<List<Object>> data = responseDto.getFutoi().getData();
        List<Map<String, Object>> dataMapList = new ArrayList<>();
        List<Futoi> futois = new ArrayList<>();

        for (List<Object> objects : data) {
            Map<String, Object> dataMap = new HashMap<>();
            for (int i = 0; i < columns.size(); i++) {
                String column = columns.get(i);
                Object object = objects.get(i);
                dataMap.put(column, object);
            }
            dataMapList.add(dataMap);
        }

        for (Map<String, Object> map : dataMapList) {
         Futoi futoi = Futoi.builder()
                 .pos(Long.valueOf(String.valueOf(map.get("pos"))))
                 .posLong(Long.valueOf(String.valueOf(map.get("pos_long"))))
                 .clgroup(Clgroup.valueOf(String.valueOf(map.get("clgroup"))))
                 .ticker(String.valueOf(map.get("ticker")))
                 .tradetime(LocalTime.parse(String.valueOf(map.get("tradetime"))))
                 .tradedate(LocalDate.parse(String.valueOf(map.get("tradedate"))))
                 .posShort(Long.valueOf(String.valueOf(map.get("pos_short"))))
                 .posLongNum(Long.valueOf(String.valueOf(map.get("pos_long_num"))))
                 .posShortNum(Long.valueOf(String.valueOf(map.get("pos_short_num"))))
                 .systime(LocalDateTime.parse(String.valueOf(map.get("systime")), formatter))
                 .build();
         futoi.setId(hashIdGenerator.generate(futoi));
         futois.add(futoi);
        }
        return futois;
    }
}

