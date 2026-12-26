package app.patchlab.youtube.promo;

import android.app.AlertDialog;
import android.app.Notification;
import android.app.NotificationManager;
import android.util.Log;

import java.util.concurrent.atomic.AtomicLong;

import app.patchlab.settings.PatchLabPrefs;

/**
 * PatchLab Premium Upsell & Promo Blocker.
 *
 * Eliminates all YouTube Premium nags, upsell dialogs, "Background play is on" modals,
 * YPC/Unlimited offers sheets, Settings Premium/Experimental promo entries, and Litho
 * promo/upsell cards while strictly protecting core playback, watch metadata, search,
 * navigation, and PatchLab UI.
 */
public final class PromoBlocker {
    private static final String TAG = "PatchLab-Promo";
    private static final AtomicLong BLOCKED_COUNT = new AtomicLong(0L);

    /**
     * Exact YouTube Cairo Settings preference keys that promote YouTube Premium,
     * paid memberships, YouTube TV (Unplugged), experimental Premium labs, or ads personalization.
     */
    private static final String[] HIDDEN_SETTINGS_KEYS = new String[]{
            "yt_unlimited_pre_purchase_key",
            "yt_unlimited_post_purchase_key",
            "yt_unplugged_pref_key",
            "premium_benefits_category_key",
            "premium_category_key",
            "premium_early_access_browse_page_key",
            "promotions_category_key",
            "subscription_product_setting_key",
            "shopping_cart_key",
            "enhanced_ads_personalization_key",
    };

    /**
     * Litho/Elements component template substrings that exclusively correspond to
     * YouTube Premium upsells, free-trial promos, mealbars, surveys, and membership nags.
     */
    private static final String[] PROMO_LITHO_PATTERNS = new String[]{
            "premium_upsell",
            "mealbar_promo",
            "compact_ypc_offer",
            "statement_banner",
            "offer_module_root",
            "ypc_get_offers",
            "unlimited_offer",
            "unlimited_page",
            "unlimited_user_notification",
            "youtube_premium_",
            "get_youtube_premium",
            "get_premium",
            "premium_banner",
            "premium_card",
            "premium_promo",
            "premium_trial",
            "premium_nudges",
            "premium_signup",
            "premium_membership",
            "premium_quality_upsell",
            "enhanced_bitrate_upsell",
            "background_promo",
            "offline_promo",
            "offline_upsell",
            "interstitial_promo",
            "upsell_dialog",
            "upsell_card",
            "upsell_banner",
            "promo_panel",
            "promo_banner",
            "promo_card",
            "inline_survey",
            "paid_membership",
            "membership_offer",
            "membership_promo",
            "music_key_banner",
            "yt_music_promo",
            "account_premium",
            "you_tab_premium",
            "library_promo",
            "dismissable_dialog",
            "channel_member_offer",
            "free_trial_promo",
            "clarification_promo",
    };

    /**
     * Byte patterns inside fullscreen interstitial dialog protos for Premium upsells & ads.
     */
    private static final byte[][] FULLSCREEN_PROMO_BYTES = toAsciiBytes(new String[]{
            "premium",
            "upsell",
            "ypc_get_offers",
            "unlimited_",
            "mealbar",
            "free_trial",
            "background_promo",
            "music_premium",
            "family_plan",
            "student_plan",
            "get_youtube_premium",
            "enhanced_bitrate",
            "paid_membership",
    });

    private static final byte[] AD_INTERSTITIAL_BYTES = "_interstitial".getBytes();

    private PromoBlocker() {}

    public static long getBlockedCount() {
        return BLOCKED_COUNT.get();
    }

    public static String[] getHiddenSettingsKeys() {
        return PatchLabPrefs.isHidePromos() ? HIDDEN_SETTINGS_KEYS : null;
    }

    public static boolean shouldBlockPromoUi() {
        if (!PatchLabPrefs.isHidePromos()) return false;
        BLOCKED_COUNT.incrementAndGet();
        return true;
    }

    /** Safe replacement for AlertDialog.show() inside the "Background play is on" Premium dialog. */
    public static void maybeShowBackgroundPromoDialog(AlertDialog dialog) {
        if (dialog == null) return;
        if (PatchLabPrefs.isHidePromos()) {
            BLOCKED_COUNT.incrementAndGet();
            Log.i(TAG, "Suppressed 'Background play is on' Premium dialog");
            return;
        }
        dialog.show();
    }

    /** Safe replacement for NotificationManager.notify() inside the "Background play is on" promo notification. */
    public static void maybeNotifyBackgroundPromo(NotificationManager nm, int id, Notification notification) {
        if (nm == null || notification == null) return;
        if (PatchLabPrefs.isHidePromos()) {
            BLOCKED_COUNT.incrementAndGet();
            Log.i(TAG, "Suppressed 'Background play is on' Premium notification");
            return;
        }
        nm.notify(id, notification);
    }

    /**
     * Combined fullscreen interstitial filter for both ads (`isBlockAds`) and
     * YouTube Premium upsell/promo interstitials (`isHidePromos`).
     */
    public static boolean isFullscreenPromoOrAdDialog(byte[] protoBytes) {
        if (protoBytes == null || protoBytes.length < 7) return false;
        if (PatchLabPrefs.isBlockAds() && containsBytes(protoBytes, AD_INTERSTITIAL_BYTES)) {
            BLOCKED_COUNT.incrementAndGet();
            return true;
        }
        if (PatchLabPrefs.isHidePromos()) {
            for (byte[] pat : FULLSCREEN_PROMO_BYTES) {
                if (containsBytesIgnoreAsciiCase(protoBytes, pat)) {
                    BLOCKED_COUNT.incrementAndGet();
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Zero-allocation Litho/Elements component predicate hiding YouTube Premium upsells,
     * trial banners, mealbars, membership promos, and surveys.
     */
    public static boolean isPromoOrPremiumLithoComponent(
            String identifier,
            StringBuilder path,
            String rootTemplate
    ) {
        if (!PatchLabPrefs.isHidePromos()) return false;
        if (matchesAnyPattern(identifier)
                || matchesAnyPattern(path)
                || matchesAnyPattern(rootTemplate)) {
            // Double-check we never hide essential player controls or PatchLab/core watch controls.
            if (isProtectedCoreControl(identifier) || isProtectedCoreControl(path)) {
                return false;
            }
            BLOCKED_COUNT.incrementAndGet();
            return true;
        }
        return false;
    }

    private static boolean matchesAnyPattern(CharSequence text) {
        if (text == null || text.length() < 9) return false;
        // Fast pre-filter: every pattern contains one of these short markers.
        if (!containsAscii(text, "prem")
                && !containsAscii(text, "upsell")
                && !containsAscii(text, "promo")
                && !containsAscii(text, "mealbar")
                && !containsAscii(text, "ypc_")
                && !containsAscii(text, "unlimited_")
                && !containsAscii(text, "offer")
                && !containsAscii(text, "banner")
                && !containsAscii(text, "survey")
                && !containsAscii(text, "member")
                && !containsAscii(text, "bitrate")
                && !containsAscii(text, "dialog")
                && !containsAscii(text, "trial")) {
            return false;
        }
        for (String pat : PROMO_LITHO_PATTERNS) {
            if (containsAscii(text, pat)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isProtectedCoreControl(CharSequence text) {
        if (text == null || text.length() < 8) return false;
        return containsAscii(text, "segmented_like_dislike")
                || containsAscii(text, "like_button")
                || containsAscii(text, "dislike_button")
                || containsAscii(text, "video_quality")
                || containsAscii(text, "pivot_bar")
                || containsAscii(text, "bottom_bar")
                || containsAscii(text, "search_bar");
    }

    private static boolean containsAscii(CharSequence hay, String needleLower) {
        int hLen = hay.length();
        int nLen = needleLower.length();
        if (hLen < nLen) return false;
        char first = needleLower.charAt(0);
        char firstUp = (first >= 'a' && first <= 'z') ? (char) (first - 32) : first;
        int max = hLen - nLen;
        for (int i = 0; i <= max; i++) {
            char c = hay.charAt(i);
            if (c != first && c != firstUp) continue;
            boolean ok = true;
            for (int j = 1; j < nLen; j++) {
                char hc = hay.charAt(i + j);
                char nc = needleLower.charAt(j);
                if (hc != nc) {
                    if (hc >= 'A' && hc <= 'Z') hc = (char) (hc + 32);
                    if (hc != nc) {
                        ok = false;
                        break;
                    }
                }
            }
            if (ok) return true;
        }
        return false;
    }

    private static boolean containsBytes(byte[] hay, byte[] needle) {
        int limit = hay.length - needle.length;
        for (int i = 0; i <= limit; i++) {
            int j = 0;
            while (j < needle.length && hay[i + j] == needle[j]) j++;
            if (j == needle.length) return true;
        }
        return false;
    }

    private static boolean containsBytesIgnoreAsciiCase(byte[] hay, byte[] needleLower) {
        int limit = hay.length - needleLower.length;
        for (int i = 0; i <= limit; i++) {
            int j = 0;
            while (j < needleLower.length) {
                int b = hay[i + j] & 0xFF;
                if (b >= 'A' && b <= 'Z') b += 32;
                if (b != (needleLower[j] & 0xFF)) break;
                j++;
            }
            if (j == needleLower.length) return true;
        }
        return false;
    }

    private static byte[][] toAsciiBytes(String[] strs) {
        byte[][] out = new byte[strs.length][];
        for (int i = 0; i < strs.length; i++) {
            out[i] = strs[i].getBytes();
        }
        return out;
    }
}
