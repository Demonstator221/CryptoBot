package com.skillbox.cryptobot.bot.command;

import com.skillbox.cryptobot.utils.MessageText;
import lombok.extern.slf4j.Slf4j;
import org.telegram.telegrambots.extensions.bots.commandbot.commands.IBotCommand;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.bots.AbsSender;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

/**
 * Базовый класс команд бота: отправляет ответ пользователю и обрабатывает ошибки.
 */
@Slf4j
public abstract class AbstractBotCommand implements IBotCommand {

    /**
     * Выполняет команду и отправляет её результат.
     *
     * <p>Ошибка Telegram логируется, ошибка бизнес-логики дополнительно сообщается пользователю.
     *
     * @param absSender отправитель сообщений
     * @param message   сообщение с командой
     * @param arguments аргументы команды
     */
    @Override
    public final void processMessage(AbsSender absSender, Message message, String[] arguments) {
        try {
            execute(absSender, message, arguments);
        } catch (TelegramApiException e) {
            log.error("Не удалось отправить ответ на команду /{}", getCommandIdentifier(), e);
        } catch (RuntimeException e) {
            log.error("Не удалось выполнить команду /{}", getCommandIdentifier(), e);
            answerAboutFailure(absSender, message);
        }
    }

    /**
     * Обрабатывает команду и отправляет ответ.
     *
     * @param absSender отправитель сообщений
     * @param message   сообщение с командой
     * @param arguments аргументы команды
     * @throws TelegramApiException если Telegram отклонил запрос
     */
    protected abstract void execute(AbsSender absSender, Message message, String[] arguments)
            throws TelegramApiException;

    /**
     * Отправляет текстовый ответ в чат, из которого пришла команда.
     *
     * @param absSender отправитель сообщений
     * @param message   сообщение с командой
     * @param text      текст ответа
     * @throws TelegramApiException если Telegram отклонил запрос
     */
    protected void answer(AbsSender absSender, Message message, String text)
            throws TelegramApiException {
        absSender.execute(SendMessage.builder()
                .chatId(message.getChatId())
                .text(text)
                .build());
    }

    private void answerAboutFailure(AbsSender absSender, Message message) {
        try {
            answer(absSender, message, MessageText.INTERNAL_ERROR);
        } catch (TelegramApiException | RuntimeException e) {
            log.error("Не удалось сообщить пользователю об ошибке", e);
        }
    }
}
