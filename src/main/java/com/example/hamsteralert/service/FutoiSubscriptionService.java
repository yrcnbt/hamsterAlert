package com.example.hamsteralert.service;

import com.example.hamsteralert.model.Subscription;
import com.example.hamsteralert.model.SubscriptionSession;
import com.example.hamsteralert.model.Ticker;
import com.example.hamsteralert.model.User;
import com.example.hamsteralert.repository.SubscriptionRepository;
import com.example.hamsteralert.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.natanimn.telebof.types.keyboard.InlineKeyboardButton;
import io.github.natanimn.telebof.types.keyboard.InlineKeyboardMarkup;
import io.github.natanimn.telebof.types.updates.Message;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import static com.example.hamsteralert.model.ChatState.WAITING_TO_INTERVAL;
import static com.example.hamsteralert.model.ChatState.WAITING_TO_TIMEFRAME_CREATE;

@Service
@RequiredArgsConstructor
public class FutoiSubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final UserRepository userRepository;
    private final FutoiProcessorService futoiProcessorService;

    private Integer stringButtonsSize = 3;
    @Value("${redis.ttl}")
    private Long redisTtl;
    @Autowired
    private RedisTemplate<String, SubscriptionSession> redisSubscriprionTemplate;

    private static final String SESSION_EMPTY_MESSAGE = "Информация о текущей сессии не найдена, начни добавление подписки сначала";

    public List<Subscription> getSubscriptions(Long userId) {
        return subscriptionRepository.findAllByUserId(userId);
    }

    public InlineKeyboardMarkup getTickersExcludeActiveSub(Long userId) {

        var subTickers = subscriptionRepository.findAllTickersByUserId(userId);
        var tickers = Arrays.stream(Ticker.values())
                .filter(t -> !subTickers.contains(t))
                .toList();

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
        keyboard.addKeyboard(new InlineKeyboardButton("В главное меню", "menu"));

        return keyboard;

    }

    public String getSubscriptionInfo(Long timeframe, Ticker ticker) {
        Subscription subscription = subscriptionRepository.findByTimeframeAndTicker(timeframe, ticker);
        return futoiProcessorService.futoiBySubscription(subscription);
    }

    public InlineKeyboardMarkup getTickersActiveSub(Long userId) {

        var tickers = subscriptionRepository.findAllTickersByUserId(userId);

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
        keyboard.addKeyboard(new InlineKeyboardButton("В меню подписок", "subscription"));
        keyboard.addKeyboard(new InlineKeyboardButton("В главное меню", "menu"));

        return keyboard;

    }

    public InlineKeyboardMarkup getActiveSubForTicker(Long userId, Ticker ticker) {

        var subscriptions = subscriptionRepository.findAllByUserIdAndTicker(userId, ticker);
        var keyboard = new InlineKeyboardMarkup();
        subscriptions.forEach(sub -> keyboard.addKeyboard(new InlineKeyboardButton("Таймфрейм - " +
                sub.getTimeframe(), "timeframe-" + sub.getTimeframe() + "-" + "ticker-" + ticker)));

        return keyboard;

    }

    public String createSubscription(String ticker, Long userId) {
        Ticker tickerValue;
        try {
            tickerValue  = Ticker.valueOf(ticker);
        } catch (IllegalArgumentException e) {
            return "Введен неправильный тикер";
        }


        SubscriptionSession subscriptionSession = new SubscriptionSession();
        subscriptionSession.setTicker(Ticker.valueOf(ticker));
        subscriptionSession.setState(WAITING_TO_TIMEFRAME_CREATE);
        subscriptionSession.setUserId(userId);

        redisSubscriprionTemplate.opsForValue().set(userId.toString(),
                subscriptionSession,
                Duration.ofMinutes(redisTtl));
        return "Введи таймфрейм на котором хотел бы получать уведомления, в минутах";
    }

    public String fillTimeframe(Message message) {
        Long userId = message.from.id;
        SubscriptionSession subscriptionSession = redisSubscriprionTemplate.opsForValue().get(userId.toString());
        if (Objects.isNull(subscriptionSession)) {
            return SESSION_EMPTY_MESSAGE;
        }
        Long parsed;
        try {
             parsed = Long.valueOf(message.text);
        } catch (NumberFormatException e) {
            return "Введи таймфрейм в числовом формате";
        }
        if (Boolean.TRUE.equals(subscriptionRepository
                .existsByTickerAndTimeframeAndUserId(subscriptionSession.getTicker(), subscriptionSession.getTimeFrame(), userId))) {
            return "У тебя уже есть подписка на на такой таймфрейм по этому тикеру";
        }
        subscriptionSession.setTimeFrame(parsed);
        subscriptionSession.setState(WAITING_TO_INTERVAL);
        subscriptionSession.setMessagesForDelete(List.of(message.message_id));

        redisSubscriprionTemplate.opsForValue().set(userId.toString(),
                subscriptionSession,
                Duration.ofMinutes(redisTtl));
        return "Введи шаг, при котором ты хотел бы получать уведомления по указанному тикеру";
    }

    public String fillInterval(Message message) {
        Long userId = message.from.id;
        SubscriptionSession subscriptionSession = redisSubscriprionTemplate.opsForValue().get(userId.toString());
        if (Objects.isNull(subscriptionSession)) {
            return SESSION_EMPTY_MESSAGE;
        }
        Long parsed;
        try {
            parsed = Long.valueOf(message.text);
        } catch (NumberFormatException e) {
            return "Необходимо вводить шаг в числовом формате";
        }
        subscriptionSession.setInterval(parsed);
        subscriptionSession.getMessagesForDelete().add(message.message_id);

        subscriptionRepository.save(mapSessionToSubscription(subscriptionSession));
        redisSubscriprionTemplate.delete(userId.toString());
        return "Подписка добавлена";
    }

    public String deleteSubscription(String ticker, String timeframe, Long userId) {
        subscriptionRepository
                .findByTickerAndTimeframeAndUserId(Ticker.valueOf(ticker), Long.valueOf(timeframe), userId)
                .ifPresent(subscriptionRepository::delete);

        return "Подписка удалена";

    }

    private Subscription mapSessionToSubscription(SubscriptionSession session) {
        return Subscription.builder()
                .difference(session.getInterval())
                .timeframe(session.getTimeFrame())
                .ticker(session.getTicker())
                .user(userRepository.findById(session.getUserId()).get())
                .build();
    }



}
