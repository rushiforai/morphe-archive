/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.PatchFamilyForTests;

/** Lets the settings tests ask whether Ultra lite mode is on, and forget what it noticed. */
public final class UltraLiteForTests {
    private UltraLiteForTests() {}

    /** In a build that has the mode. */
    public static boolean on() {
        PatchFamilyForTests.installed(PatchFamily.Capability.ULTRA_LITE);
        try {
            return UltraLite.on();
        } finally {
            PatchFamilyForTests.resetCapabilities();
            reset();
        }
    }

    public static void reset() {
        UltraLite.reset();
    }
}
