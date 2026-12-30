/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 * Copyright 2026 HushGram contributors <https://github.com/SysAdminDoc/HushGram>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.morphe.extension.instagram.patches.dm;

import android.content.Context;
import android.content.SharedPreferences;

import com.instagram.common.session.UserSession;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import app.morphe.extension.instagram.utils.Pref;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;

/**
 * Keeps chats opened while viewing DMs anonymously marked as read on this device across inbox
 * refreshes and app restarts without sending read receipts. Each chat stays read until a newer
 * message arrives (or the user manually marks it unread).
 */
@SuppressWarnings("unused")
public final class KeepChatsReadLocally {
    static final String PREFS_FILE = "meloneko_read_here";
    static final int MAX_CHATS = 500;

    private static volatile ReadHereStore sStore;

    private KeepChatsReadLocally() {
    }

    private static String getStoreGetterClassName() {
        return "className";
    }

    private static String getStoreGetterMethodName() {
        return "methodName";
    }

    private static String getStoreClassName() {
        return "className";
    }

    private static String getApplyLifecycleClassName() {
        return "className";
    }

    private static String getApplyLifecycleMethodName() {
        return "methodName";
    }

    // Replaced with direct bytecode reads/writes by ViewDmAnonymouslyPatch to avoid reflection.
    private static String getThreadId(Object summary) {
        return null;
    }

    private static String getNewestMessageId(Object summary) {
        return null;
    }

    private static Object getCursorOf(Object reader) {
        return null;
    }

    private static Object getCursorSession(Object reader) {
        return null;
    }

    private static List<?> getCursorItems(Object reader, Object key) {
        return null;
    }

    private static String getCursorItemId(Object cursor) {
        return null;
    }

    private static void moveCursorTo(Object cursor, String itemId) {
    }

    private static String getDirectMessageItemId(Object message) {
        return null;
    }

    private static String getDirectThreadKeyId(Object key) {
        return null;
    }

    interface CursorBridge {
        String accountId(Object reader);
        String threadId(Object key);
        Object cursorOf(Object reader);
        List<?> cursorItems(Object reader, Object key);
        String cursorItemId(Object cursor);
        String messageItemId(Object message);
        void moveCursorTo(Object cursor, String itemId);
    }

    private static final CursorBridge INSTAGRAM_CURSOR = new CursorBridge() {
        @Override
        public String accountId(Object reader) {
            Object session = getCursorSession(reader);
            return session instanceof UserSession ? safeUserId((UserSession) session) : null;
        }

        @Override
        public String threadId(Object key) {
            return getDirectThreadKeyId(key);
        }

        @Override
        public Object cursorOf(Object reader) {
            return getCursorOf(reader);
        }

        @Override
        public List<?> cursorItems(Object reader, Object key) {
            return getCursorItems(reader, key);
        }

        @Override
        public String cursorItemId(Object cursor) {
            return getCursorItemId(cursor);
        }

        @Override
        public String messageItemId(Object message) {
            return getDirectMessageItemId(message);
        }

        @Override
        public void moveCursorTo(Object cursor, String itemId) {
            KeepChatsReadLocally.moveCursorTo(cursor, itemId);
        }
    };

    private static ReadHereStore store() {
        ReadHereStore current = sStore;
        if (current != null) return current;
        synchronized (KeepChatsReadLocally.class) {
            if (sStore == null) {
                Context context = Utils.getContext();
                SharedPreferences prefs = context == null ? null
                        : context.getSharedPreferences(PREFS_FILE, Context.MODE_PRIVATE);
                sStore = new ReadHereStore(prefs);
            }
            return sStore;
        }
    }

    static void resetStoreForTests(SharedPreferences prefs) {
        synchronized (KeepChatsReadLocally.class) {
            sStore = new ReadHereStore(prefs);
        }
    }

    private static boolean isActive() {
        return Pref.keepChatsReadLocally() && Pref.viewDmAnonymously();
    }

    private static String safeUserId(UserSession session) {
        if (session == null) return null;
        try {
            String userId = session.getUserId();
            return userId == null || userId.isEmpty() ? null : userId;
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static void markReadLocally(UserSession session, Object seenMutation,
                                       String threadId, String messageId) {
        if (session == null || seenMutation == null) return;
        String accountId = null;
        ReadHereStore activeStore = null;
        ReadHereStore.RollbackToken rollback = null;
        try {
            // Persist before optimistic UI transition so queued listeners, refreshes, and restarts keep it read.
            accountId = safeUserId(session);
            if (accountId != null && threadId != null && !threadId.isEmpty()
                    && messageId != null && !messageId.isEmpty()) {
                activeStore = store();
                rollback = activeStore.record(accountId, threadId, messageId, System.currentTimeMillis());
            }

            Class<?> storeGetterClass = Class.forName(getStoreGetterClassName());
            Method storeGetter = storeGetterClass.getMethod(
                    getStoreGetterMethodName(), UserSession.class);
            Object threadStore = storeGetter.invoke(null, session);
            if (threadStore == null) return;

            Class<?> storeClass = Class.forName(getStoreClassName());
            Class<?> lifecycleClass = Class.forName(getApplyLifecycleClassName());
            Method applyLifecycle = lifecycleClass.getMethod(
                    getApplyLifecycleMethodName(), seenMutation.getClass(), storeClass, String.class);

            // "queued" triggers DirectThreadStoreImpl.EmM (updates UI listeners / clears unread badge).
            applyLifecycle.invoke(null, seenMutation, threadStore, "queued");
            try {
                // "uploaded" triggers DirectThreadStoreImpl.AVM (commits the local seen marker).
                applyLifecycle.invoke(null, seenMutation, threadStore, "uploaded");
            } catch (Throwable uploadedError) {
                // Roll back the optimistic queued marker so UI doesn't stay read without a committed marker.
                if (activeStore != null && rollback != null) {
                    activeStore.restore(rollback);
                }
                try {
                    applyLifecycle.invoke(null, seenMutation, threadStore, "upload_failed_permanent");
                } catch (Throwable rollbackError) {
                    Logger.printException(() -> "Could not roll back optimistic local read state", rollbackError);
                }
                Logger.printException(() -> "Could not commit local read state", uploadedError);
            }
        } catch (Throwable t) {
            Logger.printException(() -> "Could not mark chat as read locally", t);
        }
    }

    /** Called at the start of the thread summary's unread(UserSession) check. */
    public static boolean isReadHere(Object summary, Object sessionObj) {
        try {
            if (summary == null || !(sessionObj instanceof UserSession) || !isActive()) return false;
            ReadHereStore activeStore = store();
            if (activeStore.isEmpty()) return false;
            String accountId = safeUserId((UserSession) sessionObj);
            if (accountId == null) return false;
            String threadId = getThreadId(summary);
            String newestId = getNewestMessageId(summary);
            return activeStore.isReadUpTo(accountId, threadId, newestId);
        } catch (Throwable t) {
            Logger.printException(() -> "KeepChatsReadLocally.isReadHere failed", t);
            return false;
        }
    }

    /** Called at the start of the thread summary's seen(accountId, itemId, senderId) check. */
    public static boolean isSeenHere(Object summary, String accountId, String itemId) {
        try {
            if (summary == null || accountId == null || itemId == null || !isActive()) return false;
            ReadHereStore activeStore = store();
            if (activeStore.isEmpty()) return false;
            String threadId = getThreadId(summary);
            return activeStore.isReadUpTo(accountId, threadId, itemId);
        } catch (Throwable t) {
            Logger.printException(() -> "KeepChatsReadLocally.isSeenHere failed", t);
            return false;
        }
    }

    /**
     * Called inside Instagram's in-thread read-cursor lookup right after the server cursor is
     * fetched. Advances the cursor in memory only when this device already read past it, removing
     * the stale "New Messages" divider and jump-to-top without sending any seen receipt.
     */
    public static void localCursor(Object reader, Object source, Object key) {
        try {
            if (reader == null || key == null || !isActive()) return;
            localCursor(reader, key, store(), INSTAGRAM_CURSOR);
        } catch (Throwable t) {
            Logger.printException(() -> "KeepChatsReadLocally.localCursor failed", t);
        }
    }

    static void localCursor(Object reader, Object key, ReadHereStore activeStore, CursorBridge bridge) {
        if (reader == null || key == null || activeStore == null || activeStore.isEmpty()) return;
        String accountId = bridge.accountId(reader);
        String threadId = bridge.threadId(key);
        if (accountId == null || accountId.isEmpty() || threadId == null || threadId.isEmpty()) return;
        String savedId = activeStore.messageOf(accountId, threadId);
        if (savedId == null || savedId.isEmpty()) return;
        Object cursor = bridge.cursorOf(reader);
        List<?> items = bridge.cursorItems(reader, key);
        if (cursor == null || items == null || items.isEmpty()) return;
        String serverAt = bridge.cursorItemId(cursor);
        int seenIndex = -1;
        int viewedIndex = -1;
        String targetId = null;
        for (int i = 0; i < items.size(); i++) {
            Object item = items.get(i);
            if (item == null) continue;
            String id = bridge.messageItemId(item);
            if (id == null || id.isEmpty()) continue;
            if (id.equals(serverAt)) {
                seenIndex = i;
            }
            if (isReadOrEarlier(savedId, id)) {
                viewedIndex = i;
                targetId = id;
            }
        }
        // Items run oldest first. Only move the cursor strictly forward, never backward.
        if (targetId == null || viewedIndex < 0 || viewedIndex <= seenIndex) return;
        if (serverAt != null && !serverAt.isEmpty() && isReadOrEarlier(serverAt, targetId)) return;
        bridge.moveCursorTo(cursor, targetId);
    }

    static boolean isReadOrEarlier(String savedId, String itemId) {
        if (savedId == null || itemId == null || savedId.isEmpty() || itemId.isEmpty()) return false;
        if (savedId.equals(itemId)) return true;
        // Length-38 IDs are non-chronological client tokens (matches Instagram's own seen check).
        if (savedId.length() != 38 && itemId.length() != 38
                && isAsciiDigits(savedId) && isAsciiDigits(itemId)) {
            if (savedId.length() != itemId.length()) {
                return itemId.length() < savedId.length();
            }
            return itemId.compareTo(savedId) <= 0;
        }
        return false;
    }

    private static boolean isAsciiDigits(String value) {
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c < '0' || c > '9') return false;
        }
        return !value.isEmpty();
    }

    /**
     * Separate SharedPreferences-backed LRU store of (account, thread) -> last locally read message ID.
     * Kept out of the main preferences file so chat/message IDs never enter settings backups.
     */
    static final class ReadHereStore {
        private final SharedPreferences prefs;
        private final LinkedHashMap<String, Entry> chats = new LinkedHashMap<>();
        private boolean loaded;

        ReadHereStore(SharedPreferences prefs) {
            this.prefs = prefs;
        }

        static final class RollbackToken {
            final String key;
            final String recordedMessageId;
            final Entry previous;

            RollbackToken(String key, String recordedMessageId, Entry previous) {
                this.key = key;
                this.recordedMessageId = recordedMessageId;
                this.previous = previous;
            }
        }

        synchronized RollbackToken record(String accountId, String threadId, String messageId, long now) {
            if (accountId == null || threadId == null || messageId == null
                    || accountId.isEmpty() || threadId.isEmpty() || messageId.isEmpty()) {
                return null;
            }
            load();
            String key = key(accountId, threadId);
            Entry existing = chats.get(key);
            // Don't regress the local watermark if a stale callback arrives for an older message.
            if (existing != null && !existing.messageId.equals(messageId)
                    && isReadOrEarlier(existing.messageId, messageId)) {
                return null;
            }
            chats.remove(key);
            chats.put(key, new Entry(key, now, messageId));
            SharedPreferences.Editor editor = prefs == null ? null
                    : prefs.edit().putString(key, now + "/" + messageId);
            Iterator<String> oldest = chats.keySet().iterator();
            while (chats.size() > MAX_CHATS && oldest.hasNext()) {
                String evicted = oldest.next();
                oldest.remove();
                if (editor != null) editor.remove(evicted);
            }
            if (editor != null) editor.apply();
            return new RollbackToken(key, messageId, existing);
        }

        synchronized void restore(RollbackToken token) {
            if (token == null) return;
            load();
            Entry current = chats.get(token.key);
            // Only undo if no newer watermark replaced this attempt.
            if (current == null || !current.messageId.equals(token.recordedMessageId)) {
                return;
            }
            SharedPreferences.Editor editor = prefs == null ? null : prefs.edit();
            if (token.previous == null) {
                chats.remove(token.key);
                if (editor != null) editor.remove(token.key);
            } else {
                chats.put(token.key, token.previous);
                if (editor != null) {
                    editor.putString(token.key, token.previous.timestamp + "/" + token.previous.messageId);
                }
            }
            if (editor != null) editor.apply();
        }

        synchronized boolean isReadUpTo(String accountId, String threadId, String messageId) {
            if (accountId == null || threadId == null || messageId == null) return false;
            load();
            Entry entry = chats.get(key(accountId, threadId));
            return entry != null && isReadOrEarlier(entry.messageId, messageId);
        }

        synchronized String messageOf(String accountId, String threadId) {
            if (accountId == null || threadId == null) return null;
            load();
            Entry entry = chats.get(key(accountId, threadId));
            return entry != null ? entry.messageId : null;
        }

        synchronized boolean isEmpty() {
            load();
            return chats.isEmpty();
        }

        synchronized int size() {
            load();
            return chats.size();
        }

        private void load() {
            if (loaded) return;
            chats.clear();
            loaded = true;
            if (prefs == null) return;
            List<String> dropped = new ArrayList<>();
            List<Entry> entries = new ArrayList<>();
            for (Map.Entry<String, ?> raw : prefs.getAll().entrySet()) {
                Entry parsed = Entry.parse(raw.getKey(), raw.getValue());
                if (parsed == null) dropped.add(raw.getKey());
                else entries.add(parsed);
            }
            Collections.sort(entries, (a, b) -> Long.compare(a.timestamp, b.timestamp));
            int surplus = Math.max(0, entries.size() - MAX_CHATS);
            for (int i = 0; i < entries.size(); i++) {
                Entry entry = entries.get(i);
                if (i < surplus) dropped.add(entry.key);
                else chats.put(entry.key, entry);
            }
            if (!dropped.isEmpty()) {
                SharedPreferences.Editor editor = prefs.edit();
                for (String key : dropped) editor.remove(key);
                editor.apply();
            }
        }

        static String key(String accountId, String threadId) {
            return accountId.length() + ":" + accountId + "/" + threadId;
        }

        private static final class Entry {
            final String key;
            final long timestamp;
            final String messageId;

            Entry(String key, long timestamp, String messageId) {
                this.key = key;
                this.timestamp = timestamp;
                this.messageId = messageId;
            }

            static Entry parse(String key, Object value) {
                if (!(value instanceof String)) return null;
                String text = (String) value;
                int slash = text.indexOf('/');
                if (slash <= 0 || slash == text.length() - 1) return null;
                try {
                    long ts = Long.parseLong(text.substring(0, slash));
                    String msgId = text.substring(slash + 1);
                    return new Entry(key, ts, msgId);
                } catch (NumberFormatException ignored) {
                    return null;
                }
            }
        }
    }
}
