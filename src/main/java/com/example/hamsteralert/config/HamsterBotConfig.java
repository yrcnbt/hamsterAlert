package com.example.hamsteralert.config;

import com.example.hamsteralert.service.FutoiProcessorService;
import com.example.hamsteralert.service.FutoiSubscriptionService;
import com.example.hamsteralert.service.RegistrationUserService;
import com.example.hamsteralert.service.UserInfoProcessor;
import com.example.hamsteralert.telegram.DinamicInfoKeyboard;
import com.example.hamsteralert.telegram.HamsterAlertBot;
import com.example.hamsteralert.telegram.SubscriptionKeyboard;
import io.github.natanimn.telebof.BotClient;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.CompletableFuture;

@Slf4j
@Configuration
public class HamsterBotConfig {
    @Value("${telegram.bot.token}")
    private String token;
    @Autowired
    private RegistrationUserService registrationUserService;
    @Autowired
    private FutoiProcessorService futoiProcessorService;
    @Autowired
    private UserInfoProcessor userInfoProcessor;
    @Autowired
    private FutoiSubscriptionService futoiSubscriptionService;

    @Bean
    public BotClient hamsterBotClient() {
        BotClient botClient = new BotClient(token);
        botClient.addHandler(new HamsterAlertBot(registrationUserService, userInfoProcessor));
        botClient.addHandler(new SubscriptionKeyboard(futoiSubscriptionService));
        botClient.addHandler(new DinamicInfoKeyboard(futoiProcessorService));

        return botClient;
    }

    @PostConstruct
    public CommandLineRunner runHamsterBot() {
        return args -> {
            // Запускаем в отдельном потоке
            CompletableFuture.runAsync(() -> {
                try {
                    hamsterBotClient().startPolling();
                    log.info("Запустили бота");
                    // или bot.startWebhook() если используете webhook
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
        };
    }
}
