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
 * Обработка команды вывода текущей подписки пользователя.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class GetSubscriptionCommand extends AbstractBotCommand {

    private final SubscriberService subscriberService;

    @Override
    public String getCommandIdentifier() {
        return "get_subscription";
    }

    @Override
    public String getDescription() {
        return "Возвращает текущую подписку";
    }

    @Override
    protected void execute(AbsSender absSender, Message message, String[] arguments)
            throws TelegramApiException {
        String text = subscriberService.findSubscriptionPrice(message.getFrom().getId())
                .map(MessageText::activeSubscription)
                .orElse(MessageText.NO_ACTIVE_SUBSCRIPTION);
        answer(absSender, message, text);
    }
}
