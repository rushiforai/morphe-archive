package semicoloncolonel.mobilestream.extension.bumble.misc;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Hides Bumble's sales cards and pop-ups.
 *
 * Bumble's server sends every card, banner and pop-up as a "promo block"
 * whose type is a number. The app turns the number into a PROMO_BLOCK_TYPE_*
 * enum through one static lookup, and every caller already treats a null
 * result as a type it does not know and skips it. The patch passes each
 * result of that lookup through {@link #filter}, which returns null for the
 * sales types below. Enum names survive R8, so the types are matched by name.
 *
 * Only sales pitches are listed: subscription, Boost, Spotlight and
 * SuperSwipe offers, flash sales, discounts, bundles, credit top-ups, the
 * scratch card game and the premium chat nudges. Safety, verification,
 * moderation, block and report, photo blur, consent, quota, purchase and
 * subscription notices, and the paywall screens a user opens themselves are
 * not listed and are left alone.
 */
@SuppressWarnings("unused")
public final class PromoBlockFilter {
    private static final Set<String> HIDDEN = new HashSet<>(Arrays.asList(
            // Premium, Premium+ and Gold
            "PROMO_BLOCK_TYPE_BUMBLE_PREMIUM",
            "PROMO_BLOCK_TYPE_BUMBLE_PREMIUM_FEATURES",
            "PROMO_BLOCK_TYPE_BUMBLE_PREMIUM_FLASHSALE",
            "PROMO_BLOCK_TYPE_BUMBLE_PREMIUM_BUNDLE_FLASHSALE",
            "PROMO_BLOCK_TYPE_BUMBLE_PREMIUM_BUNDLE_UPSELL",
            "PROMO_BLOCK_TYPE_BUMBLE_PREMIUM_LIKED_YOU",
            "PROMO_BLOCK_TYPE_BUMBLE_PREMIUM_TRIAL",
            "PROMO_BLOCK_TYPE_BUMBLE_PREMIUM_UPGRADE",
            "PROMO_BLOCK_TYPE_BUMBLE_GOLD_FEATURES",
            // Boost
            "PROMO_BLOCK_TYPE_BUMBLE_BOOST",
            "PROMO_BLOCK_TYPE_BUMBLE_BOOST_ADMIRERS",
            "PROMO_BLOCK_TYPE_BUMBLE_BOOST_EXTENSION",
            "PROMO_BLOCK_TYPE_BUMBLE_BOOST_FOR_REGISTRATIONS",
            "PROMO_BLOCK_TYPE_BUMBLE_BOOST_LIGHT",
            "PROMO_BLOCK_TYPE_BUMBLE_BOOST_LIGHT_FEATURES",
            "PROMO_BLOCK_TYPE_BUMBLE_BOOST_REMATCH",
            "PROMO_BLOCK_TYPE_BUMBLE_BOOST_SPEED_PAYMENT",
            "PROMO_BLOCK_TYPE_BUMBLE_BOOST_UNLIMITED_FILTERS",
            "PROMO_BLOCK_TYPE_BOOST_TRIAL",
            // Win-back offers
            "PROMO_BLOCK_TYPE_BOOST_RESUBSCRIPTION",
            "PROMO_BLOCK_TYPE_PREMIUM_RESUBSCRIPTION",
            "PROMO_BLOCK_TYPE_RESUBSCRIPTION",
            // Spotlight and SuperSwipe offers (not the started or finished notices)
            "PROMO_BLOCK_TYPE_BUMBLE_SPOTLIGHT",
            "PROMO_BLOCK_TYPE_BUMBLE_SPOTLIGHT_FLASHSALE",
            "PROMO_BLOCK_TYPE_BUMBLE_SUPER_SPOTLIGHT",
            "PROMO_BLOCK_TYPE_BUMBLE_EXTENDED_SPOTLIGHT",
            "PROMO_BLOCK_TYPE_BUMBLE_SUPERSWIPE",
            "PROMO_BLOCK_TYPE_SUPERSWIPE_FLASHSALE",
            // Sales, discounts and bundles
            "PROMO_BLOCK_TYPE_COMPLIMENT_FLASHSALE",
            "PROMO_BLOCK_TYPE_FLASH_SALE",
            "PROMO_BLOCK_TYPE_BUNDLE_FLASHSALE",
            "PROMO_BLOCK_TYPE_BUNDLE_SALE",
            "PROMO_BLOCK_TYPE_BUNDLE_UPSELL",
            "PROMO_BLOCK_TYPE_PACK_SALE",
            "PROMO_BLOCK_TYPE_GENERIC_DISCOUNT",
            "PROMO_BLOCK_TYPE_SPECIAL_PRICE",
            "PROMO_BLOCK_TYPE_CONSUMABLES_TO_SUBSCRIPTION_UPSELL",
            "PROMO_BLOCK_TYPE_CONSUMABLE_BUMBLE_SUPERSWIPE",
            "PROMO_BLOCK_TYPE_CONSUMABLE_SPOTLIGHT_SUPERSWIPE_BUNDLE",
            "PROMO_BLOCK_TYPE_BASKET_CROSS_SELL_BUNDLE",
            "PROMO_BLOCK_TYPE_CROSS_SELL_CREDITS",
            "PROMO_BLOCK_TYPE_CROSS_SELL_SPP",
            // Credits
            "PROMO_BLOCK_TYPE_TOP_UP_UPSELL",
            "PROMO_BLOCK_TYPE_DOUBLE_CREDITS",
            "PROMO_BLOCK_TYPE_CREDITS_SPEED_PAYMENT",
            "PROMO_BLOCK_TYPE_CREDITS_EXPIRING_SPEED_PAYMENT",
            // Scratch card discount game
            "PROMO_BLOCK_TYPE_BUMBLE_SCRATCH_CARD_MINI_GAME",
            "PROMO_BLOCK_TYPE_BUMBLE_SCRATCH_CARD_MINI_GAME_UPSELL",
            // Beeline and Trending offers
            "PROMO_BLOCK_TYPE_BEELINE_PURCHASE",
            "PROMO_BLOCK_TYPE_ENCOUNTERS_TRENDING_TAB_UPSELL",
            "PROMO_BLOCK_TYPE_UNLOCK_ONE_LIKED_YOU_FOR_CREDITS",
            // Premium and read receipt nudges in chat
            "PROMO_BLOCK_TYPE_CHAT_NUDGE_PREMIUM_NEWBIE",
            "PROMO_BLOCK_TYPE_CHAT_NUDGE_PREMIUM_POPULAR",
            "PROMO_BLOCK_TYPE_CHAT_NUDGE_PREMIUM_SELECTIVE",
            "PROMO_BLOCK_TYPE_CHAT_NUDGE_READ_RECEIPTS"
    ));

    private PromoBlockFilter() {
    }

    /** Called with each result of the promo block type lookup. Null hides the block. */
    public static Object filter(Object type) {
        if (type instanceof Enum && HIDDEN.contains(((Enum<?>) type).name())) return null;
        return type;
    }
}
