/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import java.util.function.BiConsumer;

/** Lets a test in another package stand in for the patched stub that moves a chat list's top bar again. */
public final class PinnedSearchForTests {
    private PinnedSearchForTests() {}

    public static void scrollWith(BiConsumer<Object, Float> scroll) {
        PinnedSearch.scroll = scroll;
    }

    /** Back to the stub, with no chat list remembered. */
    public static void restore() {
        PinnedSearch.clearForTests();
    }
}
