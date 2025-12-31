package com.example.hamsteralert.telegram;

import com.example.hamsteralert.model.User;
import io.github.natanimn.telebof.BotClient;
import io.github.natanimn.telebof.requests.send.SendMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AlertSender {

    @Autowired
    private BotClient hamsterBotClient;


    public void sendMessage(String message, User user) {

        hamsterBotClient.context.sendMessage(user.getChatId(), message)
                .exec();
    }
}
