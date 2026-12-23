/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

/** Asks {@link PinnedReturn} about its switch, since without a chat screen it has nothing to answer. */
public final class PinnedReturnForTests {
    private PinnedReturnForTests() {}

    /** Whether Back would go to the place before a pinned message. */
    public static boolean on() {
        return PinnedReturn.on();
    }
}
