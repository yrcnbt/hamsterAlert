package com.example.hamsteralert.telegram;

import com.example.hamsteralert.model.Ticker;
import com.example.hamsteralert.service.FutoiCommonService;
import com.example.hamsteralert.service.FutoiProcessorService;
import com.example.hamsteralert.service.RegistrationUserService;
import com.example.hamsteralert.service.UserInfoProcessor;
import io.github.natanimn.telebof.BotContext;
import io.github.natanimn.telebof.annotations.CallbackHandler;
import io.github.natanimn.telebof.annotations.MessageHandler;
import io.github.natanimn.telebof.enums.MessageType;
import io.github.natanimn.telebof.types.keyboard.InlineKeyboardButton;
import io.github.natanimn.telebof.types.keyboard.InlineKeyboardMarkup;
import io.github.natanimn.telebof.types.keyboard.ReplyKeyboardMarkup;
import io.github.natanimn.telebof.types.updates.CallbackQuery;
import io.github.natanimn.telebof.types.updates.Message;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;

import static com.example.hamsteralert.telegram.ChatState.WAITING_TO_TICKER;


@Component
@RequiredArgsConstructor
public class HamsterAlertBot {

    private final RegistrationUserService registrationUserService;
    private final UserInfoProcessor userInfoProcessor;


    @MessageHandler(commands = "start")
    public void start(BotContext context, Message message){
        registrationUserService.userRegistration(message);
        context.sendMessage(message.chat.id, "Настало время для бритья, готовь шерсть! " + message.chat.username)
                .exec();
    }

    @MessageHandler(commands = "menu")
    public void menu(BotContext context, Message message){
        var keyboard = new InlineKeyboardMarkup();
        keyboard.addKeyboard(new InlineKeyboardButton("Динамика позиций по тикеру", "futoifullinfobyticker"));
        keyboard.addKeyboard(new InlineKeyboardButton("Подписка на алерты", "subscription"));

        context.sendMessage(message.chat.id, "Выбери раздел который тебя интересует" + message.chat.username)
                .replyMarkup(keyboard)
                .exec();
    }
    @CallbackHandler(regex = "menu")
    public void menuCall(BotContext context, CallbackQuery callback){
        var keyboard = new InlineKeyboardMarkup();
        keyboard.addKeyboard(new InlineKeyboardButton("Динамика позиций по тикеру", "futoifullinfobyticker"));
        keyboard.addKeyboard(new InlineKeyboardButton("Подписка на алерты", "subscription"));

        context.editMessageText("Выбери раздел который тебя интересует", callback.message.chat.id, callback.message.message_id)
                .replyMarkup(keyboard)
                .exec();
    }



}
