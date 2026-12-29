package com.skillbox.cryptobot.configuration;

import com.skillbox.cryptobot.bot.CryptoBot;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

@Configuration
@Slf4j
public class TelegramBotConfiguration {

    @Bean
    TelegramBotsApi telegramBotsApi(CryptoBot cryptoBot) {
        try {
            TelegramBotsApi botsApi = new TelegramBotsApi(DefaultBotSession.class);
            botsApi.registerBot(cryptoBot);
            log.info("Бот зарегистрирован в Telegram");
            return botsApi;
        } catch (TelegramApiException e) {
            log.error("Не удалось зарегистрировать бота в Telegram", e);
            throw new IllegalStateException("Не удалось зарегистрировать бота в Telegram", e);
        }
    }
}
