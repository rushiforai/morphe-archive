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
 * The phone layout on a tablet (#181). Telegram asks one place whether it runs as a tablet, with
 * the chat list beside the open chat: the screen is a tablet's, and the Disable tablet mode flag in
 * its debug menu isn't set. Every tablet layout choice reads that answer, so with the switch on the
 * flag reads as set and the whole app takes the phone layout, the same as Telegram does with its
 * own flag. Plus Messenger reads its own tablet choice first, and the switch only comes in where
 * that choice leaves a tablet layout.
 *
 * <p>The answer is settled at the first question once the settings can be read, and kept until
 * Telegram restarts: a layout half built for a tablet and half for a phone would be worse than
 * either. Telegram only asks on a screen that is a tablet's, so a phone never gets here.
 */
public final class PhoneLayout {
    private PhoneLayout() {}

    static final String KEPT = "phone layout kept on a tablet";

    /** -1 before it's settled, then 1 for the phone layout or 0 for Telegram's own answer. */
    private static volatile int settled = -1;

    /**
     * Called where Telegram reads its Disable tablet mode flag on its way to answering whether it
     * runs as a tablet.
     *
     * @param disabled 1 when Telegram's own flag is set
     * @return non-zero for the phone layout
     */
    public static int forced(int disabled) {
        if (disabled != 0) return disabled;
        int answer = settled;
        if (answer < 0) {
            answer = decide();
            if (answer < 0) return disabled;
            settled = answer;
        }
        return answer;
    }

    /** 1 for the phone layout, 0 for Telegram's own answer, -1 when the settings can't be read yet. */
    static int decide() {
        HookStatus.invoked(FamilyNames.ALLOW_CHAT_BLUR);
        try {
            if (!Utils.settingsReady()) return -1;
            if (!Settings.PHONE_LAYOUT.get()) return 0;
            HookStatus.counted(FamilyNames.ALLOW_CHAT_BLUR, KEPT);
            return 1;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.ALLOW_CHAT_BLUR, "phone layout", failure);
            return 0;
        }
    }

    static void reset() {
        settled = -1;
    }
}
