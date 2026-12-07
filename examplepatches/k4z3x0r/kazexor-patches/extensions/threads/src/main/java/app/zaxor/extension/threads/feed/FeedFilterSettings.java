/*
 * Copyright 2026 KazeXor Patches contributors (Threads X0R)
 * Licensed under GPL-3.0.
 */
package app.zaxor.extension.threads.feed;

import app.zaxor.extension.threads.shared.settings.StringSetting;

/** Non-boolean settings for feed post filtering. */
public final class FeedFilterSettings {
    private FeedFilterSettings() {
    }

    /**
     * One rule per line (or comma-separated):
     * - plain text or #hashtag (case-insensitive substring match against post text, caption & link preview)
     * - @username (exact case-insensitive author username match)
     * - /regex/ (case-insensitive Java regex against post text, caption & link preview)
     */
    public static final StringSetting FEED_FILTER_PATTERNS =
            new StringSetting("zaxor_threads_feed_filter_patterns", "", false);
}
