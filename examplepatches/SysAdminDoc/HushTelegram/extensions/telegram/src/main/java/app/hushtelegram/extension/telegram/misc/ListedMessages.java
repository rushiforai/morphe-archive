/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import java.lang.ref.WeakReference;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;

/**
 * What an open group already lists from other people, so it can go the moment the group starts
 * leaving its sender out. {@link BlockedSenders#type} is only asked as a message is listed, so
 * without this a message stayed until the chat was opened again: after you blocked someone from the
 * chat, after another page of the blocked list came in, and after you ignored someone or hid their
 * voice messages there.
 *
 * <p>They leave with Telegram's own "messages deleted" notice, the one Hide for me uses, which the
 * screens showing them act on without touching the server or the messages saved on this phone.
 * Taking someone off a list brings nothing back until the chat is opened again.
 *
 * <p>Messages are held weakly, so a closed chat's are let go as before.
 */
public final class ListedMessages {
    private ListedMessages() {}

    /** How many listed messages are remembered, the earliest listed going first. */
    static final int KEPT = 2000;

    private static final ArrayDeque<WeakReference<Object>> LISTED = new ArrayDeque<>();

    /** Remembers [message], which an open group is about to list. */
    static void listed(Object message) {
        synchronized (LISTED) {
            LISTED.addLast(new WeakReference<>(message));
            while (LISTED.size() > KEPT) LISTED.removeFirst();
        }
    }

    /**
     * Called where an open chat hears that the blocked list changed: someone was blocked or
     * unblocked, or another page of the list came in.
     */
    public static void blockedListChanged() {
        if (BlockedSenders.on()) recheck();
    }

    /** Takes what a group now leaves out off the open chats that list it, after the current work on the main thread. */
    static void recheck() {
        Utils.runOnMainThread(() -> {
            try {
                leave();
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.HIDE_BLOCKED_IN_GROUPS, "listed messages", failure);
            }
        });
    }

    /** One group's messages that go, with one of them to say which chat and account they're in. */
    private static final class Leaving {
        final Object first;
        final ArrayList<Integer> ids = new ArrayList<>();

        Leaving(Object first) {
            this.first = first;
        }
    }

    private static void leave() {
        boolean blocking = BlockedSenders.on();
        boolean ignoring = IgnoredUsers.on();
        if (!blocking && !ignoring) return;
        Map<String, Leaving> leaving = new LinkedHashMap<>();
        Set<Object> gone = Collections.newSetFromMap(new IdentityHashMap<>());
        // The people's own first, since an answer to one of them may only know its ID.
        List<Object> others = new ArrayList<>();
        for (Object message : listed()) {
            if (BlockedSenders.leavesOut(message, blocking, ignoring)) {
                add(leaving, message);
                gone.add(message);
            } else {
                others.add(message);
            }
        }
        for (Object message : others) {
            if (BlockedSenders.answersHidden(message, BlockedSenders.chat(message), BlockedSenders.post(message), blocking, ignoring)) {
                add(leaving, message);
                gone.add(message);
            }
        }
        if (gone.isEmpty()) return;
        forget(gone);
        for (Leaving group : leaving.values()) {
            vanish(group.first, group.ids);
            HookStatus.counted(FamilyNames.HIDE_BLOCKED_IN_GROUPS, "listed messages left an open chat");
        }
    }

    /** Puts [message] with its group's, unless it numbers its messages apart from the chat or isn't sent yet. */
    private static void add(Map<String, Leaving> leaving, Object message) {
        int id = BlockedSenders.messageId(message);
        if (id <= 0 || apart(message)) return;
        String key = BlockedSenders.account(message) + ":" + BlockedSenders.chat(message);
        Leaving group = leaving.get(key);
        if (group == null) leaving.put(key, group = new Leaving(message));
        if (!group.ids.contains(id)) group.ids.add(id);
    }

    /** The remembered messages still in memory, the earliest listed first. */
    private static List<Object> listed() {
        List<Object> held = new ArrayList<>();
        synchronized (LISTED) {
            for (Iterator<WeakReference<Object>> each = LISTED.iterator(); each.hasNext(); ) {
                Object message = each.next().get();
                if (message == null) each.remove();
                else held.add(message);
            }
        }
        return held;
    }

    private static void forget(Set<Object> gone) {
        synchronized (LISTED) {
            for (Iterator<WeakReference<Object>> each = LISTED.iterator(); each.hasNext(); ) {
                if (gone.contains(each.next().get())) each.remove();
            }
        }
    }

    static int countForTests() {
        return listed().size();
    }

    static void resetForTests() {
        synchronized (LISTED) {
            LISTED.clear();
        }
    }

    /** Whether the message is scheduled or a quick reply, both of which number their messages apart from the chat. Replaced when patching. */
    public static boolean apart(Object message) { return true; }

    /** Posts Telegram's "messages deleted" notice for [ids] in the message's chat, which only the screens showing them act on. Replaced when patching. */
    public static void vanish(Object message, ArrayList<Integer> ids) {}
}
