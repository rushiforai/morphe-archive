/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Modified for HushPine (PineDrama), 2026: a kept tap is answered in the home pager, so it covers
 * every tab above the feed.
 */
package app.morphe.extension.pinedrama.navigation;

import app.morphe.extension.shared.diagnostics.HookStatus;
import app.morphe.extension.pinedrama.settings.Settings;

/**
 * Keeps the feed where it is when PineDrama would reload it: a tap on Home or on the open tab above
 * the feed, or a pull down at the top of it.
 *
 * <p>Both tabs hand their tap to the home pager with where it came from, and the pager reloads
 * whichever feed is open. A pull is answered at the refresh panel's pull listener, before it tells
 * the feed and the other refresh listeners, since some of those load the feed on their own. Either
 * way a kept refresh ends the way PineDrama ends one that arrives while the feed is still loading,
 * which the patch writes: the spinner stops and PineDrama's refresh-end event goes out, which turns
 * the Home icon back from its refresh arrow. PineDrama's own reloads don't come through here.
 */
public final class FeedRefresh {
    static final String FAMILY = "feed refresh";
    private static final String BOTTOM_TAP = "click_bottom_icon";
    private static final String TOP_TAP = "click_top_icon";

    private FeedRefresh() {
    }

    /** Whether the home pager leaves the open feed alone for a refresh asked for by {@code source}. */
    public static boolean keepTap(String source) {
        HookStatus.bound(FAMILY, "tap");
        if (!BOTTOM_TAP.equals(source) && !TOP_TAP.equals(source)) return false;
        if (!Settings.KEEP_FOR_YOU_ON_TAB_TAP.get()) return false;
        HookStatus.bound(FAMILY, "tab tap kept");
        return true;
    }

    /** Whether a pull down on the feed ends before it reloads anything. */
    public static boolean keepPull() {
        HookStatus.bound(FAMILY, "pull");
        if (!Settings.KEEP_FOR_YOU_ON_PULL_DOWN.get()) return false;
        HookStatus.bound(FAMILY, "pull down kept");
        return true;
    }
}
