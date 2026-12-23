/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import app.hushtelegram.extension.telegram.settings.Settings;

/** The font for code as a fresh start of Telegram would find it, for tests in other packages. */
public final class CodeFontForTests {
    private CodeFontForTests() {}

    public static void pickSerifAndStartAgain() {
        Settings.CODE_FONT.save(SystemFont.CODE_SERIF);
        SystemFont.startAgain();
    }

    public static void restore() {
        Settings.CODE_FONT.resetToDefault();
        SystemFont.startAgain();
    }
}
