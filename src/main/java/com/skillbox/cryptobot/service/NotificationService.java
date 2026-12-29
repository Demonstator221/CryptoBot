package com.skillbox.cryptobot.service;

import com.skillbox.cryptobot.bot.TelegramMessageSender;
import com.skillbox.cryptobot.configuration.NotifyProperties;
import com.skillbox.cryptobot.entity.Subscriber;
import com.skillbox.cryptobot.utils.MessageText;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

/**
 * Рассылает подписчикам уведомления «Пора покупать».
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final SubscriberService subscriberService;
    private final TelegramMessageSender messageSender;
    private final NotifyProperties notifyProperties;

    /**
     * Уведомляет подписчиков, у которых желаемая стоимость выше текущей.
     *
     * @param currentPrice текущая стоимость биткоина в USD
     */
    public void notifySubscribersAboutPrice(double currentPrice) {
        Instant now = Instant.now();
        List<Subscriber> subscribers = subscriberService.findSubscribersToNotify(
                currentPrice, now, notifyProperties.getMinInterval());
        log.info("Найдено подписчиков для уведомления: {}", subscribers.size());
        subscribers.forEach(subscriber -> sendNotification(subscriber, currentPrice, now));
    }

    private void sendNotification(Subscriber subscriber, double currentPrice, Instant now) {
        try {
            messageSender.sendMessage(
                    subscriber.getTelegramUserId(), MessageText.purchaseNotification(currentPrice));
        } catch (TelegramApiException e) {
            log.error("Не удалось отправить уведомление пользователю {}",
                    subscriber.getTelegramUserId(), e);
            return;
        }
        try {
            subscriberService.markNotified(subscriber, now);
        } catch (RuntimeException e) {
            log.error("Не удалось сохранить время уведомления пользователя {}",
                    subscriber.getTelegramUserId(), e);
        }
    }
}
