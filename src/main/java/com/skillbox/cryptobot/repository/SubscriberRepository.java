package com.skillbox.cryptobot.repository;

import com.skillbox.cryptobot.entity.Subscriber;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * Доступ к таблице подписчиков через Hibernate.
 */
@Repository
@RequiredArgsConstructor
public class SubscriberRepository {

    private static final String FIND_BY_TELEGRAM_USER_ID =
            "select s from Subscriber s where s.telegramUserId = :telegramUserId";
    private static final String FIND_SUBSCRIBED_ABOVE_PRICE =
            "select s from Subscriber s where s.price is not null and s.price > :price";

    private final HibernateSessionExecutor executor;

    /**
     * Ищет пользователя по его ID в Telegram.
     *
     * @param telegramUserId ID пользователя в Telegram
     * @return найденный пользователь либо пустой {@link Optional}
     */
    public Optional<Subscriber> findByTelegramUserId(long telegramUserId) {
        return executor.inTransaction(session -> session
                .createQuery(FIND_BY_TELEGRAM_USER_ID, Subscriber.class)
                .setParameter("telegramUserId", telegramUserId)
                .uniqueResultOptional());
    }

    /**
     * Создаёт новую запись или обновляет существующую.
     *
     * @param subscriber сохраняемая сущность
     * @return управляемая копия сущности
     */
    public Subscriber save(Subscriber subscriber) {
        return executor.inTransaction(session -> session.merge(subscriber));
    }

    /**
     * Возвращает всех подписчиков с активной подпиской выше указанной цены.
     *
     * @param price текущая стоимость биткоина
     * @return список подписчиков, у которых желаемая цена выше текущей
     */
    public List<Subscriber> findAllSubscribedAbove(double price) {
        return executor.inTransaction(session -> session
                .createQuery(FIND_SUBSCRIBED_ABOVE_PRICE, Subscriber.class)
                .setParameter("price", price)
                .getResultList());
    }
}
