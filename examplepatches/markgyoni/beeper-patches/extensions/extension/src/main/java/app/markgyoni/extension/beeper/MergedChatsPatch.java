package app.markgyoni.extension.beeper;

import app.markgyoni.extension.beeper.settings.Settings;

/**
 * Unlocks the merged chats of the Beeper Plus plan: all merged chats stay merged,
 * and there is no limit on how many chats can be merged.
 * The "Merged chats" patch calls these from the app code.
 */
@SuppressWarnings("unused")
public final class MergedChatsPatch {
    /** Must be the same as SETTING_KEY in MergedChatsPatch.kt. */
    private static final String SETTING_KEY = "merged_chats";

    /**
     * A limit above the number of merged chats keeps all of them: the app returns the whole
     * list when the limit is not below its size.
     */
    private static final int UNLIMITED = Integer.MAX_VALUE;

    private MergedChatsPatch() {
    }

    /** @return true when the setting is on, else what the app decided. */
    public static boolean keepOverLimit(boolean original) {
        return Settings.isEnabled(SETTING_KEY) || original;
    }

    /** @return a limit that keeps all merged chats when the setting is on, else what the app decided. */
    public static Object limit(Object original) {
        return Settings.isEnabled(SETTING_KEY) ? Integer.valueOf(UNLIMITED) : original;
    }
}