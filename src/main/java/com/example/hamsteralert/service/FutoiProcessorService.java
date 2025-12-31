package com.example.hamsteralert.service;

import com.example.hamsteralert.dto.FutoiOneResponse;
import com.example.hamsteralert.dto.FutoiResponseDto;
import com.example.hamsteralert.integration.MoexClient;
import com.example.hamsteralert.model.*;
import com.example.hamsteralert.repository.FutoiRepository;
import com.example.hamsteralert.repository.SubscriptionRepository;
import com.example.hamsteralert.repository.UserRepository;
import com.example.hamsteralert.telegram.AlertSender;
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
    private final UserRepository userRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final AlertSender alertSender;

    public FutoiOneResponse futoiOneTickerExchangeAndSave(Ticker ticker) {
        FutoiResponseDto responseDto = moexWebClient.getFutoiInfoForOneTicket(ticker).block();
        log.info("С мосбиржи получен следующий ответ: " + responseDto);
        List<Futoi> futoiList = fillFutoi(responseDto).stream()
                .filter(futoi -> !futoiRepository.existsById(futoi.getId()))
                .toList();
        futoiRepository.saveAll(futoiList);
        Futoi fiz = futoiRepository.findByClgroupAndTickerOrderBySystime(FIZ.name(), ticker.name());
        log.info("Сохранено {} записей", futoiList.size());
        return FutoiOneResponse.builder()
                .ticker(fiz.getTicker().name())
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

    public String futoiMainReport(Ticker ticker) {
        Futoi currentFutoiLegal = futoiRepository.findByClgroupAndTickerOrderBySystime(YUR.name(), ticker.name());
        Futoi currentFutoiIndividual = futoiRepository.findByClgroupAndTickerOrderBySystime(FIZ.name(), ticker.name());
        Futoi fiveMinutsFutoiLegal = futoiRepository.findByClgroupAndTickerAndTimeInterval(YUR.name(), ticker.name(), 2L).getLast();
        Futoi thirtyMinutsFutoiLegal = futoiRepository.findByClgroupAndTickerAndTimeInterval(YUR.name(), ticker.name(), 7L).getLast();
        Futoi oneHourFutoiLegal = futoiRepository.findByClgroupAndTickerAndTimeInterval(YUR.name(), ticker.name(), 13L).getLast();
        Futoi threeHoursFutoiLegal = futoiRepository.findByClgroupAndTickerAndTimeInterval(YUR.name(), ticker.name(), 37L).getLast();
        Futoi sixHoursFutoiLegal = futoiRepository.findByClgroupAndTickerAndTimeInterval(YUR.name(), ticker.name(), 73L).getLast();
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
        resultBuilder.append("Short: ").append(fiveMinutsFutoiLegal.getPosShort() - currentFutoiLegal.getPosShort());
        resultBuilder.append("\n");
        resultBuilder.append("\n");
        resultBuilder.append("30 минут:").append("\n");
        resultBuilder.append("Long: ").append(currentFutoiLegal.getPosLong() - thirtyMinutsFutoiLegal.getPosLong());
        resultBuilder.append("\n");
        resultBuilder.append("Short: ").append(thirtyMinutsFutoiLegal.getPosShort() - currentFutoiLegal.getPosShort());
        resultBuilder.append("\n");
        resultBuilder.append("\n");
        resultBuilder.append("1 час:").append("\n");
        resultBuilder.append("Long: ").append(currentFutoiLegal.getPosLong() - oneHourFutoiLegal.getPosLong());
        resultBuilder.append("\n");
        resultBuilder.append("Short: ").append(oneHourFutoiLegal.getPosShort() - currentFutoiLegal.getPosShort());
        resultBuilder.append("\n");
        resultBuilder.append("\n");
        resultBuilder.append("3 часа:").append("\n");
        resultBuilder.append("Long: ").append(currentFutoiLegal.getPosLong() - threeHoursFutoiLegal.getPosLong());
        resultBuilder.append("\n");
        resultBuilder.append("Short: ").append(threeHoursFutoiLegal.getPosShort() - currentFutoiLegal.getPosShort());
        resultBuilder.append("\n");
        resultBuilder.append("\n");
        resultBuilder.append("6 час:").append("\n");
        resultBuilder.append("Long: ").append(currentFutoiLegal.getPosLong() - sixHoursFutoiLegal.getPosLong());
        resultBuilder.append("\n");
        resultBuilder.append("Short: ").append(sixHoursFutoiLegal.getPosShort() - currentFutoiLegal.getPosShort());
        resultBuilder.append("\n");
        resultBuilder.append("\n");
        resultBuilder.append("С конца предыдущей сессии:").append("\n");
        resultBuilder.append("Long: ").append(currentFutoiLegal.getPosLongNum());
        resultBuilder.append("\n");
        resultBuilder.append("Short: ").append(currentFutoiLegal.getPosShortNum());

        String result = """
                Статистика по тикеру {}
                """;


        return resultBuilder.toString();
    }

    public String futoiBySubscription(Subscription subscription) {
        Futoi currentFutoiLegal = futoiRepository.findByClgroupAndTickerOrderBySystime(YUR.name(), subscription.getTicker().name());
        Futoi futoiByInterval = futoiRepository
                .findByClgroupAndTickerAndTimeInterval(YUR.name(), subscription.getTicker().name(), subscription.getTimeframe()/5).getLast();
        StringBuilder resultBuilder = new StringBuilder();
        resultBuilder.append("Статистика изменения по тикеру: ");
        resultBuilder.append(subscription.getTicker().name());
        resultBuilder.append("\n");
        resultBuilder.append(subscription.getTimeframe() / 5L).append("\n");
        resultBuilder.append("Long: ").append(currentFutoiLegal.getPosLong() - futoiByInterval.getPosLong());
        resultBuilder.append("\n");
        resultBuilder.append("Short: ").append(futoiByInterval.getPosShort() - currentFutoiLegal.getPosShort());
        return resultBuilder.toString();

    }

    public void checkSubscriptionAlert() {
        List<User> users = userRepository.findAll();

        for (User user : users) {
            List<Subscription> subscriptions = subscriptionRepository.findAllByUserId(user.getId());
            for (Subscription sub : subscriptions) {
                Futoi currentFutoiLegal = futoiRepository.findByClgroupAndTickerOrderBySystime(YUR.name(), sub.getTicker().name());
                Futoi futoiByInterval = futoiRepository
                        .findByClgroupAndTickerAndTimeInterval(YUR.name(), sub.getTicker().name(), sub.getTimeframe()/5).getLast();
                Long currentLong = currentFutoiLegal.getPosLong() - futoiByInterval.getPosLong();
                Long currentShort = futoiByInterval.getPosShort() - currentFutoiLegal.getPosShort();
                if (Math.abs(currentShort) >= sub.getDifference() || Math.abs(currentLong) >= sub.getDifference()) {
                    StringBuilder resultBuilder = new StringBuilder();
                    resultBuilder.append("По тикеру: ");
                    resultBuilder.append(sub.getTicker().name());
                    resultBuilder.append(" Long изменился на ");
                    resultBuilder.append(currentLong);
                    resultBuilder.append(", Short изменился на ");
                    resultBuilder.append(currentShort);
                    resultBuilder.append("\n")
                                    .append("На таймфрейме: ");
                    resultBuilder.append(sub.getTimeframe() / 5L)
                            .append(" минут")
                            .append("\n");

                    alertSender.sendMessage(resultBuilder.toString(), user);
                }
            }
        }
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
                 .ticker(Ticker.valueOf(map.get("ticker").toString()))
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

