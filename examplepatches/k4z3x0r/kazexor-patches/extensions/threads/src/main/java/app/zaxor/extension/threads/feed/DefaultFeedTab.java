/*
 * Copyright 2026 KazeXor Patches contributors (Threads X0R)
 * Licensed under GPL-3.0.
 */
package app.zaxor.extension.threads.feed;

import app.zaxor.extension.threads.settings.FamilyNames;
import app.zaxor.extension.threads.settings.Settings;
import app.zaxor.extension.threads.shared.Utils;
import app.zaxor.extension.threads.shared.diagnostics.HookStatus;
import app.zaxor.extension.threads.shared.settings.StringSetting;

/**
 * Lets the user choose Threads' default initial home feed tab (Following, For you, or Ghost posts)
 * inside {@code YourFeedsRepository.<init>}.
 */
public final class DefaultFeedTab {
    public static final String TAB_FOLLOWING = "following_feed";
    public static final String TAB_FOR_YOU = "for_you_feed";
    public static final String TAB_GHOST_POSTS = "ghost_posts";

    public static final StringSetting DEFAULT_FEED_TAB =
            new StringSetting("zaxor_threads_default_feed_tab", TAB_FOLLOWING, true);

    private DefaultFeedTab() {
    }

    public static String normalizeTarget(String raw) {
        if (TAB_FOLLOWING.equals(raw) || TAB_FOR_YOU.equals(raw) || TAB_GHOST_POSTS.equals(raw)) {
            return raw;
        }
        return TAB_FOLLOWING;
    }

    /**
     * Replaces the default feed tab name read in {@code YourFeedsRepository.<init>} when enabled.
     */
    public static String overrideTabName(String original) {
        try {
            HookStatus.invoked(FamilyNames.DEFAULT_HOME_FEED);
            if (!Utils.settingsReady() || !Settings.DEFAULT_HOME_FEED.get()) return original;
            String target = normalizeTarget(DEFAULT_FEED_TAB.get());
            HookStatus.counted(FamilyNames.DEFAULT_HOME_FEED, "default feed set to " + target);
            return target;
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.DEFAULT_HOME_FEED, "overrideTabName", t);
            return original;
        }
    }

    /**
     * Ensures {@code custom_default_feed_tab_id} is non-null (matching Threads' own {@code ""}
     * persisted sentinel when no custom feed ID is set) so {@code YourFeedsRepository.<init>}
     * enters the custom-default branch for {@link #overrideTabName(String)}.
     */
    public static String overrideTabId(String original) {
        try {
            if (!Utils.settingsReady() || !Settings.DEFAULT_HOME_FEED.get()) return original;
            return original != null ? original : "";
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.DEFAULT_HOME_FEED, "overrideTabId", t);
            return original;
        }
    }
}
