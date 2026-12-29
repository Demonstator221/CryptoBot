package com.skillbox.cryptobot.configuration;

import java.time.Duration;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Настройки мониторинга курса биткоина и уведомлений подписчиков.
 */
@Component
@ConfigurationProperties(prefix = "telegram.bot.notify")
@Getter
@Setter
public class NotifyProperties {

    /**
     * Как часто сервис запрашивает актуальный курс биткоина (по умолчанию — 2 минуты).
     */
    private Duration checkInterval = Duration.ofMinutes(2);

    /**
     * Минимальный интервал между уведомлениями одному и тому же пользователю
     * (по умолчанию — 10 минут).
     */
    private Duration minInterval = Duration.ofMinutes(10);
}
