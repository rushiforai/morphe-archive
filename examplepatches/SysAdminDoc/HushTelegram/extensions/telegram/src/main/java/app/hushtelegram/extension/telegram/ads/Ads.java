/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.ads;

import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;

/**
 * Keeps Telegram from asking for sponsored messages.
 *
 * <p>Telegram asks its server for a channel's sponsored messages in one place, the messages
 * controller's {@code getSponsoredMessages(long)}, and the video player's ads come from their own
 * request in {@code VideoAds.load()}. Global search asks for sponsored accounts to put above its
 * results with {@code contacts.getSponsoredPeers}. Each starts by asking this class. While the
 * switch is on the request is never made: the channel answers as one with no sponsored messages,
 * the player as one with no ad to show, and search takes the path Telegram keeps for Premium users
 * who turned ads off. Nothing is fetched, so nothing is drawn, counted as seen or reported as
 * clicked.
 *
 * <p>Plus Messenger also loads ads of its own from Google's ad SDK: banners at the top of the chat
 * list, a chat and its settings pages, and native ads at a channel's end, between its posts and in
 * the chat list. Each loader asks this class first too, and while the switch is on none is asked
 * for. Nothing here touches Plus's ad-free purchase or its reward for watching an ad.
 *
 * <p>With the switch off a sponsored account shows above the results again. Telegram draws an Ad
 * badge on its row but leaves it out of what a screen reader gets, so {@link #rowText} puts it in.
 */
public final class Ads {
    private Ads() {}

    /**
     * Injected at the start of the controller's {@code getSponsoredMessages(long)}. True means
     * answer null, as Telegram does for a chat with none. Never throws.
     */
    public static boolean skipSponsoredMessages() {
        return skip("sponsored messages request skipped");
    }

    /**
     * Injected at the start of {@code VideoAds.load()}. True means return before the request goes
     * out. Never throws.
     */
    public static boolean skipVideoAds() {
        return skip("video ads request skipped");
    }

    /**
     * Injected in global search just before it builds {@code contacts.getSponsoredPeers}. True
     * means take Telegram's own way past the request, the one a Premium user with ads turned off
     * gets. Never throws.
     */
    public static boolean skipSearchAds() {
        return skip("search ads request skipped");
    }

    /**
     * Plus Messenger only. Injected at the start of Plus's banner loader, and in the two settings
     * pages that keep a strip for a banner right where they decide to. True means no banner is
     * asked for: the loader hides its box and tells its screen, as Plus does when a banner comes
     * back empty, and the pages leave the strip out. Never throws.
     */
    public static boolean skipPlusBanner() {
        return skip("Plus banner ad skipped");
    }

    /**
     * Plus Messenger only. Injected at the start of Plus's native ad loaders, the one for a
     * channel's end and between its posts and the one for the chat list. True means the load never
     * starts, so no ad row fills. Never throws.
     */
    public static boolean skipPlusNativeAd() {
        return skip("Plus native ad skipped");
    }

    /**
     * Injected in a search row's {@code onInitializeAccessibilityNodeInfo} just before it hands over
     * its text. A sponsored row's text starts with Telegram's own word for the badge it draws, "Ad"
     * in the app's language. A row with no {@code ad} keeps its text, and so does every row while
     * HushTelegram is paused. Never throws.
     */
    public static CharSequence rowText(CharSequence text, Object ad) {
        if (ad == null) return text;
        HookStatus.invoked(FamilyNames.HIDE_ADS);
        try {
            return withBadge(text, adWord());
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.HIDE_ADS, "search ad row text", t);
            return text;
        }
    }

    /** A sponsored row's text with the badge's word in front, or as it was while paused or with no word. */
    static CharSequence withBadge(CharSequence text, String word) {
        if (word == null || word.trim().isEmpty()) return text;
        if (!Utils.settingsReady() || HushTelegramPause.isPaused()) return text;
        HookStatus.counted(FamilyNames.HIDE_ADS, "search ad named for a screen reader");
        return text == null || text.length() == 0 ? word : word + ", " + text;
    }

    /** Telegram's word for the badge on a sponsored search row, in its language. Replaced when patching. */
    public static String adWord() { return null; }

    private static boolean skip(String what) {
        HookStatus.invoked(FamilyNames.HIDE_ADS);
        try {
            if (!Utils.settingsReady() || !Settings.HIDE_ADS.get()) return false;
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.HIDE_ADS, "switch read", t);
            return false;
        }
        HookStatus.counted(FamilyNames.HIDE_ADS, what);
        return true;
    }
}
