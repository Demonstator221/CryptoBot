package com.skillbox.cryptobot.bot.command;

import com.skillbox.cryptobot.service.CryptoCurrencyService;
import com.skillbox.cryptobot.utils.MessageText;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.bots.AbsSender;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

/**
 * Обработка команды получения текущей стоимости валюты.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class GetPriceCommand extends AbstractBotCommand {

    private final CryptoCurrencyService service;

    @Override
    public String getCommandIdentifier() {
        return "get_price";
    }

    @Override
    public String getDescription() {
        return "Возвращает цену биткоина в USD";
    }

    @Override
    protected void execute(AbsSender absSender, Message message, String[] arguments)
            throws TelegramApiException {
        try {
            double price = service.getBitcoinPrice();
            answer(absSender, message, MessageText.currentPrice(price));
        } catch (IOException e) {
            log.error("Не удалось получить курс биткоина для команды /get_price", e);
            answer(absSender, message, MessageText.PRICE_UNAVAILABLE);
        }
    }
}
