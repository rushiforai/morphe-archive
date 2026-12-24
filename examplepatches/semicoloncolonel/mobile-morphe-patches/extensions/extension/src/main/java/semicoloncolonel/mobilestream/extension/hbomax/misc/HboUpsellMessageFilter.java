package semicoloncolonel.mobilestream.extension.hbomax.misc;

import java.util.Locale;

/**
 * Decides which HBO Max in-app marketing messages to drop.
 *
 * HBO Max fetches pop-up messages from its Mercury inbox. Each message has a
 * campaign type and a marketing route, the page the pop-up opens. The server
 * names both, so the filter matches words that mark a plan or add-on sale.
 * Messages about billing, price changes, consent, the account, or
 * notifications always pass, even when they also mention a plan.
 */
@SuppressWarnings("unused")
public final class HboUpsellMessageFilter {
    private static final String[] UPSELL_WORDS = {
            "upsell", "upgrade", "premium", "ultimate", "tier", "plan",
            "offer", "promo", "winback", "win-back", "addon", "add-on",
            "sports", "bundle", "paywall",
    };

    private static final String[] KEEP_WORDS = {
            "price", "consent", "payment", "billing", "renew", "account",
            "legal", "terms", "privacy", "push", "primer", "notification",
    };

    private HboUpsellMessageFilter() {
    }

    public static boolean shouldHide(String campaignType, String routePath) {
        String text = ((campaignType == null ? "" : campaignType) + " "
                + (routePath == null ? "" : routePath)).toLowerCase(Locale.ROOT);
        if (text.trim().isEmpty()) return false;
        for (String word : KEEP_WORDS) {
            if (text.contains(word)) return false;
        }
        for (String word : UPSELL_WORDS) {
            if (text.contains(word)) return true;
        }
        return false;
    }
}
