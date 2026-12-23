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
 * Telegram rates the phone once as low, average or high and trims its own work on the low rating:
 * Power saving starts from its low preset until the person picks their own, animated stickers and
 * emoji play at 30 frames a second instead of 60, the camera works at 1280 pixels on the long side
 * instead of 1920, calls skip their extra loss protection (Opus DRED), and a few effects and
 * transitions get simpler. With the
 * switch on, the rating reads as low. The chat blur switch is asked before this, so it still wins.
 */
public final class SlowerPhone {
    private SlowerPhone() {}

    /** Telegram's own rating for a slow phone. */
    static final int LOW = 0;
    /** Leaves the rating to Telegram. */
    static final int STOCK = -1;

    /** Asked before Telegram rates the phone. A negative answer leaves the rating to Telegram. */
    public static int performanceClass() {
        HookStatus.invoked(FamilyNames.ALLOW_CHAT_BLUR);
        try {
            return Utils.settingsReady() && Settings.SLOWER_PHONE.get() ? LOW : STOCK;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.ALLOW_CHAT_BLUR, "slower phone", failure);
            return STOCK;
        }
    }
}
