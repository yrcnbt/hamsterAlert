package com.example.hamsteralert.telegram;

import com.example.hamsteralert.model.MessagesSession;
import com.example.hamsteralert.model.SubscriptionSession;
import com.example.hamsteralert.model.Ticker;
import com.example.hamsteralert.service.FutoiSubscriptionService;
import io.github.natanimn.telebof.BotContext;
import io.github.natanimn.telebof.annotations.CallbackHandler;
import io.github.natanimn.telebof.annotations.MessageHandler;
import io.github.natanimn.telebof.enums.MessageType;
import io.github.natanimn.telebof.types.keyboard.InlineKeyboardButton;
import io.github.natanimn.telebof.types.keyboard.InlineKeyboardMarkup;
import io.github.natanimn.telebof.types.updates.CallbackQuery;
import io.github.natanimn.telebof.types.updates.Message;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;


import java.util.List;

import static com.example.hamsteralert.model.ChatState.*;

@Component
@RequiredArgsConstructor
public class SubscriptionKeyboard {

    private final FutoiSubscriptionService futoiSubscriptionService;

    @Autowired
    private RedisTemplate<String, MessagesSession> redisMessageTemplate;

    /**
     * открытие меню подписок.
     * @param context
     * @param callback
     */
    @CallbackHandler(regex = "subscription")
    public void futoiSubscription(BotContext context, CallbackQuery callback) {
        var keyboard = new InlineKeyboardMarkup();
        keyboard.addKeyboard(new InlineKeyboardButton("Добавить подписку", "addSubscription"));
        keyboard.addKeyboard(new InlineKeyboardButton("Посмотреть подписки", "lookSubscriptions"));
        keyboard.addKeyboard(new InlineKeyboardButton("Выйти в меню", "menu"));
        context.answerCallbackQuery(callback.id).exec();
        context.editMessageText("Выбери действие", callback.message.chat.id,
                        callback.message.message_id)
                .replyMarkup(callback.message.reply_markup)
                .replyMarkup(keyboard)
                .exec();
    }

    /**
     * Метод добавления подписки.
     * @param context
     * @param callback
     */
    @CallbackHandler(regex = "addSubscription")
    public void addSubscription(BotContext context, CallbackQuery callback) {
        context.answerCallbackQuery(callback.id).exec();
        context.setState(callback.from.id, WAITING_TO_TICKER_FOR_SUB_CREATE.name());
        context.editMessageText("Выбери тикер на который хочешь подписаться", callback.message.chat.id,
                        callback.message.message_id)
                .replyMarkup(callback.message.reply_markup)
                .replyMarkup(futoiSubscriptionService.getTickersExcludeActiveSub(callback.from.id))
                .exec();

    }

    /**
     * Метод просмотра активных подписокж
     * @param context
     * @param callback
     */
    @CallbackHandler(regex = "lookSubscriptions")
    public void subscriptionInfoLookTicker(BotContext context, CallbackQuery callback) {
        context.answerCallbackQuery(callback.id).exec();
        context.setState(callback.from.id, WAITING_TO_TICKER_FOR_SUB_ACTIVE.name());
        context.editMessageText("Выбери тикер по которому хочешь посмотреть подписки", callback.message.chat.id,
                        callback.message.message_id)
                .replyMarkup(callback.message.reply_markup)
                .replyMarkup(futoiSubscriptionService.getTickersActiveSub(callback.from.id))
                .exec();

    }

    /**
     * Отображение таймфреймов на которые есть подписка по текущему тикеру
     * @param context
     * @param callback
     */
    @CallbackHandler(regex = "ticker-", state = "WAITING_TO_TICKER_FOR_SUB_ACTIVE")
    public void subscriptionInfoLookTimeframe(BotContext context, CallbackQuery callback) {
        var ticker = callback.data.split("-")[1];
        context.answerCallbackQuery(callback.id).exec();
        context.clearState(callback.from.id, callback.message.chat.id);
        context.setState(callback.from.id, WAITING_TO_TIMEFRAME_ACTIVE.name());
        context.editMessageText("Выбери таймфрейм подписки, который ты хочешь посмотреть", callback.message.chat.id,
                        callback.message.message_id)
                .replyMarkup(callback.message.reply_markup)
                .replyMarkup(futoiSubscriptionService.getActiveSubForTicker(callback.from.id, Ticker.valueOf(ticker)))
                .exec();
    }

    /**
     * Отображение информации по подписке на конкретный таймфрейм.
     * @param context
     * @param callback
     */
    @CallbackHandler(regex = "timeframe-", state = "WAITING_TO_TIMEFRAME_ACTIVE")
    public void subscriptionInfoLook(BotContext context, CallbackQuery callback) {
        var data = callback.data.split("-");
        var timeFrame = data[1];
        var ticker = data[3];

        var keyboard = new InlineKeyboardMarkup();
        keyboard.addKeyboard(new InlineKeyboardButton("Удалить подписку",
                "deleteSubscription-ticker-" + ticker + "-timeframe-" + timeFrame));
        keyboard.addKeyboard(new InlineKeyboardButton("К выбору тикера", "lookSubscriptions"));
        keyboard.addKeyboard(new InlineKeyboardButton("В главное меню", "menu"));
        context.answerCallbackQuery(callback.id).exec();
        context.clearState(callback.from.id, callback.message.chat.id);
        context.editMessageText(futoiSubscriptionService.getSubscriptionInfo(Long.valueOf(timeFrame), Ticker.valueOf(ticker)), callback.message.chat.id,
                        callback.message.message_id)
                .replyMarkup(keyboard)
                .exec();
    }

    /**
     * Ввод таймфрейма для подписки.
     * @param context
     * @param callback
     */
    @CallbackHandler(regex = "ticker-", state = "WAITING_TO_TICKER_FOR_SUB_CREATE")
    public void subscriptionInfoCreate(BotContext context, CallbackQuery callback) {
        var ticker = callback.data.split("-")[1];
        context.answerCallbackQuery(callback.id).exec();
        context.clearState(callback.from.id, callback.message.chat.id);
        context.setState(callback.from.id, WAITING_TO_TIMEFRAME_CREATE.name());
        String message = futoiSubscriptionService.createSubscription(ticker, callback.message.chat.id);
        //Нужно реализовать хранилище состояний на redis чтобы сохранять информацию о тикере, таймфрейме и интервале в сессии
        context.editMessageText(message, callback.message.chat.id,
                        callback.message.message_id)
                .replyMarkup(callback.message.reply_markup)
                .exec();
    }

    /**
     * Ввод таймфрейма для подписки.
     * @param context
     * @param message
     */
    @MessageHandler(state = "WAITING_TO_TIMEFRAME_CREATE", type = MessageType.TEXT)
    public void setTimeframe(BotContext context, Message message){
        context.clearState(message.from.id, message.chat.id);
        var response = futoiSubscriptionService.fillTimeframe(message);
        context.setState(message.from.id, WAITING_TO_INTERVAL.name());
        MessagesSession messagesSession;
        Integer sendedMessage = context.sendMessage(message.chat.id, response)
                .exec()
                .message_id;
        messagesSession = new MessagesSession(message.from.id, List.of(sendedMessage, message.message_id));
        redisMessageTemplate.opsForValue().set(message.from.id.toString(), messagesSession);
    }

    /**
     * Ввод интервала и сохранение подписки.
     * @param context
     * @param message
     */
    @MessageHandler(state = "WAITING_TO_INTERVAL", type = MessageType.TEXT)
    public void setInterval(BotContext context, Message message){
        var keyboard = new InlineKeyboardMarkup();
        keyboard.addKeyboard(new InlineKeyboardButton("В меню подписок", "subscription"));
        keyboard.addKeyboard(new InlineKeyboardButton("В главное меню", "menu"));
        MessagesSession messagesSession = redisMessageTemplate.opsForValue().get(message.from.id);
        messagesSession.messagesForDelete().add(message.message_id);
        context.sendMessage(message.chat.id, futoiSubscriptionService.fillInterval(message))
                .replyMarkup(keyboard)
                .exec();



        //нужно реализовать удаление сообщений, для этого нужно в машине состояний сохранять id сообщений для удаления,
        //думал сделать это в машине состояний в сервисе, но тогда получается еще большее смешение слоев, поэтому тут нужно делать свой кэш,
        //и брать из него массив сообщений и удалять
        //так же нужно переименовать текущий класс на SubscriptionHandler, а создание клавиатуры вынести отдельно
        context.clearState(message.from.id, message.chat.id);
    }

    /**
     * Ввод таймфрейма для подписки.
     * @param context
     * @param callback
     */
    @CallbackHandler(regex = "deleteSubscription-")
    public void subscriptionDelete(BotContext context, CallbackQuery callback) {
        var data = callback.data.split("-");
        var timeFrame = data[4];
        var ticker = data[2];
        context.answerCallbackQuery(callback.id).exec();
        context.clearState(callback.from.id, callback.message.chat.id);
        context.setState(callback.from.id, WAITING_TO_TIMEFRAME_CREATE.name());
        String message = futoiSubscriptionService.deleteSubscription(ticker, timeFrame, callback.message.from.id);
        //Нужно реализовать хранилище состояний на redis чтобы сохранять информацию о тикере, таймфрейме и интервале в сессии
        context.editMessageText(message, callback.message.chat.id,
                        callback.message.message_id)
                .replyMarkup(callback.message.reply_markup)
                .exec();
    }



}
