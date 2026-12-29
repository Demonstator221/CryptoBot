package com.skillbox.cryptobot.service;

import com.skillbox.cryptobot.entity.Subscriber;
import com.skillbox.cryptobot.repository.SubscriberRepository;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Операции с подписками пользователей.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class SubscriberService {

    private final SubscriberRepository subscriberRepository;

    /**
     * Возвращает пользователя, создавая запись при первом обращении к боту.
     *
     * @param telegramUserId ID пользователя в Telegram
     * @return сохранённый пользователь
     */
    public Subscriber registerIfAbsent(long telegramUserId) {
        return subscriberRepository.findByTelegramUserId(telegramUserId)
                .orElseGet(() -> createSubscriber(telegramUserId));
    }

    /**
     * Создаёт новую подписку или перезаписывает стоимость уже существующей.
     *
     * @param telegramUserId ID пользователя в Telegram
     * @param price          желаемая стоимость биткоина в USD
     */
    public void subscribe(long telegramUserId, double price) {
        Subscriber subscriber = registerIfAbsent(telegramUserId);
        subscriber.setPrice(price);
        subscriberRepository.save(subscriber);
    }

    /**
     * Возвращает стоимость, на которую подписан пользователь.
     *
     * @param telegramUserId ID пользователя в Telegram
     * @return стоимость подписки либо пустой {@link Optional}, если подписки нет
     */
    public Optional<Double> findSubscriptionPrice(long telegramUserId) {
        return subscriberRepository.findByTelegramUserId(telegramUserId)
                .map(Subscriber::getPrice);
    }

    /**
     * Отменяет подписку пользователя: записывает {@code null} в поле цены.
     *
     * @param telegramUserId ID пользователя в Telegram
     * @return {@code true}, если активная подписка была и её отменили
     */
    public boolean unsubscribe(long telegramUserId) {
        Optional<Subscriber> subscribed = subscriberRepository.findByTelegramUserId(telegramUserId)
                .filter(subscriber -> subscriber.getPrice() != null);
        subscribed.ifPresent(subscriber -> {
            subscriber.setPrice(null);
            subscriberRepository.save(subscriber);
        });
        return subscribed.isPresent();
    }

    /**
     * Возвращает подписчиков, которым нужно отправить уведомление о цене.
     *
     * @param currentPrice           текущая стоимость биткоина в USD
     * @param now                    текущий момент времени
     * @param minNotificationInterval минимальный интервал между уведомлениями
     * @return подписчики, у которых желаемая цена выше текущей и которых давно не уведомляли
     */
    public List<Subscriber> findSubscribersToNotify(
            double currentPrice, Instant now, Duration minNotificationInterval) {
        return subscriberRepository.findAllSubscribedAbove(currentPrice).stream()
                .filter(subscriber -> isNotificationAllowed(subscriber, now, minNotificationInterval))
                .toList();
    }

    /**
     * Сохраняет момент последнего уведомления пользователя.
     *
     * @param subscriber  подписчик
     * @param notifiedAt  момент отправки уведомления
     */
    public void markNotified(Subscriber subscriber, Instant notifiedAt) {
        subscriber.setLastNotifiedAt(notifiedAt);
        subscriberRepository.save(subscriber);
    }

    private boolean isNotificationAllowed(
            Subscriber subscriber, Instant now, Duration minNotificationInterval) {
        Instant lastNotifiedAt = subscriber.getLastNotifiedAt();
        return lastNotifiedAt == null
                || !lastNotifiedAt.plus(minNotificationInterval).isAfter(now);
    }

    private Subscriber createSubscriber(long telegramUserId) {
        try {
            return subscriberRepository.save(Subscriber.of(telegramUserId));
        } catch (RuntimeException e) {
            log.warn("Не удалось создать пользователя {}", telegramUserId, e);
            return subscriberRepository.findByTelegramUserId(telegramUserId)
                    .orElseThrow(() -> new IllegalStateException(
                            "Пользователь " + telegramUserId + " не найден после ошибки создания", e));
        }
    }
}
