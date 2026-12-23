/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.PatchFamilyForTests;

/** Asks whether the message box's text menu would translate, on a build whose patch wrote its stubs. */
public final class TranslateTypedForTests {
    private TranslateTypedForTests() {}

    public static boolean on() {
        PatchFamilyForTests.installed(PatchFamily.Capability.TRANSLATE_TYPED);
        try {
            return TranslateTyped.on();
        } finally {
            PatchFamilyForTests.resetCapabilities();
        }
    }
}
