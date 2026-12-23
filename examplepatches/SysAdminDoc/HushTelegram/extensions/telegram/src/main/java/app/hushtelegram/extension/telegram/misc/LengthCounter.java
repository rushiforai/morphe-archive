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
 * Early length counter: Telegram's own counter for the message box and captions shows how many
 * characters are used from the first one on. Telegram hides it until the limit is close, and asks
 * here only where it's about to hide it, with the number it counted itself. Its countdown near the
 * limit, the red past it and what can be sent are Telegram's own either way.
 */
public final class LengthCounter {
    private LengthCounter() {}

    /** What the counter that's about to hide shows instead, or -1 to let it hide. */
    public static int shown(int used) {
        try {
            return used > 0 && on() ? used : -1;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.NORMAL_PASTE, "length counter", failure);
            return -1;
        }
    }

    /** The same for the counter in the photo viewer and stories, which hides by having no text. */
    public static String caption(int used) {
        int shown = shown(used);
        return shown < 0 ? null : String.valueOf(shown);
    }

    private static boolean on() {
        return Utils.settingsReady() && Settings.LENGTH_COUNTER.get();
    }
}
