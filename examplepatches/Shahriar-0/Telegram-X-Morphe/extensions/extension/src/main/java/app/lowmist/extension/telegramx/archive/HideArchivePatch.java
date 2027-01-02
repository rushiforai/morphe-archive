package app.lowmist.extension.telegramx.archive;

import app.lowmist.extension.telegramx.settings.Settings;

@SuppressWarnings("unused")
public final class HideArchivePatch {

    private HideArchivePatch() {
    }

    /**
     * Injection point.
     *
     * @param isNeeded If there are archived chats.
     * @return If the chat list has a row for the archive.
     */
    public static boolean isArchiveRowNeeded(boolean isNeeded) {
        return isNeeded && !Settings.HIDE_ARCHIVE_ROW.get();
    }
}
