/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Ported from Hushfeed (https://github.com/SysAdminDoc/hushfeed) at b05529fe9, the TikTok 48.0.2 build.
 */
package app.czyeru.extension.tiktok.privacy;

import app.czyeru.extension.shared.Logger;
import app.czyeru.extension.tiktok.settings.Settings;
import app.czyeru.extension.tiktok.settings.SettingsStatus;

/**
 * Whether a new search may join the search history TikTok saves on the phone.
 *
 * <p>Asked at the entry of TikTok's history writer, the history manager's record method, which
 * every search path reaches (47.8.3 dropped the per-query search log that was the second one).
 * It isn't reached for reading, deleting or clearing, so history already saved keeps showing and
 * can still be removed. Read on every call, so a change applies to the next search, and while
 * Hushfeed is paused the switch answers off and TikTok records as it ships.
 */
@SuppressWarnings("unused")
public final class SearchHistoryRecording {
    private SearchHistoryRecording() {
    }

    public static boolean shouldSkip() {
        boolean skip = SettingsStatus.searchHistoryEnabled && Settings.STOP_SEARCH_HISTORY.get();
        if (skip) Logger.printDebug(() -> "Search history: a new entry was not saved");
        return skip;
    }
}
