package constants.id;

import config.YamlConfig;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ItemIdTest {

    @Test
    void isCashPackage() {
        assertTrue(ItemId.isCashPackage(9102237));
    }

    @Test
    void isNotCashPackage() {
        assertFalse(ItemId.isCashPackage(4000000));
    }

    @Test
    void configuredNxCardValuesAreUsed() {
        int original100 = YamlConfig.config.server.NX_CARD_100_VALUE;
        int original250 = YamlConfig.config.server.NX_CARD_250_VALUE;
        try {
            YamlConfig.config.server.NX_CARD_100_VALUE = 300;
            YamlConfig.config.server.NX_CARD_250_VALUE = 750;

            assertEquals(300, ItemId.getNxCardValue(ItemId.NX_CARD_100));
            assertEquals(750, ItemId.getNxCardValue(ItemId.NX_CARD_250));
        } finally {
            YamlConfig.config.server.NX_CARD_100_VALUE = original100;
            YamlConfig.config.server.NX_CARD_250_VALUE = original250;
        }
    }

    @Test
    void nonPositiveNxCardValuesFallBackToOriginal() {
        int original100 = YamlConfig.config.server.NX_CARD_100_VALUE;
        int original250 = YamlConfig.config.server.NX_CARD_250_VALUE;
        try {
            YamlConfig.config.server.NX_CARD_100_VALUE = 0;
            YamlConfig.config.server.NX_CARD_250_VALUE = -1;

            assertEquals(100, ItemId.getNxCardValue(ItemId.NX_CARD_100));
            assertEquals(250, ItemId.getNxCardValue(ItemId.NX_CARD_250));
        } finally {
            YamlConfig.config.server.NX_CARD_100_VALUE = original100;
            YamlConfig.config.server.NX_CARD_250_VALUE = original250;
        }
    }

    @Test
    void nonNxItemHasNoNxCardValue() {
        assertEquals(0, ItemId.getNxCardValue(4000000));
    }
}
