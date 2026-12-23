/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

/** Lets the pause test ask whether a page opened in Telegram's browser turns into an Instant View. */
public final class InstantViewLinksForTests {
    private InstantViewLinksForTests() {}

    public static boolean on() {
        return InstantViewLinks.on();
    }
}
