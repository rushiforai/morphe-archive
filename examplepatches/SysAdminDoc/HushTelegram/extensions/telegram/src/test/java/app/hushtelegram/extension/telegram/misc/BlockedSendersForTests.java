/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

/** Asks {@link BlockedSenders} about its switch, since the unpatched app never calls it. */
public final class BlockedSendersForTests {
    private BlockedSendersForTests() {}

    /** Whether a blocked person's message in a group would be left out. */
    public static boolean on() {
        return BlockedSenders.on();
    }

    /** Whether an ignored person's message in a group would be left out (#127). */
    public static boolean ignoreListOn() {
        return IgnoredUsers.on();
    }

    /** Whether an answer to either would be left out too. */
    public static boolean repliesOn() {
        return HiddenReplies.on();
    }

    /** Whether the blocked list would get its Unblock all button. */
    public static boolean unblockAll() {
        return UnblockAll.on();
    }
}
