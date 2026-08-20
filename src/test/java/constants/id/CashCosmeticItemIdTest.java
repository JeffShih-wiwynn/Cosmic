package constants.id;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CashCosmeticItemIdTest {
    @Test
    void v83AppearanceCouponCategoriesAreAllowed() {
        assertTrue(ItemId.isCosmeticAppearanceCoupon(5150031)); // hairstyle coupon
        assertTrue(ItemId.isCosmeticAppearanceCoupon(5151000)); // hair color coupon
        assertTrue(ItemId.isCosmeticAppearanceCoupon(5152000)); // face coupon
        assertTrue(ItemId.isCosmeticAppearanceCoupon(5153000)); // skin coupon
        assertTrue(ItemId.isCosmeticAppearanceCoupon(5154000)); // dirty-hair coupon
        assertTrue(ItemId.isCosmeticAppearanceCoupon(5160002)); // expression
    }

    @Test
    void nonCosmeticCategoriesRemainBlocked() {
        assertFalse(ItemId.isCosmeticAppearanceCoupon(5222000)); // gachapon
        assertFalse(ItemId.isCosmeticAppearanceCoupon(2040000)); // scroll
        assertFalse(ItemId.isCosmeticAppearanceCoupon(1302000)); // equipment
        assertFalse(ItemId.isCosmeticAppearanceCoupon(5211048)); // EXP multiplier
    }
}
