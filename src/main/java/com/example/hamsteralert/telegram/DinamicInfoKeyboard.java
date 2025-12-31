package com.example.hamsteralert.telegram;

import com.example.hamsteralert.model.SubscriptionSession;
import com.example.hamsteralert.model.Ticker;
import com.example.hamsteralert.service.FutoiProcessorService;
import io.github.natanimn.telebof.BotContext;
import io.github.natanimn.telebof.annotations.CallbackHandler;
import io.github.natanimn.telebof.types.keyboard.InlineKeyboardButton;
import io.github.natanimn.telebof.types.keyboard.InlineKeyboardMarkup;
import io.github.natanimn.telebof.types.updates.CallbackQuery;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import static com.example.hamsteralert.telegram.ChatState.WAITING_TO_TICKER;

@Component
@RequiredArgsConstructor
public class DinamicInfoKeyboard {

    private final FutoiProcessorService futoiProcessorService;

    private Integer stringButtonsSize = 3;




    @CallbackHandler(regex = "futoifullinfobyticker")
    public void futoiOneTickerFull(BotContext context, CallbackQuery callback){
        List<Ticker> tickers = List.of(Ticker.values());
        var keyboard = new InlineKeyboardMarkup();
        List<List<Ticker>> chunks = new ArrayList<>();

        for (int i = 0; i < tickers.size(); i += stringButtonsSize) {
            int end = Math.min(tickers.size(), i + stringButtonsSize);
            List<Ticker> chunk = tickers.subList(i, end);
            chunks.add(new ArrayList<>(chunk)); // создаем новый список
        }

        for (List<Ticker> list : chunks) {
            if (list.size() >= stringButtonsSize) {
                keyboard.addKeyboard(new InlineKeyboardButton(list.get(0).name(), "ticker-" + tickers.get(0).name()),
                        new InlineKeyboardButton(list.get(1).name(), "ticker-" + list.get(1).name()),
                        new InlineKeyboardButton(list.get(2).name(), "ticker-" + list.get(2).name()));
            } else {
                for (Ticker ticker : list) {
                    keyboard.addKeyboard(new InlineKeyboardButton(ticker.name(), "ticker-" + ticker.name()));
                }
            }
        }
        keyboard.addKeyboard(new InlineKeyboardButton("Выйти в меню", "menu"));
        context.answerCallbackQuery(callback.id).exec();
        context.setState(callback.from.id, WAITING_TO_TICKER.name());
        context.editMessageText("Введи тикер по которому нужно получить инфу", callback.message.chat.id,
                        callback.message.message_id)
                .replyMarkup(callback.message.reply_markup)
                .replyMarkup(keyboard)
                .exec();
    }

    @CallbackHandler(regex = "ticker-", state = "WAITING_TO_TICKER")
    public void getFutoiOneTickerFull(BotContext context, CallbackQuery callback) {
        System.out.println();
        var ticker = callback.data.split("-")[1];
        context.editMessageText(futoiProcessorService.futoiMainReport(Ticker.valueOf(ticker)), callback.message.chat.id, callback.message.message_id)
                .replyMarkup(callback.message.reply_markup) // Keep the same keyboard
                .exec();
    }
}
