package com.example.hamsteralert.sheduler;

import com.example.hamsteralert.service.FutoiProcessorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Slf4j
@Component
public class FutoiUpdateScheduler {

    private final FutoiProcessorService futoiProcessorService;

    @Scheduled(cron = "*/30 * * * * *")
    public void updateFutoi() {
        log.info("Шедулер обновления инфы по тикерам начал работать");
        futoiProcessorService.futoiExchangeAndSave();
    }
}
