package com.example.hamsteralert.config;

import com.example.hamsteralert.service.FutoiProcessorService;
import com.example.hamsteralert.service.RegistrationUserService;
import com.example.hamsteralert.service.UserInfoProcessor;
import com.example.hamsteralert.telegram.HamsterAlertBot;
import io.github.natanimn.telebof.BotClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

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

    @Bean
    public BotClient hamsterBotClient() {
        BotClient botClient = new BotClient(token);
        botClient.addHandler(new HamsterAlertBot(futoiProcessorService, registrationUserService, userInfoProcessor));
        botClient.startPolling();
        return botClient;
    }
}
