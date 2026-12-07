/*
 * Copyright 2026 KazeXor Patches contributors (Threads X0R)
 * Licensed under GPL-3.0.
 */
package app.zaxor.extension.threads.feed;

import app.zaxor.extension.threads.settings.FamilyNames;
import app.zaxor.extension.threads.settings.Settings;
import app.zaxor.extension.threads.shared.Utils;
import app.zaxor.extension.threads.shared.diagnostics.HookStatus;

/**
 * Zen Mode: hides numeric engagement counts (likes, replies, reposts, shares) on post action
 * buttons while leaving every button visible, accessible, and tappable.
 */
public final class EngagementCounts {
    private EngagementCounts() {
    }

    /** Replaces positive engagement counts with 0 inside Threads' unified UFI button renderer. */
    public static int filterCount(int count) {
        try {
            HookStatus.invoked(FamilyNames.HIDE_ENGAGEMENT_COUNTS);
            if (count <= 0 || !Utils.settingsReady() || !Settings.HIDE_ENGAGEMENT_COUNTS.get()) {
                return count;
            }
            HookStatus.counted(FamilyNames.HIDE_ENGAGEMENT_COUNTS, "engagement counts hidden");
            return 0;
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.HIDE_ENGAGEMENT_COUNTS, "filterCount", t);
            return count;
        }
    }

    /** Suppresses pre-formatted custom count text strings when Zen Mode is enabled. */
    public static String filterCountText(String text) {
        try {
            if (text == null || text.isEmpty() || !Utils.settingsReady()
                    || !Settings.HIDE_ENGAGEMENT_COUNTS.get()) {
                return text;
            }
            HookStatus.counted(FamilyNames.HIDE_ENGAGEMENT_COUNTS, "engagement text hidden");
            return null;
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.HIDE_ENGAGEMENT_COUNTS, "filterCountText", t);
            return text;
        }
    }
}
