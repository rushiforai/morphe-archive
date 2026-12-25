package app.hushmessenger.extension;

import android.content.SharedPreferences;
import android.os.SystemClock;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Which chats Hide read receipts keeps unseen: every chat, which is how it arrives, every chat but the picked ones, or
 * only the picked ones. The read hook hands over the chat's key, so the pick follows it; a Seen that comes without one
 * keeps every chat's rule. Messenger's typing call and its Delivered batch name no chat, so Hide typing indicator and
 * Hide Delivered still cover every chat. The chats to pick from are the newest on the chat list, read as it loads.
 */
final class ReadReceiptChats {
    private ReadReceiptChats() {}

    static final String KEY = "hide_read_receipts";
    static final String SCOPE = "hide_read_receipts_scope";
    static final String ALL = "all", EXCEPT = "except", ONLY = "only";
    static final List<String> SCOPES = Arrays.asList(ALL, EXCEPT, ONLY);
    /** One switch per chat, this prefix and the chat's key, so each binds like any other switch. */
    static final String CHAT_PREFIX = "hide_read_receipts_chat_";
    /** The chats to pick from, "key TAB name" a line, newest first. Names stay on this phone, out of backups. */
    static final String RECENT = "hide_read_receipts_recent";
    /** Chats listed that aren't picked; a picked chat stays on the list past it. */
    static final int RECENT_LIMIT = 20;
    /** The most chats the list keeps, picked ones included. */
    static final int MAX_LISTED = 40;
    /** The chat list reads itself often, so its chats are looked at once in this long. */
    static final long LOOK_MILLIS = 10_000;
    private static volatile long nextLook;

    static void resetForTests() {
        nextLook = 0;
    }

    /** The scope picked. Anything else in the store, or none, reads as every chat. */
    static String scope() {
        SharedPreferences prefs = Settings.preferences;
        Object saved;
        try {
            saved = prefs == null ? null : prefs.getString(SCOPE, null);
        } catch (ClassCastException damaged) {
            saved = null;
        }
        return SCOPES.contains(saved) ? (String) saved : ALL;
    }

    /** Whether Hide read receipts keeps [thread] unseen, the switch itself aside. A Seen with no chat keeps every chat's rule. */
    static boolean covers(Object thread) {
        String scope = scope();
        if (ALL.equals(scope) || thread == null) return true;
        SharedPreferences prefs = Settings.preferences;
        boolean picked = prefs != null && prefs.getBoolean(CHAT_PREFIX + thread, false);
        return ONLY.equals(scope) == picked;
    }

    /**
     * The chat list just read [rows]: its newest chats go on top of the ones to pick from, named the way the list names
     * them without [self], the account. Nothing is kept while Hide read receipts is off, paused or in safe mode.
     */
    static void listed(ChatHiding.Route target, List<?> rows, String self) {
        try {
            if (self == null || rows.isEmpty() || !Settings.wouldUse(KEY)) return;
            long now = SystemClock.uptimeMillis();
            if (now < nextLook) return;
            nextLook = now + LOOK_MILLIS;
            List<String[]> newest = new ArrayList<>();
            Set<String> keys = new HashSet<>();
            for (Object row : rows) {
                if (newest.size() >= RECENT_LIMIT) break;
                if (!target.summary.isInstance(row)) continue;
                String key = target.key(row);
                String name = target.name(row, self);
                if (!key.isEmpty() && !name.isEmpty() && keys.add(key)) newest.add(new String[] {key, name});
            }
            remember(newest);
        } catch (Throwable error) {
            Settings.hookFailedPrivately(KEY, "Can't list the chats to keep unseen", error);
        }
    }

    /** Puts [newest] at the top of the chats to pick from, in their order. Picked chats stay listed past [RECENT_LIMIT]. */
    static synchronized void remember(List<String[]> newest) {
        SharedPreferences prefs = Settings.preferences;
        if (prefs == null || newest.isEmpty()) return;
        StringBuilder list = new StringBuilder();
        Set<String> listed = new HashSet<>();
        int others = 0;
        List<String[]> chats = new ArrayList<>(newest);
        int fresh = chats.size();
        chats.addAll(recent());
        for (int i = 0; i < chats.size() && listed.size() < MAX_LISTED; i++) {
            String[] chat = chats.get(i);
            boolean picked = prefs.getBoolean(CHAT_PREFIX + chat[0], false);
            // The chats just read all go in; an older one that isn't picked only while there's room.
            if (!picked && i >= fresh && others >= RECENT_LIMIT) continue;
            if (add(list, listed, chat) && !picked) others++;
        }
        String text = list.toString();
        if (!text.equals(saved(prefs))) prefs.edit().putString(RECENT, text).apply();
    }

    /** Adds [chat] once, unless a tab or line break in its key would break the list. False when it didn't go in. */
    private static boolean add(StringBuilder list, Set<String> listed, String[] chat) {
        String key = chat[0], name = chat[1].replace('\t', ' ').replace('\n', ' ').replace('\r', ' ').trim();
        if (key.isEmpty() || name.isEmpty() || key.indexOf('\t') >= 0 || key.indexOf('\n') >= 0 || !listed.add(key)) return false;
        if (list.length() > 0) list.append('\n');
        list.append(key).append('\t').append(name);
        return true;
    }

    private static String saved(SharedPreferences prefs) {
        try {
            return prefs == null ? null : prefs.getString(RECENT, null);
        } catch (ClassCastException damaged) {
            return null;
        }
    }

    /** The chats to pick from as {key, name} pairs, newest first. */
    static List<String[]> recent() {
        List<String[]> chats = new ArrayList<>();
        String saved = saved(Settings.preferences);
        if (saved == null) return chats;
        for (String line : saved.split("\n")) {
            String[] entry = line.split("\t", 2);
            if (entry.length == 2 && !entry[0].isEmpty()) chats.add(entry);
        }
        return chats;
    }
}
