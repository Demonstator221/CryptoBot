package com.skillbox.cryptobot;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import com.skillbox.cryptobot.utils.PriceParser;
import org.junit.jupiter.api.Test;

class PriceParserTest {

    @Test
    void parsesIntegerPrice() {
        assertEquals(Optional.of(34600.0), PriceParser.parseSubscriptionPrice("/subscribe 34600"));
    }

    @Test
    void parsesPriceWithFractionAndBotName() {
        assertEquals(Optional.of(9999999.12),
                PriceParser.parseSubscriptionPrice("/subscribe@CryptoBot 9999999.12"));
    }

    @Test
    void parsesPriceWithCommaSeparator() {
        assertEquals(Optional.of(34600.5),
                PriceParser.parseSubscriptionPrice("/subscribe 34600,5"));
    }

    @Test
    void rejectsMissingArgument() {
        assertTrue(PriceParser.parseSubscriptionPrice("/subscribe").isEmpty());
    }

    @Test
    void rejectsTextInsteadOfPrice() {
        assertTrue(PriceParser.parseSubscriptionPrice("/subscribe abc").isEmpty());
    }

    @Test
    void rejectsNegativeAndZeroPrice() {
        assertTrue(PriceParser.parseSubscriptionPrice("/subscribe -100").isEmpty());
        assertTrue(PriceParser.parseSubscriptionPrice("/subscribe 0").isEmpty());
    }

    @Test
    void rejectsExtraArguments() {
        assertTrue(PriceParser.parseSubscriptionPrice("/subscribe 34600 40000").isEmpty());
    }

    @Test
    void rejectsNullText() {
        assertTrue(PriceParser.parseSubscriptionPrice(null).isEmpty());
    }
}
