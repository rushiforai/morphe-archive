package app.lowmist.extension.telegramx.folders;

import app.lowmist.extension.telegramx.settings.Settings;

@SuppressWarnings("unused")
public final class HideFolderCountersPatch {

    private HideFolderCountersPatch() {
    }

    /**
     * Injection point.
     *
     * @param count How many chats or messages are unread. The app shows nothing for 0.
     */
    public static long getCount(long count) {
        return Settings.HIDE_FOLDER_COUNTERS.get() ? 0 : count;
    }
}
