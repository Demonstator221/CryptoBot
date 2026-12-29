package com.skillbox.cryptobot.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Пользователь бота и его подписка на стоимость биткоина.
 *
 * <p>Таблица {@code subscribers} (в PostgreSQL имя без кавычек приводится к нижнему регистру):
 * <ul>
 *   <li>{@code id} — UUID записи;</li>
 *   <li>{@code telegram_user_id} — ID пользователя в Telegram;</li>
 *   <li>{@code price} — цена, на которую подписан пользователь, {@code NULL} — подписки нет;</li>
 *   <li>{@code last_notified_at} — когда пользователю последний раз отправляли уведомление.</li>
 * </ul>
 */
@Entity
@Table(name = "subscribers")
@Getter
@Setter
@NoArgsConstructor
public class Subscriber {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "telegram_user_id", nullable = false, unique = true)
    private Long telegramUserId;

    /**
     * Желаемая стоимость биткоина в USD; {@code null}, если активной подписки нет.
     */
    @Column(name = "price")
    private Double price;

    /**
     * Момент последнего уведомления пользователя; {@code null}, если уведомлений ещё не было.
     */
    @Column(name = "last_notified_at")
    private Instant lastNotifiedAt;

    /**
     * Создаёт нового пользователя без активной подписки.
     *
     * @param telegramUserId ID пользователя в Telegram
     * @return сущность с заполненным ID пользователя и {@code null} в поле цены
     */
    public static Subscriber of(long telegramUserId) {
        Subscriber subscriber = new Subscriber();
        subscriber.setTelegramUserId(telegramUserId);
        return subscriber;
    }
}
