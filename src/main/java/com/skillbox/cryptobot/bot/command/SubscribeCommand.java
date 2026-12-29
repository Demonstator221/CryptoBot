package com.skillbox.cryptobot.bot.command;

import com.skillbox.cryptobot.service.CryptoCurrencyService;
import com.skillbox.cryptobot.service.SubscriberService;
import com.skillbox.cryptobot.utils.MessageText;
import com.skillbox.cryptobot.utils.PriceParser;
import java.io.IOException;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.bots.AbsSender;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

/**
 * Обработка команды подписки на курс валюты.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class SubscribeCommand extends AbstractBotCommand {

    private final SubscriberService subscriberService;
    private final CryptoCurrencyService cryptoCurrencyService;

    @Override
    public String getCommandIdentifier() {
        return "subscribe";
    }

    @Override
    public String getDescription() {
        return "Подписывает пользователя на стоимость биткоина";
    }

    @Override
    protected void execute(AbsSender absSender, Message message, String[] arguments)
            throws TelegramApiException {
        Optional<Double> price = PriceParser.parseSubscriptionPrice(message.getText());
        if (price.isEmpty()) {
            log.info("Некорректный ввод команды /subscribe: {}", message.getText());
            answer(absSender, message, MessageText.INVALID_SUBSCRIBE_INPUT);
            return;
        }
        long telegramUserId = message.getFrom().getId();
        subscriberService.subscribe(telegramUserId, price.get());
        log.info("Пользователь {} подписан на стоимость {}", telegramUserId, price.get());
        sendCurrentPrice(absSender, message);
        answer(absSender, message, MessageText.subscriptionCreated(price.get()));
    }

    private void sendCurrentPrice(AbsSender absSender, Message message)
            throws TelegramApiException {
        try {
            double currentPrice = cryptoCurrencyService.getBitcoinPrice();
            answer(absSender, message, MessageText.currentPrice(currentPrice));
        } catch (IOException e) {
            log.error("Не удалось получить текущий курс биткоина для команды /subscribe", e);
            answer(absSender, message, MessageText.PRICE_UNAVAILABLE);
        }
    }
}
