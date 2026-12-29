package com.skillbox.cryptobot.utils;

/**
 * Тексты сообщений бота.
 */
public final class MessageText {

    public static final String NO_ACTIVE_SUBSCRIPTION = "Активные подписки отсутствуют";
    public static final String SUBSCRIPTION_CANCELLED = "Подписка отменена";
    public static final String PRICE_UNAVAILABLE =
            "Не удалось получить стоимость биткоина. Попробуйте позже.";
    public static final String INVALID_SUBSCRIBE_INPUT =
            "Некорректная стоимость. Пример команды: /subscribe 34600";
    public static final String INTERNAL_ERROR =
            "Не удалось выполнить команду. Попробуйте позже.";
    public static final String UNKNOWN_INPUT = """
      Я понимаю только команды. Доступные команды:
      /get_price - получить стоимость биткоина
      /subscribe [стоимость] - подписаться на стоимость биткоина
      /get_subscription - посмотреть текущую подписку
      /unsubscribe - отменить подписку""";

    private MessageText() {
    }

    public static String currentPrice(double price) {
        return "Текущая цена биткоина " + TextUtil.toString(price) + " USD";
    }

    public static String subscriptionCreated(double price) {
        return "Новая подписка создана на стоимость " + TextUtil.toString(price);
    }

    public static String activeSubscription(double price) {
        return "Вы подписаны на стоимость биткоина " + TextUtil.toString(price) + " USD";
    }

    public static String purchaseNotification(double price) {
        return "Пора покупать, стоимость биткоина " + TextUtil.toString(price);
    }
}
