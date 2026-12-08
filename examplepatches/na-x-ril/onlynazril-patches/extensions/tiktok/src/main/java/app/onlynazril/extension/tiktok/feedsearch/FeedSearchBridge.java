package app.onlynazril.extension.tiktok.feedsearch;

import app.onlynazril.extension.tiktok.settings.FeedSearchSettings;

/**
 * The bytecode guard for the feed search suggestion bar.
 * <p>
 * The patch puts one call at the top of each trigger's boolean gate. When the hide switch is on the
 * bridge answers `true` and the gate returns false, so the Search · <query> bar is never added;
 * when it is off the app's own answer stands.
 * <p>
 * The call sits in the middle of the app's own method, so it answers for a missing context rather
 * than throwing: a throw here is the app's crash, not ours. `isHidden` already treats a missing
 * context as its default, and the catch covers a preferences failure on a damaged file.
 */
public final class FeedSearchBridge {
    private FeedSearchBridge() {}

    public static boolean hidden() {
        try {
            return FeedSearchSettings.isHidden();
        } catch (Throwable ignored) {
            return true;
        }
    }
}
