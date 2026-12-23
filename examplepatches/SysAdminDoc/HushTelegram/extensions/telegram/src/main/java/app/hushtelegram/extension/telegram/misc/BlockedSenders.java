/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.os.SystemClock;
import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;

/**
 * Telegram still shows what someone you've blocked writes in a group you share. With the switch
 * on, an open group or supergroup leaves their messages out of its list, the way Telegram leaves
 * out a message it can't show, someone else's reply drops its quote of one, or of a part of one,
 * the way a reply to a deleted message does, and a new one from them doesn't notify. Nothing is deleted or
 * reported, and private chats and a channel's own posts stay as they are. Telegram loads only
 * the first 20 people you've blocked until its Blocked users page scrolls, so while the switch
 * is on, group messages also ask Telegram for the rest of the list a page at a time.
 *
 * <p>The same three places leave out the people on this phone's ignore list
 * ({@link IgnoredUsers}, #127) while its own switch is on, with or without this one. With that
 * switch on, a group also keeps an ignored person's picture off its reaction chips and out of the
 * list of who reacted, their typing out of its header and the chat list, and their message out of
 * its preview in the chat list. A count stays the one Telegram's server sent.
 *
 * <p>A voice message or round video from someone whose voice messages are hidden in that group
 * (#177) is left out of the same places as an ignored person's message: the open chat, its
 * notification, a reply's quote of it and the chat list's preview. The rest of what they write
 * stays, and so do their reactions and typing.
 *
 * <p>One more switch leaves out what others write in answer to a message these leave out, in the
 * same places ({@link HiddenReplies}). Your own messages always stay.
 *
 * <p>What an open chat already lists goes too, once its sender is blocked or ignored
 * ({@link ListedMessages}).
 */
public final class BlockedSenders {
    private BlockedSenders() {}

    /** The shortest gap between two asks for another page of the blocked list. */
    static final long PAGE_GAP_MS = 2000L;

    /** When the last ask for another page went out, or 0 before the first. */
    private static volatile long lastPage;

    /** The type Telegram gives a message it doesn't show. */
    static final int HIDDEN = -1;

    /**
     * Asked where an open chat reads a message's type to decide whether to list it.
     *
     * @param message Telegram's message
     * @param type the message's own type
     * @return the same type, or {@link #HIDDEN} for a blocked person's message in a group, or an
     *     answer to one while those are hidden too
     */
    public static int type(Object message, int type) {
        if (type < 0 || message == null) return type;
        boolean blocking = on();
        boolean ignoring = IgnoredUsers.on();
        if (!blocking && !ignoring) return type;
        try {
            long chat = chat(message);
            boolean post = post(message);
            long sender = sender(message);
            if (ignoring && chat < 0 && !post && !unpreviewed(chat, sender, message)) seen(message, chat);
            if (listedInGroup(chat, post, sender)) {
                String why = null;
                if (ignoring && IgnoredUsers.listed(chat, sender)) {
                    why = "ignored person's message hidden";
                } else if (ignoring && hiddenVoice(chat, sender, message)) {
                    why = "hidden voice message left out";
                } else if (blocking) {
                    topUp(message);
                    if (blocked(message, sender)) why = "message hidden";
                }
                if (why != null) {
                    remember(message, chat, sender);
                    HookStatus.counted(FamilyNames.HIDE_BLOCKED_IN_GROUPS, why);
                    return HIDDEN;
                }
            }
            if (!answersHidden(message, chat, post, blocking, ignoring)) {
                if (chat < 0 && !post) ListedMessages.listed(message);
                return type;
            }
            HookStatus.counted(FamilyNames.HIDE_BLOCKED_IN_GROUPS, "reply to a hidden person left out");
            return HIDDEN;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HIDE_BLOCKED_IN_GROUPS, "message", failure);
            return type;
        }
    }

    /**
     * Asked where Telegram decides a new message doesn't notify, right after its first reason
     * (an imported forward), so a blocked person's message in a group is skipped the same way, and
     * so is an answer to one while those are hidden too.
     *
     * @param message Telegram's message
     * @param skipped whether Telegram skips it already
     * @return true when the message shouldn't notify
     */
    public static boolean skipNotification(Object message, boolean skipped) {
        if (skipped || message == null) return skipped;
        boolean blocking = on();
        boolean ignoring = IgnoredUsers.on();
        if (!blocking && !ignoring) return false;
        try {
            long chat = chat(message);
            boolean post = post(message);
            long sender = sender(message);
            if (listedInGroup(chat, post, sender)) {
                String why = null;
                if (ignoring && leftOut(chat, sender, message)) {
                    why = "ignored person's notification skipped";
                } else if (blocking) {
                    topUp(message);
                    if (blocked(message, sender)) why = "notification skipped";
                }
                if (why != null) {
                    remember(message, chat, sender);
                    HookStatus.counted(FamilyNames.HIDE_BLOCKED_IN_GROUPS, why);
                    return true;
                }
            }
            if (!answersHidden(message, chat, post, blocking, ignoring)) return false;
            HookStatus.counted(FamilyNames.HIDE_BLOCKED_IN_GROUPS, "notification of a reply to a hidden person skipped");
            return true;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HIDE_BLOCKED_IN_GROUPS, "notification", failure);
            return false;
        }
    }

    /**
     * Asked where a message decides its reply header has a message to show, once Telegram has
     * said yes. A yes here leaves the header out, as Telegram does for a reply to a deleted
     * message. The chat's message cell asks while it draws, so this stays a few field reads and a
     * lookup, and the blocked list's next page is left to {@link #type}.
     *
     * @param message Telegram's message, the reply
     * @return true when the message replied to is a blocked person's in a group
     */
    public static boolean hideReply(Object message) {
        if (message == null) return false;
        boolean blocking = on();
        boolean ignoring = IgnoredUsers.on();
        if (!blocking && !ignoring) return false;
        try {
            Object quoted = quoted(message);
            if (quoted == null || !hiddenPersons(quoted, blocking, ignoring)) return false;
            if (awaited(message)) rebuild(message);
            HookStatus.counted(FamilyNames.HIDE_BLOCKED_IN_GROUPS, "reply quote hidden");
            return true;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HIDE_BLOCKED_IN_GROUPS, "reply quote", failure);
            return false;
        }
    }

    /** How many replies are kept whose quoted part went up before the message it's from came in. */
    static final int AWAITED_KEPT = 64;

    /** Replies in a group that show a part of a message this phone hasn't loaded yet, the oldest first. */
    private static final ArrayDeque<WeakReference<Object>> AWAITED = new ArrayDeque<>();

    /**
     * Asked with the part of a message a reply quotes, where the reply's bubble decides whether that
     * part alone gets it a header. Telegram asks that apart from {@link #hideReply}, since the part
     * travels with the reply and shows even when the message it's from is gone.
     *
     * <p>That message can come in after the bubble is built. The bubble then compares no reply with
     * no reply and stays as it is, so a reply that quotes one not loaded yet is remembered, and
     * {@link #hideReply} has its bubble built again.
     *
     * @param message Telegram's message, the reply
     * @param text the part it quotes, or null
     * @return the same text, or null when it's a hidden person's
     */
    @Nullable
    public static String quotedText(Object message, @Nullable String text) {
        if (message == null || text == null || text.isEmpty()) return text;
        boolean blocking = on();
        boolean ignoring = IgnoredUsers.on();
        if (!blocking && !ignoring) return text;
        try {
            Object quoted = quoted(message);
            if (quoted == null) {
                if (chat(message) < 0 && !post(message)) await(message);
                return text;
            }
            if (!hiddenPersons(quoted, blocking, ignoring)) return text;
            HookStatus.counted(FamilyNames.HIDE_BLOCKED_IN_GROUPS, "quoted part hidden");
            return null;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HIDE_BLOCKED_IN_GROUPS, "quoted part", failure);
            return text;
        }
    }

    private static void await(Object message) {
        synchronized (AWAITED) {
            for (WeakReference<Object> kept : AWAITED) if (kept.get() == message) return;
            AWAITED.addLast(new WeakReference<>(message));
            if (AWAITED.size() > AWAITED_KEPT) AWAITED.removeFirst();
        }
    }

    /** Whether [message] was waiting for the message it quotes. It isn't after this. */
    private static boolean awaited(Object message) {
        synchronized (AWAITED) {
            for (Iterator<WeakReference<Object>> kept = AWAITED.iterator(); kept.hasNext(); ) {
                if (kept.next().get() != message) continue;
                kept.remove();
                return true;
            }
        }
        return false;
    }

    /** Whether [quoted] is a message in a group from someone the group leaves out. */
    private static boolean hiddenPersons(Object quoted, boolean blocking, boolean ignoring) {
        long chat = chat(quoted);
        long sender = sender(quoted);
        if (!listedInGroup(chat, post(quoted), sender)) return false;
        return ignoring && leftOut(chat, sender, quoted) || blocking && blocked(quoted, sender);
    }

    /** Whether a group leaves [message] out now for who sent it, remembered the way {@link #type} remembers one. */
    static boolean leavesOut(Object message, boolean blocking, boolean ignoring) {
        if (!hiddenPersons(message, blocking, ignoring)) return false;
        remember(message, chat(message), sender(message));
        return true;
    }

    // ---- Answers to a hidden person -----------------------------------------------------------

    /**
     * Whether [message], in [chat], answers what a hidden person wrote while those answers are
     * hidden too. Your own messages stay. A service line never counts as what's answered, since
     * every message in a topic answers the line that opened it. Telegram fills in the answered
     * message for a page it loads and looks it up later for one that has just come in, which is
     * when the ones already left out are asked.
     */
    static boolean answersHidden(Object message, long chat, boolean post, boolean blocking, boolean ignoring) {
        if (chat >= 0 || post || !HiddenReplies.on() || own(message)) return false;
        Object quoted = quoted(message);
        if (quoted != null) return wrote(quoted) && hiddenPersons(quoted, blocking, ignoring);
        int answered = answeredId(message);
        if (answered <= 0) return false;
        HiddenReplies.Author author = HiddenReplies.author(account(message), chat, answered);
        if (author == null) return false;
        return ignoring && (IgnoredUsers.listed(chat, author.sender) || author.voice && IgnoredUsers.voiceHidden(chat, author.sender))
                || blocking && blocked(message, author.sender);
    }

    /** Remembers a hidden person's message that was left out, while answers to them are hidden too. */
    private static void remember(Object message, long chat, long sender) {
        if (HiddenReplies.on() && wrote(message)) {
            HiddenReplies.leftOut(account(message), chat, messageId(message), sender, voiceOrRound(message));
        }
    }

    // ---- The ignore list's other places (#127) ------------------------------------------------

    /** The message whose reaction chips are being laid out, from the layout's start. Main thread only. */
    private static WeakReference<Object> reacting = new WeakReference<>(null);

    /** Called first thing when a message lays out its reaction chips. */
    public static void reactionsOf(Object message) {
        reacting = new WeakReference<>(message);
    }

    /**
     * Asked with the pictures a reaction chip is about to show, the latest people to react with
     * it. When one is an ignored person in a group the chip shows none, so it falls back to the
     * count the server sent rather than a picture row with someone missing.
     *
     * @return the same list, or an empty one
     */
    public static ArrayList<?> reactors(ArrayList<?> users) {
        if (users == null || users.isEmpty()) return users;
        Object message = reacting.get();
        if (message == null || !IgnoredUsers.on()) return users;
        try {
            long chat = chat(message);
            if (chat >= 0 || post(message)) return users;
            for (Object user : users) {
                if (IgnoredUsers.listed(chat, userOf(user))) {
                    HookStatus.counted(FamilyNames.HIDE_BLOCKED_IN_GROUPS, "ignored person's reaction picture hidden");
                    return new ArrayList<>();
                }
            }
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HIDE_BLOCKED_IN_GROUPS, "reaction pictures", failure);
        }
        return users;
    }

    /**
     * Asked before the list of who reacted to a message sorts its rows, each time a page of them
     * comes in. An ignored person's rows go; the counts on its tabs stay the server's.
     */
    public static void reacted(Object list, List<?> rows) {
        if (list == null || rows == null || rows.isEmpty() || !IgnoredUsers.on()) return;
        try {
            Object message = reactedMessage(list);
            if (message == null) return;
            long chat = chat(message);
            if (chat >= 0 || post(message)) return;
            boolean removed = false;
            for (Iterator<?> row = rows.iterator(); row.hasNext(); ) {
                if (IgnoredUsers.listed(chat, peerUser(row.next()))) {
                    row.remove();
                    removed = true;
                }
            }
            if (removed) HookStatus.counted(FamilyNames.HIDE_BLOCKED_IN_GROUPS, "ignored person's reaction left out of the list");
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HIDE_BLOCKED_IN_GROUPS, "who reacted", failure);
        }
    }

    /**
     * Asked with the people typing in a chat while Telegram builds its "is typing" lines, which a
     * group's header and the chat list show. Telegram's own list is never changed.
     *
     * @param dialog the chat's ID, a {@link Long}
     * @return the same list, or a copy without the ignored people in a group
     */
    public static ArrayList<?> typing(Object dialog, ArrayList<?> users) {
        if (users == null || users.isEmpty() || !(dialog instanceof Long) || (Long) dialog >= 0 || !IgnoredUsers.on()) return users;
        long chat = (Long) dialog;
        try {
            ArrayList<Object> kept = null;
            for (int i = 0; i < users.size(); i++) {
                Object user = users.get(i);
                if (IgnoredUsers.listed(chat, typingUser(user))) {
                    if (kept == null) kept = new ArrayList<>(users.subList(0, i));
                } else if (kept != null) {
                    kept.add(user);
                }
            }
            if (kept == null) return users;
            HookStatus.counted(FamilyNames.HIDE_BLOCKED_IN_GROUPS, "ignored person's typing hidden");
            return kept;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HIDE_BLOCKED_IN_GROUPS, "typing", failure);
            return users;
        }
    }

    /** How many chats' stand-in previews are kept. */
    static final int PREVIEWS_KEPT = 64;

    /** The newest message seen from someone not ignored, per account and group, the least recently used going first. */
    private static final Map<String, Object> PREVIEWS = new LinkedHashMap<String, Object>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Object> eldest) {
            return size() > PREVIEWS_KEPT;
        }
    };

    /**
     * Asked with the messages a chat list row is about to preview, the newest first. When that's an
     * ignored person's in a group, or an answer to one while those are hidden too, the row previews
     * the newest message loaded from anyone else, or nothing when none is loaded, so Telegram shows
     * its own text for a chat without one.
     *
     * @return the same list, a list of the stand-in, or null
     */
    @Nullable
    public static ArrayList<?> preview(ArrayList<?> messages) {
        if (messages == null || messages.isEmpty() || !IgnoredUsers.on()) return messages;
        try {
            Object top = messages.get(0);
            if (top == null) return messages;
            long chat = chat(top);
            if (chat >= 0 || post(top)) return messages;
            if (!unpreviewed(chat, sender(top), top)) {
                seen(top, chat);
                return messages;
            }
            Object standIn = standIn(top, chat);
            if (standIn == null) {
                HookStatus.counted(FamilyNames.HIDE_BLOCKED_IN_GROUPS, "ignored person's preview left empty");
                return null;
            }
            HookStatus.counted(FamilyNames.HIDE_BLOCKED_IN_GROUPS, "ignored person's preview replaced");
            ArrayList<Object> shown = new ArrayList<>(1);
            shown.add(standIn);
            return shown;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HIDE_BLOCKED_IN_GROUPS, "chat preview", failure);
            return messages;
        }
    }

    /** Keeps [message] as the group's stand-in preview when it's newer than the one kept. */
    static void seen(Object message, long chat) {
        String key = account(message) + ":" + chat;
        int id = messageId(message);
        synchronized (PREVIEWS) {
            Object kept = PREVIEWS.get(key);
            if (kept == null || messageId(kept) < id) PREVIEWS.put(key, message);
        }
    }

    /** The kept stand-in for [top]'s group, unless it's [top] itself or the group leaves it out now. */
    @Nullable
    static Object standIn(Object top, long chat) {
        Object kept;
        synchronized (PREVIEWS) {
            kept = PREVIEWS.get(account(top) + ":" + chat);
        }
        if (kept == null || kept == top || messageId(kept) == messageId(top) || unpreviewed(chat, sender(kept), kept)) return null;
        return kept;
    }

    /** Whether the ignore list keeps [message] out of its group's preview: it's left out, or it answers one that is. */
    private static boolean unpreviewed(long chat, long sender, Object message) {
        return leftOut(chat, sender, message) || answersHidden(message, chat, false, false, true);
    }

    /**
     * Whether a group leaves [message], from [sender] in [chat], out for the ignore list: they're
     * ignored there, or it's a voice message or round video and theirs are hidden there. The switch
     * isn't read.
     */
    static boolean leftOut(long chat, long sender, Object message) {
        return IgnoredUsers.listed(chat, sender) || hiddenVoice(chat, sender, message);
    }

    /**
     * Whether [message] is a voice message or round video [sender] sent in [chat], where theirs are
     * hidden. A message they forwarded counts as theirs; one of theirs someone else forwarded doesn't.
     */
    static boolean hiddenVoice(long chat, long sender, Object message) {
        return IgnoredUsers.voiceHidden(chat, sender) && voiceOrRound(message);
    }

    static void resetForTests() {
        synchronized (PREVIEWS) {
            PREVIEWS.clear();
        }
        synchronized (AWAITED) {
            AWAITED.clear();
        }
        reacting = new WeakReference<>(null);
        HiddenReplies.resetForTests();
        ListedMessages.resetForTests();
    }

    /**
     * Asks Telegram for the next page of the blocked list, at most once every
     * {@link #PAGE_GAP_MS}, on the main thread where Telegram asks for its own pages.
     */
    static void topUp(Object message) {
        long now = SystemClock.uptimeMillis();
        if (lastPage != 0L && now - lastPage < PAGE_GAP_MS) return;
        lastPage = now;
        Utils.runOnMainThread(() -> {
            try {
                if (loadMoreBlocked(message)) HookStatus.counted(FamilyNames.HIDE_BLOCKED_IN_GROUPS, "blocked list page asked");
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.HIDE_BLOCKED_IN_GROUPS, "blocked list", failure);
            }
        });
    }

    /** Forgets when the last page was asked for. */
    static void resetPaging() {
        lastPage = 0L;
    }

    /**
     * A person's message in a group or supergroup. Private and secret chats have positive IDs, a
     * channel's posts carry Telegram's post flag, and a sender with a negative ID is a chat or
     * channel speaking, never a person.
     */
    static boolean listedInGroup(long chat, boolean post, long sender) {
        return chat < 0 && !post && sender > 0;
    }

    /** Whether the switch is on and HushTelegram isn't paused. */
    static boolean on() {
        HookStatus.invoked(FamilyNames.HIDE_BLOCKED_IN_GROUPS);
        try {
            return Utils.settingsReady() && Settings.HIDE_BLOCKED_IN_GROUPS.get();
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HIDE_BLOCKED_IN_GROUPS, "switch", failure);
            return false;
        }
    }

    /** The message's chat. Replaced when patching. */
    public static long chat(Object message) { return 0L; }

    /** Who sent the message. Replaced when patching. */
    public static long sender(Object message) { return 0L; }

    /** Whether the message is a channel post. Replaced when patching. */
    public static boolean post(Object message) { return false; }

    /** The message this one replies to, or null before it's loaded. Replaced when patching. */
    public static Object quoted(Object message) { return null; }

    /** Has the message's bubble built again the next time the chat updates it. Replaced when patching. */
    public static void rebuild(Object message) {}

    /**
     * Asks the message's account for the next page of its blocked list unless the list is
     * complete or a page is on its way. Replaced when patching.
     *
     * @return whether a page was asked for
     */
    public static boolean loadMoreBlocked(Object message) { return false; }

    /** Whether the message's account has blocked {@code peer}. Replaced when patching. */
    public static boolean blocked(Object message, long peer) { return false; }

    /** A Telegram user's ID, or 0 for anything else, a chat included. Replaced when patching. */
    public static long userOf(Object user) { return 0L; }

    /** The message the list of who reacted is about. Replaced when patching. */
    public static Object reactedMessage(Object list) { return null; }

    /** The person behind a row of the list of who reacted, or 0 for a chat or anything else. Replaced when patching. */
    public static long peerUser(Object row) { return 0L; }

    /** The person behind one of a chat's typing entries, or 0 for anything else. Replaced when patching. */
    public static long typingUser(Object typing) { return 0L; }

    /** The account the message belongs to. Replaced when patching. */
    public static int account(Object message) { return 0; }

    /** The message's ID. Replaced when patching. */
    public static int messageId(Object message) { return 0; }

    /** Whether the message is a voice message or a round video. Replaced when patching. */
    public static boolean voiceOrRound(Object message) { return false; }

    /** Whether the message is the reader's own. Replaced when patching. */
    public static boolean own(Object message) { return false; }

    /** Whether someone wrote the message, so it isn't a service line. Replaced when patching. */
    public static boolean wrote(Object message) { return false; }

    /** The ID of the message this one answers in the same chat, or 0. Replaced when patching. */
    public static int answeredId(Object message) { return 0; }

    /** Whether this build tells voice messages apart, so they can be hidden. Replaced when patching. */
    public static boolean voicesKnown() { return false; }
}
