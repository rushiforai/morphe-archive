/*
 * Copyright (C) 2026 HushTelegram contributors
 * Copyright (C) 2026 Wagg13
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Ghost-mode request gate adapted from HushTelegram:
 * https://github.com/SysAdminDoc/HushTelegram
 *
 * The patch calls drop(manager, request, callback) at the start of
 * ConnectionsManager.sendRequestInternal. Online statuses and read receipts
 * stay on the phone. The newest readHistory for each account/chat is held in
 * memory and sent through Telegram's normal request path after a message is
 * sent into that chat. A held request is marked in OURS so it passes the gate
 * exactly once.
 */
package app.morphe.extension.telegraph.ghost;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Keeps online status and read receipts private until the user replies. */
public final class GhostMode {
    private GhostMode() {
    }

    private static final String CHAT_READ = "org.telegram.tgnet.TLRPC$TL_messages_readHistory";
    private static final String CHANNEL_READ = "org.telegram.tgnet.TLRPC$TL_channels_readHistory";
    private static final String SECRET_READ = "org.telegram.tgnet.TLRPC$TL_messages_readEncryptedHistory";
    private static final String STATUS = "org.telegram.tgnet.tl.TL_account$updateStatus";

    private static final Set<String> READS = set(
            CHAT_READ,
            CHANNEL_READ,
            "org.telegram.tgnet.TLRPC$TL_messages_readMessageContents",
            "org.telegram.tgnet.TLRPC$TL_channels_readMessageContents",
            SECRET_READ,
            "org.telegram.tgnet.TLRPC$TL_messages_readDiscussion",
            "org.telegram.tgnet.TLRPC$TL_messages_readSavedHistory"
    );

    private static final Set<String> HELD_READS = set(CHAT_READ, CHANNEL_READ, SECRET_READ);

    private static final Set<String> SENDS = set(
            "org.telegram.tgnet.TLRPC$TL_messages_sendMessage",
            "org.telegram.tgnet.TLRPC$TL_messages_sendMedia",
            "org.telegram.tgnet.TLRPC$TL_messages_sendMultiMedia",
            "org.telegram.tgnet.TLRPC$TL_messages_sendInlineBotResult"
    );

    private static final Set<String> SECRET_SENDS = set(
            "org.telegram.tgnet.TLRPC$TL_messages_sendEncrypted",
            "org.telegram.tgnet.TLRPC$TL_messages_sendEncryptedFile"
            // TL_messages_sendEncryptedMultiMedia has no peer/chat field, so it cannot
            // release a chat's held read. Normal encrypted albums use peer-bearing sends.
    );

    private static final long SECRET_CHAT = 0x4000000000000000L;

    private static final class Held {
        final Object request;
        final Object callback;

        Held(Object request, Object callback) {
            this.request = request;
            this.callback = callback;
        }
    }

    /** Newest held read for each account and chat. */
    private static final Map<Integer, Map<Long, Held>> HELD = new HashMap<>();

    /** Requests this class is sending past the gate once. */
    private static final Set<Object> OURS = Collections.newSetFromMap(new IdentityHashMap<Object, Boolean>());

    private static Set<String> set(String... values) {
        return Collections.unmodifiableSet(new HashSet<>(Arrays.asList(values)));
    }

    /**
     * Asked before Telegram serializes and sends a request. True means the request
     * never leaves the phone. Unrelated requests return false immediately.
     */
    public static boolean drop(Object manager, Object request, Object callback) {
        if (request == null) return false;
        String name = request.getClass().getName();

        if (READS.contains(name)) {
            if (ours(request)) return false;
            hold(manager, name, request, callback);
            return true;
        }
        if (SENDS.contains(name) || SECRET_SENDS.contains(name)) {
            afterSend(manager, name, request);
            return false;
        }
        if (STATUS.equals(name)) {
            return goingOnline(request);
        }
        return false;
    }

    /** Online is kept back; the offline transition is always allowed. */
    private static boolean goingOnline(Object request) {
        try {
            Field offline = field(request.getClass(), "offline");
            return !offline.getBoolean(request);
        } catch (ReflectiveOperationException | RuntimeException unreadable) {
            return false;
        }
    }

    private static boolean ours(Object request) {
        synchronized (OURS) {
            return OURS.remove(request);
        }
    }

    private static void hold(Object manager, String name, Object request, Object callback) {
        if (!HELD_READS.contains(name)) return;
        try {
            Long chat = chat(name, request);
            if (chat == null) return;
            int account = account(manager);
            synchronized (HELD) {
                Map<Long, Held> reads = HELD.get(account);
                if (reads == null) HELD.put(account, reads = new HashMap<Long, Held>());
                reads.put(chat, new Held(request, callback));
            }
        } catch (ReflectiveOperationException | RuntimeException unreadable) {
            // A request that cannot be identified is still dropped, but never held.
        }
    }

    /** A reply releases only the read held for the same account and chat. */
    private static void afterSend(Object manager, String name, Object request) {
        try {
            Long chat = chat(name, request);
            if (chat == null) return;
            int account = account(manager);
            Held read;
            synchronized (HELD) {
                Map<Long, Held> reads = HELD.get(account);
                read = reads == null ? null : reads.remove(chat);
            }
            if (read != null) send(account, chat, read);
        } catch (ReflectiveOperationException | RuntimeException unreadable) {
            // Sending the user's message is more important than releasing a held read.
        }
    }

    private static void send(int account, long chat, Held read) {
        Object request = read.request;
        synchronized (OURS) {
            OURS.add(request);
        }
        boolean sent = sendRequest(account, request, read.callback);
        if (sent) {
            // The real send is asynchronous: leave OURS in place until the queued
            // request reaches sendRequestInternal and drop() consumes it.
            return;
        }
        synchronized (OURS) {
            OURS.remove(request);
        }
        // Keep it for the next reply when the real send path could not be reached.
        synchronized (HELD) {
            Map<Long, Held> reads = HELD.get(account);
            if (reads == null) HELD.put(account, reads = new HashMap<Long, Held>());
            if (!reads.containsKey(chat)) reads.put(chat, read);
        }
    }

    /**
     * Calls ConnectionsManager.getInstance(account).sendRequest(request, callback, 0).
     * The request is already marked in OURS, so it passes the patched gate once.
     */
    public static boolean sendRequest(int account, Object request, Object callback) {
        try {
            Class<?> managerType = Class.forName("org.telegram.tgnet.ConnectionsManager");
            Object manager = managerType.getMethod("getInstance", int.class).invoke(null, account);
            if (manager == null) return false;
            Class<?> tlObject = Class.forName("org.telegram.tgnet.TLObject");
            Class<?> delegate = Class.forName("org.telegram.tgnet.RequestDelegate");
            Object result = managerType.getMethod("sendRequest", tlObject, delegate, int.class)
                    .invoke(manager, request, callback, 0);
            return result instanceof Integer && (Integer) result != 0;
        } catch (ReflectiveOperationException | RuntimeException unreachable) {
            return false;
        }
    }

    private static int account(Object manager) throws ReflectiveOperationException {
        if (manager == null) throw new IllegalArgumentException("ConnectionsManager is null");
        return field(manager.getClass(), "currentAccount").getInt(manager);
    }

    /** Telegram's dialog ID for a read or send, or null when the request names no chat. */
    private static Long chat(String name, Object request) throws ReflectiveOperationException {
        boolean channelRead = CHANNEL_READ.equals(name);
        Object peer = field(request.getClass(), channelRead ? "channel" : "peer").get(request);
        if (peer == null) return null;

        if (SECRET_READ.equals(name) || SECRET_SENDS.contains(name)) {
            int id = field(peer.getClass(), "chat_id").getInt(peer);
            return id == 0 ? null : SECRET_CHAT | (id & 0xFFFFFFFFL);
        }

        long id = idOf(peer, "channel_id");
        if (id != 0) return -id;
        if (channelRead) return null;
        id = idOf(peer, "user_id");
        if (id != 0) return id;
        id = idOf(peer, "chat_id");
        return id != 0 ? -id : null;
    }

    private static long idOf(Object peer, String name) throws ReflectiveOperationException {
        try {
            return field(peer.getClass(), name).getLong(peer);
        } catch (NoSuchFieldException absent) {
            return 0;
        }
    }

    /** Finds a field in the class or any superclass, including protected app fields. */
    private static Field field(Class<?> type, String name) throws ReflectiveOperationException {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            try {
                Field found = current.getDeclaredField(name);
                found.setAccessible(true);
                return found;
            } catch (NoSuchFieldException absent) {
                // Try the superclass.
            }
        }
        throw new NoSuchFieldException(name + " on " + type.getName());
    }
}
