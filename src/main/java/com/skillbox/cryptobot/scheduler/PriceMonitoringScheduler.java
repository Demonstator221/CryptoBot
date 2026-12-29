package com.skillbox.cryptobot.scheduler;

import com.skillbox.cryptobot.service.CryptoCurrencyService;
import com.skillbox.cryptobot.service.NotificationService;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Периодически запрашивает курс биткоина и рассылает уведомления подписчикам.
 *
 * <p>Интервал задаётся параметром {@code telegram.bot.notify.check-interval}.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class PriceMonitoringScheduler {

    private final CryptoCurrencyService cryptoCurrencyService;
    private final NotificationService notificationService;

    /**
     * Обновляет курс биткоина и уведомляет подписчиков, у которых желаемая цена выше текущей.
     */
    @Scheduled(fixedDelayString = "#{@notifyProperties.checkInterval.toMillis()}")
    public void monitorBitcoinPrice() {
        try {
            double currentPrice = cryptoCurrencyService.refreshBitcoinPrice();
            notificationService.notifySubscribersAboutPrice(currentPrice);
        } catch (IOException e) {
            log.error("Не удалось получить курс биткоина у Binance", e);
        } catch (RuntimeException e) {
            log.error("Ошибка при рассылке уведомлений о курсе биткоина", e);
        }
    }
}
