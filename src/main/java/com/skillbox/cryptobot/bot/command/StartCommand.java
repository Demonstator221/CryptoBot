package com.skillbox.cryptobot.bot.command;

import com.skillbox.cryptobot.service.SubscriberService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.bots.AbsSender;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

/**
 * Обработка команды начала работы с ботом.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class StartCommand extends AbstractBotCommand {

    private static final String WELCOME_MESSAGE = """
      Привет! Данный бот помогает отслеживать стоимость биткоина.
      Поддерживаемые команды:
      /get_price - получить стоимость биткоина
      /subscribe [стоимость] - подписаться на стоимость биткоина
      /get_subscription - посмотреть текущую подписку
      /unsubscribe - отменить подписку
      """;

    private final SubscriberService subscriberService;

    @Override
    public String getCommandIdentifier() {
        return "start";
    }

    @Override
    public String getDescription() {
        return "Запускает бота";
    }

    @Override
    protected void execute(AbsSender absSender, Message message, String[] arguments)
            throws TelegramApiException {
        long telegramUserId = message.getFrom().getId();
        subscriberService.registerIfAbsent(telegramUserId);
        log.info("Пользователь {} запустил бота", telegramUserId);
        answer(absSender, message, WELCOME_MESSAGE);
    }
}
