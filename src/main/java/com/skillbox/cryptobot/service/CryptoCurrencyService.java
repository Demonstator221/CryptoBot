package com.skillbox.cryptobot.service;

import com.skillbox.cryptobot.client.BinanceClient;
import com.skillbox.cryptobot.configuration.NotifyProperties;
import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicReference;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Хранит последний известный курс биткоина и обновляет его запросом к Binance.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CryptoCurrencyService {

    private final BinanceClient client;
    private final NotifyProperties notifyProperties;
    private final AtomicReference<PriceSnapshot> snapshot = new AtomicReference<>();

    /**
     * Возвращает актуальную стоимость биткоина в USD.
     *
     * <p>Если сохранённый курс старше {@code telegram.bot.notify.check-interval},
     * курс запрашивается у Binance заново.
     *
     * @return стоимость биткоина в USD
     * @throws IOException если Binance недоступна или вернула некорректный ответ
     */
    public double getBitcoinPrice() throws IOException {
        PriceSnapshot current = snapshot.get();
        if (current == null || current.isStale(notifyProperties.getCheckInterval())) {
            return refreshBitcoinPrice();
        }
        return current.value();
    }

    /**
     * Запрашивает курс биткоина у Binance и запоминает его.
     *
     * @return свежее значение курса в USD
     * @throws IOException если Binance недоступна или вернула некорректный ответ
     */
    public double refreshBitcoinPrice() throws IOException {
        double freshPrice = client.getBitcoinPrice();
        snapshot.set(new PriceSnapshot(freshPrice, Instant.now()));
        log.info("Курс биткоина обновлён: {} USD", freshPrice);
        return freshPrice;
    }

    /**
     * Сохранённый курс и время его получения.
     */
    private record PriceSnapshot(double value, Instant fetchedAt) {

        boolean isStale(Duration maxAge) {
            return fetchedAt.plus(maxAge).isBefore(Instant.now());
        }
    }
}
