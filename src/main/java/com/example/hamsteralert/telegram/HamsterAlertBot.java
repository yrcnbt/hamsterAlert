package com.example.hamsteralert.telegram;

import com.example.hamsteralert.service.FutoiProcessorService;
import com.example.hamsteralert.service.RegistrationUserService;
import com.example.hamsteralert.service.UserInfoProcessor;
import io.github.natanimn.telebof.BotClient;
import io.github.natanimn.telebof.BotContext;
import io.github.natanimn.telebof.annotations.MessageHandler;
import io.github.natanimn.telebof.enums.MessageType;
import io.github.natanimn.telebof.types.updates.Message;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import static com.example.hamsteralert.telegram.ChatState.WAITING_TO_TICKER;


@Component
@RequiredArgsConstructor
public class HamsterAlertBot {

    private final FutoiProcessorService futoiProcessorService;
    private final RegistrationUserService registrationUserService;
    private final UserInfoProcessor userInfoProcessor;

    @MessageHandler(commands = "start")
    public void start(BotContext context, Message message){
        registrationUserService.userRegistration(message);
        context.sendMessage(message.chat.id, "Настало время для бритья, готовь шерсть! " + message.chat.username).exec();
    }

    @MessageHandler(commands = "futoifullinfobyticker")
    public void futoiOneTickerFull(BotContext context, Message message){
        context.setState(message.from.id, "WAITING_TO_TICKER");
        context.sendMessage(message.chat.id, "Введи тикер по которому нужно получить инфу").exec();
    }

    @MessageHandler(type = MessageType.TEXT, state = "WAITING_TO_TICKER")
    public void getFutoiOneTickerFull(BotContext context, Message message) {
        System.out.println();
        context.sendMessage(message.chat.id, futoiProcessorService.futoiMainReport(message.text)).exec();
        context.clearState(message.from.id);
    }

}
