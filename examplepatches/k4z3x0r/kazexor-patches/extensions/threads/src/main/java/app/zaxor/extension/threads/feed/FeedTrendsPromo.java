/*
 * Copyright 2026 KazeXor Patches contributors (Threads X0R)
 * Licensed under GPL-3.0.
 */
package app.zaxor.extension.threads.feed;

import app.zaxor.extension.threads.settings.FamilyNames;
import app.zaxor.extension.threads.settings.Settings;
import app.zaxor.extension.threads.settings.SettingsStatus;
import app.zaxor.extension.threads.shared.Utils;
import app.zaxor.extension.threads.shared.diagnostics.HookStatus;

/**
 * Runtime gates for non-post feed promo hooks (trends ticker fetch and welcome NUX card).
 */
public final class FeedTrendsPromo {
    private FeedTrendsPromo() {
    }

    /** Called at the start of CommunityTrendsTickerRepository fetch. Returns true to skip fetch. */
    public static boolean blockTrendsTicker() {
        try {
            if (!SettingsStatus.hideFeedTrendsPromo()) return false;
            HookStatus.invoked(FamilyNames.HIDE_FEED_TRENDS_PROMO);
            if (!Utils.settingsReady() || !Settings.HIDE_FEED_TRENDS.get()) return false;
            HookStatus.counted(FamilyNames.HIDE_FEED_TRENDS_PROMO, "trends ticker fetches blocked");
            return true;
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.HIDE_FEED_TRENDS_PROMO, "trends ticker", t);
            return false;
        }
    }

    /** Called at the start of WelcomeCardUseCase. Returns true to skip showing welcome card. */
    public static boolean blockWelcomeCard() {
        try {
            if (!SettingsStatus.hideFeedTrendsPromo()) return false;
            HookStatus.invoked(FamilyNames.HIDE_FEED_TRENDS_PROMO);
            if (!Utils.settingsReady() || !Settings.HIDE_FEED_UPSELLS.get()) return false;
            HookStatus.counted(FamilyNames.HIDE_FEED_TRENDS_PROMO, "welcome cards blocked");
            return true;
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.HIDE_FEED_TRENDS_PROMO, "welcome card", t);
            return false;
        }
    }
}
