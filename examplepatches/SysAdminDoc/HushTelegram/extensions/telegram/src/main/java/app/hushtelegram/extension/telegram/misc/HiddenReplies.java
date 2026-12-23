/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import java.util.LinkedHashMap;
import java.util.Map;

import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;

/**
 * The second half of {@link BlockedSenders}: with its own switch on, a message in a group that
 * answers a hidden person's message is left out where theirs is. A page of messages comes with the
 * answered ones filled in, so {@link BlockedSenders} reads those itself. A message that has just
 * come in doesn't, so this remembers which messages were left out and who wrote them.
 *
 * <p>Whether that person is still hidden is asked again at every look, so taking someone off the
 * list brings the answers to them back too.
 */
final class HiddenReplies {
    private HiddenReplies() {}

    /** How many left out messages are remembered, the oldest going first. */
    static final int KEPT = 2000;

    /** Who wrote a message that was left out, and whether it was a voice message or round video. */
    static final class Author {
        final long sender;
        final boolean voice;

        Author(long sender, boolean voice) {
            this.sender = sender;
            this.voice = voice;
        }
    }

    private static final Map<String, Author> LEFT_OUT = new LinkedHashMap<String, Author>() {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Author> eldest) {
            return size() > KEPT;
        }
    };

    /** Whether the switch is on and HushTelegram isn't paused. */
    static boolean on() {
        try {
            return Utils.settingsReady() && Settings.HIDE_BLOCKED_REPLIES.get();
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HIDE_BLOCKED_IN_GROUPS, "replies switch", failure);
            return false;
        }
    }

    /** Remembers that [sender]'s message [id] was left out of [chat]. */
    static void leftOut(int account, long chat, int id, long sender, boolean voice) {
        if (id <= 0) return;
        synchronized (LEFT_OUT) {
            LEFT_OUT.put(key(account, chat, id), new Author(sender, voice));
        }
    }

    /** Who wrote message [id] in [chat], or null when it wasn't left out while the switch was on. */
    static Author author(int account, long chat, int id) {
        synchronized (LEFT_OUT) {
            return LEFT_OUT.get(key(account, chat, id));
        }
    }

    private static String key(int account, long chat, int id) {
        return account + ":" + chat + ":" + id;
    }

    static void resetForTests() {
        synchronized (LEFT_OUT) {
            LEFT_OUT.clear();
        }
    }
}
