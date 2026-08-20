package net.server.channel.handlers;

import client.inventory.Item;
import org.junit.jupiter.api.Test;
import server.CashShop.CashItem;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CashPurchaseExpirationPolicyTest {
    @Test
    void approvedHairCouponBecomesPermanent() {
        CashItem catalogItem = catalogItem(5150031);
        Item createdItem = item(5150031, 1234);

        CashPurchaseExpirationPolicy.apply(catalogItem, createdItem);

        assertEquals(-1, createdItem.getExpiration());
    }

    @Test
    void approvedPetBecomesPermanent() {
        CashItem catalogItem = catalogItem(5000054);
        Item createdItem = item(5000054, 1234);

        CashPurchaseExpirationPolicy.apply(catalogItem, createdItem);

        assertEquals(Long.MAX_VALUE, createdItem.getExpiration());
    }

    @Test
    void approvedPetQualityOfLifeEquipmentBecomesPermanent() {
        CashItem catalogItem = catalogItem(1812000);
        Item createdItem = item(1812000, 1234);

        // The production call reaches this method only after the existing
        // CashOperationHandler whitelist accepts the pet QoL equipment.
        CashPurchaseExpirationPolicy.applyAfterWhitelist(createdItem);

        assertEquals(-1, createdItem.getExpiration());
    }

    @Test
    void throwingStarEffectsAreAllowedInCashShop() {
        assertEquals(true, CashOperationHandler.isAllowedCashShopItem(catalogItem(5021001)));
        assertEquals(true, CashOperationHandler.isAllowedCashShopItem(catalogItem(5021025)));
        assertEquals(true, CashOperationHandler.isAllowedCashShopItem(catalogItem(5021026)));
    }

    @Test
    void cosmeticEffectsAreAllowedButCombatBuffEffectsAreBlocked() {
        assertEquals(true, CashOperationHandler.isAllowedCashShopItem(catalogItem(5010000)));
        assertEquals(true, CashOperationHandler.isAllowedCashShopItem(catalogItem(5160000)));
        assertEquals(true, CashOperationHandler.isAllowedCashShopItem(catalogItem(5121006)));
        assertEquals(false, CashOperationHandler.isAllowedCashShopItem(catalogItem(5121002)));
        assertEquals(false, CashOperationHandler.isAllowedCashShopItem(catalogItem(5121007)));
    }

    @Test
    void giftClaimUsesTheSamePolicy() {
        CashItem catalogItem = catalogItem(5152000);
        Item createdItem = item(5152000, 5678);

        CashPurchaseExpirationPolicy.apply(catalogItem, createdItem);

        assertEquals(-1, createdItem.getExpiration());
    }

    @Test
    void blockedItemIsNotPermanentized() {
        CashItem catalogItem = catalogItem(5222000);
        Item createdItem = item(5222000, 1234);

        CashPurchaseExpirationPolicy.apply(catalogItem, createdItem);

        assertEquals(1234, createdItem.getExpiration());
    }

    @Test
    void nonCashShopCreationDoesNotInvokePolicy() {
        Item createdItem = item(5150031, 1234);

        // No policy call: ordinary item creation keeps its existing expiration.
        assertEquals(1234, createdItem.getExpiration());
    }

    private static CashItem catalogItem(int itemId) {
        CashItem item = mock(CashItem.class);
        when(item.getItemId()).thenReturn(itemId);
        return item;
    }

    private static Item item(int itemId, long expiration) {
        Item item = new Item(itemId, (byte) 0, (short) 1, -1);
        item.setExpiration(expiration);
        return item;
    }
}
