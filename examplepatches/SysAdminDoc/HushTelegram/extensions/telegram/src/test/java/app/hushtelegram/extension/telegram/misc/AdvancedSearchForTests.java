/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

/** Lets the pause test ask whether searches are read for operators. */
public final class AdvancedSearchForTests {
    private AdvancedSearchForTests() {}

    public static boolean on() {
        return AdvancedSearch.on();
    }
}
