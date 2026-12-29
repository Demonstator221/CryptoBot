package com.skillbox.cryptobot.bot;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

/**
 * Отправляет сообщения пользователям от имени бота из фоновых задач.
 */
@Component
@RequiredArgsConstructor
public class TelegramMessageSender {

    private final CryptoBot cryptoBot;

    /**
     * Отправляет текстовое сообщение в чат.
     *
     * <p>Для приватного чата ID чата совпадает с ID пользователя в Telegram.
     *
     * @param chatId ID чата получателя
     * @param text   текст сообщения
     * @throws TelegramApiException если Telegram отклонил запрос
     */
    public void sendMessage(long chatId, String text) throws TelegramApiException {
        cryptoBot.execute(SendMessage.builder()
                .chatId(chatId)
                .text(text)
                .build());
    }
}
