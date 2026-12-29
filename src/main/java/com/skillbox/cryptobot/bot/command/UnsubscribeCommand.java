package com.skillbox.cryptobot.bot.command;

import com.skillbox.cryptobot.service.SubscriberService;
import com.skillbox.cryptobot.utils.MessageText;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.bots.AbsSender;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

/**
 * Обработка команды отмены подписки на курс валюты.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UnsubscribeCommand extends AbstractBotCommand {

    private final SubscriberService subscriberService;

    @Override
    public String getCommandIdentifier() {
        return "unsubscribe";
    }

    @Override
    public String getDescription() {
        return "Отменяет подписку пользователя";
    }

    @Override
    protected void execute(AbsSender absSender, Message message, String[] arguments)
            throws TelegramApiException {
        long telegramUserId = message.getFrom().getId();
        boolean subscriptionWasActive = subscriberService.unsubscribe(telegramUserId);
        log.info("Пользователь {} отменил подписку, активная подписка была: {}",
                telegramUserId, subscriptionWasActive);
        answer(absSender, message, subscriptionWasActive
                ? MessageText.SUBSCRIPTION_CANCELLED
                : MessageText.SUBSCRIPTION_CANCELLED + ". " + MessageText.NO_ACTIVE_SUBSCRIPTION);
    }
}
