package com.skillbox.cryptobot.utils;

import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Разбирает и проверяет аргументы команды подписки с помощью регулярных выражений.
 */
public final class PriceParser {

    /**
     * Команда с одним аргументом: {@code /subscribe 34600} или {@code /subscribe@CryptoBot 34600}.
     */
    private static final Pattern SUBSCRIBE_COMMAND =
            Pattern.compile("^/subscribe(?:@\\w+)?\\s+(\\S+)\\s*$");

    /**
     * Стоимость: целое число до 9 цифр и необязательная дробная часть из одной или двух цифр.
     */
    private static final Pattern PRICE_VALUE = Pattern.compile("^\\d{1,9}(?:[.,]\\d{1,2})?$");

    private static final String DECIMAL_SEPARATOR = ",";
    private static final String DOT = ".";

    private PriceParser() {
    }

    /**
     * Возвращает стоимость из текста команды {@code /subscribe 34600}.
     *
     * <p>Дробная часть может быть отделена точкой или запятой. Любой другой ввод
     * (отсутствие аргумента, текст, отрицательное число, ноль) считается некорректным.
     *
     * @param commandText полный текст сообщения с командой
     * @return стоимость в USD либо пустой {@link Optional}, если ввод некорректен
     */
    public static Optional<Double> parseSubscriptionPrice(String commandText) {
        if (commandText == null) {
            return Optional.empty();
        }
        Matcher matcher = SUBSCRIBE_COMMAND.matcher(commandText.trim());
        if (!matcher.matches()) {
            return Optional.empty();
        }
        String rawPrice = matcher.group(1);
        if (!PRICE_VALUE.matcher(rawPrice).matches()) {
            return Optional.empty();
        }
        double price = Double.parseDouble(rawPrice.replace(DECIMAL_SEPARATOR, DOT));
        return price > 0 ? Optional.of(price) : Optional.empty();
    }
}
