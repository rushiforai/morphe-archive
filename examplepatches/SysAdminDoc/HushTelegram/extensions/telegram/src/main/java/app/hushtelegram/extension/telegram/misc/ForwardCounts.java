/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;

/**
 * Shows how many times a channel post was forwarded, after its view count (survey #91, the way
 * Nagram does). Telegram sends the count with the post and refreshes it with the views, so nothing
 * more is asked of it. The count goes on the text Telegram measures and then draws beside the eye,
 * so the bubble makes room for it, and it's written the way the views are, Exact numbers included.
 * A post nobody forwarded keeps Telegram's text.
 */
public final class ForwardCounts {
    private ForwardCounts() {}

    /** A rightwards arrow with a hook, held to its text form so no phone draws it as an emoji. */
    static final String MARK = new String(new char[]{(char) 0x21AA, (char) 0xFE0E});

    /** The view count Telegram is about to show under [message], with how often it was forwarded after it. */
    public static String views(Object message, String views) {
        if (views == null || views.isEmpty() || message == null || !on()) return views;
        try {
            int forwards = forwards(message);
            if (forwards <= 0) return views;
            String count = shortCount(forwards);
            if (count == null || count.isEmpty()) count = String.valueOf(forwards);
            HookStatus.counted(FamilyNames.SHOW_LOCAL_IDS, "forward count shown");
            return views + "  " + MARK + " " + count;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.SHOW_LOCAL_IDS, "forward count", failure);
            return views;
        }
    }

    static boolean on() {
        try {
            return Utils.settingsReady() && Settings.FORWARD_COUNTS.get();
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.SHOW_LOCAL_IDS, "forward counts switch", failure);
            return false;
        }
    }

    /** Replaced when patching: how many times [message], one of Telegram's messages, was forwarded; 0 when Telegram has no count. */
    public static int forwards(Object message) { return 0; }

    /** Replaced when patching: [count] written the way Telegram writes a view count; null before then. */
    public static String shortCount(int count) { return null; }
}
