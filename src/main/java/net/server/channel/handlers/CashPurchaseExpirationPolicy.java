package net.server.channel.handlers;

import client.inventory.Item;
import constants.inventory.ItemConstants;
import server.CashShop.CashItem;

/**
 * Expiration policy for items created by an approved Cash Shop purchase.
 *
 * This policy is deliberately separate from CashItem.toItem(), Item.setExpiration()
 * and InventoryManipulator.addById() so ordinary item creation paths keep their
 * existing expiration behavior.
 */
public final class CashPurchaseExpirationPolicy {
    private CashPurchaseExpirationPolicy() {
    }

    public static boolean isAllowedCashShopItem(CashItem item) {
        return CashOperationHandler.isAllowedCashShopItem(item);
    }

    public static Item apply(CashItem item, Item createdItem) {
        if (isAllowedCashShopItem(item)) {
            return applyAfterWhitelist(createdItem);
        }
        return createdItem;
    }

    static Item applyAfterWhitelist(Item createdItem) {
        // v83 clients do not treat the generic -1 sentinel as a live pet
        // expiration.  Cosmic's existing permanent-pet representation uses
        // Long.MAX_VALUE for pets, while ordinary cash items use -1.
        createdItem.setExpiration(ItemConstants.isPet(createdItem.getItemId()) ? Long.MAX_VALUE : -1);
        return createdItem;
    }
}
