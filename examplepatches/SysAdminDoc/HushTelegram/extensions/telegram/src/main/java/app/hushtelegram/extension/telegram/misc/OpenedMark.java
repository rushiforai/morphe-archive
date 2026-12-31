/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.content.Context;

import androidx.annotation.Nullable;

import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;

import java.lang.reflect.Proxy;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Mark as opened in the message menu (#120). With Keep view-once and timed media on, opening such
 * media never tells the server, so the sender never sees it opened. This row tells it for one
 * message, the way Telegram's own viewer does: messages.readMessageContents, or
 * channels.readMessageContents in a supergroup or channel. It goes past Ghost mode's gate. The copy
 * on this phone stays, since Keep view-once and timed media keeps it, and the row goes away once
 * the mark is sent.
 *
 * <p>Offered on view-once or timed media someone else sent you, outside secret chats, which mark
 * media opened through their own encrypted service message.
 *
 * <p>Mark kept media opened with your read receipts, a switch under Keep view-once and timed media
 * that waits for it, sends the mark when such media opens, unless Ghost mode keeps reads back there,
 * and has this row send the message's read receipt too while Ghost mode keeps it back (#82).
 */
public final class OpenedMark {
    private OpenedMark() {}

    static final String FAMILY = FamilyNames.KEEP_DELETED_MESSAGES;

    /** What this asks of Telegram, so the tests can stand in for it. */
    interface Telegram {
        /** Whether someone else sent the message and it's view-once or self-destructing media. */
        boolean receivedTimedMedia(Object message);

        /** The opened mark for message [id] of [dialog], the way Telegram sends it, or null when it can't place the chat. */
        @Nullable
        Object request(int account, long dialog, int id) throws ReflectiveOperationException;

        /** Sends [request] on [account]'s connection, for a build without Ghost mode. False when it can't. */
        boolean send(int account, Object request);

        /** The message's account, chat and ID, read off the message itself. */
        long[] place(Object message) throws ReflectiveOperationException;
    }

    static volatile Telegram telegram = new Bridge();

    /** The messages marked opened since Telegram started, as account, chat and ID. */
    private static final Set<String> SENT = new HashSet<>();

    /** Whether the menu offers Mark as opened on [message]. */
    static boolean offered(Object message) {
        try {
            if (!KeepTimedMedia.on()) return false;
            int id = MessageMenu.id(message);
            long dialog = MessageMenu.dialog(message);
            if (id <= 0 || dialog == 0 || MessageMenu.secret(dialog)) return false;
            if (!telegram.receivedTimedMedia(message)) return false;
            return !sent(key(MessageMenu.account(message), dialog, id));
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "mark as opened menu item", failure);
            return false;
        }
    }

    /** Sends the opened mark for [message] and says how it went. */
    static void mark(Context context, Object message) {
        boolean sent = false;
        try {
            int account = MessageMenu.account(message);
            long dialog = MessageMenu.dialog(message);
            int id = MessageMenu.id(message);
            Object request = telegram.request(account, dialog, id);
            sent = request != null && (GhostMode.sendOwn(account, request) || telegram.send(account, request));
            if (sent) {
                synchronized (SENT) {
                    SENT.add(key(account, dialog, id));
                }
                HookStatus.counted(FAMILY, "media marked opened from the message menu");
                if (withReads()) sendRead(account, dialog, id, MessageMenu.date(message));
            }
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "mark as opened", failure);
        }
        MessageMenu.feedback(context, sent ? L10n.t(context, "Marked as opened.")
                : L10n.t(context, "Couldn't complete that action. Try again."));
    }

    /**
     * Mark kept media opened with your read receipts (#82): the message's read receipt goes with its
     * opened mark when Ghost mode keeps that chat's reads back. Elsewhere it went out when the chat
     * was read.
     */
    private static void sendRead(int account, long dialog, int id, int date) {
        try {
            Object read = ReadReceipt.telegram.request(account, dialog, id, date);
            if (read == null || !GhostMode.keepsBack(read)) return;
            if (GhostMode.sendOwn(account, read)) HookStatus.counted(FAMILY, "read receipts sent with an opened mark");
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "read receipt with an opened mark", failure);
        }
    }

    /**
     * Called when kept view-once or timed media opens, where Keep view-once and timed media held its
     * timer back. With Mark kept media opened with your read receipts on, the opened mark goes out
     * the way Telegram sends it, once per message, unless Ghost mode keeps reads back there (#82).
     * The copy on this phone stays either way.
     */
    static void opened(Object message) {
        try {
            if (!withReads()) return;
            long[] place = telegram.place(message);
            int account = (int) place[0];
            long dialog = place[1];
            int id = (int) place[2];
            if (id <= 0 || dialog == 0) return;
            String key = key(account, dialog, id);
            if (sent(key)) return;
            Object request = telegram.request(account, dialog, id);
            if (request == null) return;
            if (GhostMode.keepsBack(request)) {
                HookStatus.counted(FAMILY, "opened marks kept back with read receipts");
                return;
            }
            if (!telegram.send(account, request)) return;
            synchronized (SENT) {
                SENT.add(key);
            }
            HookStatus.counted(FAMILY, "media marked opened with read receipts");
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "opened mark with read receipts", failure);
        }
    }

    /** Whether Mark kept media opened with your read receipts is on and HushTelegram isn't paused. */
    static boolean withReads() {
        try {
            return Utils.settingsReady() && Settings.KEEP_TIMED_OPENED.get();
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "opened with read receipts switch", failure);
            return false;
        }
    }

    private static String key(int account, long dialog, int id) {
        return account + ":" + dialog + ":" + id;
    }

    private static boolean sent(String key) {
        synchronized (SENT) {
            return SENT.contains(key);
        }
    }

    /** Forgets what was sent, for a test. */
    static void forgetSent() {
        synchronized (SENT) {
            SENT.clear();
        }
    }

    /** Telegram's own classes, reached by reflection: tgnet keeps its names, MessagesController's go through HostNames. */
    private static final class Bridge implements Telegram {
        @Override public boolean receivedTimedMedia(Object message) {
            return KeepTimedMedia.telegram.receivedTimedMedia(message);
        }

        @Override public Object request(int account, long dialog, int id) throws ReflectiveOperationException {
            Object controller = ReadReceipt.Bridge.controller(account);
            ClassLoader loader = controller.getClass().getClassLoader();
            Object request;
            if (dialog < 0) {
                Object chat = ReadReceipt.Bridge.chat(controller, dialog);
                if (chat == null) return null;
                if (ReadReceipt.Bridge.channel(chat)) {
                    Object input = HostNames.method(controller.getClass(), "getInputChannel", long.class).invoke(controller, -dialog);
                    if (input == null) return null;
                    request = Class.forName("org.telegram.tgnet.TLRPC$TL_channels_readMessageContents", true, loader).getConstructor().newInstance();
                    HostNames.field(request.getClass(), "channel").set(request, input);
                } else {
                    request = Class.forName("org.telegram.tgnet.TLRPC$TL_messages_readMessageContents", true, loader).getConstructor().newInstance();
                }
            } else {
                request = Class.forName("org.telegram.tgnet.TLRPC$TL_messages_readMessageContents", true, loader).getConstructor().newInstance();
            }
            @SuppressWarnings("unchecked")
            List<Object> ids = (List<Object>) HostNames.field(request.getClass(), "id").get(request);
            if (ids == null) return null;
            ids.add(id);
            return request;
        }

        /** {@code currentAccount}, {@code getDialogId()} and {@code getId()} of the MessageObject. */
        @Override public long[] place(Object message) throws ReflectiveOperationException {
            Class<?> type = message.getClass();
            return new long[] {
                HostNames.field(type, "currentAccount").getInt(message),
                ((Number) HostNames.method(type, "getDialogId").invoke(message)).longValue(),
                ((Number) HostNames.method(type, "getId").invoke(message)).longValue(),
            };
        }

        /** {@code ConnectionsManager.getInstance(account).sendRequest(request, callback)}, the answer left to Telegram's updates. */
        @Override public boolean send(int account, Object request) {
            try {
                ClassLoader loader = request.getClass().getClassLoader();
                Class<?> connections = Class.forName("org.telegram.tgnet.ConnectionsManager", true, loader);
                Class<?> object = Class.forName("org.telegram.tgnet.TLObject", true, loader);
                Class<?> delegate = Class.forName("org.telegram.tgnet.RequestDelegate", true, loader);
                Object callback = Proxy.newProxyInstance(delegate.getClassLoader(), new Class<?>[]{delegate}, (proxy, method, args) -> {
                    if (method.getDeclaringClass() != Object.class) return null;
                    switch (method.getName()) {
                        case "equals": return proxy == args[0];
                        case "hashCode": return System.identityHashCode(proxy);
                        default: return "HushTelegram opened mark";
                    }
                });
                Object manager = connections.getMethod("getInstance", int.class).invoke(null, account);
                connections.getMethod("sendRequest", object, delegate).invoke(manager, request, callback);
                return true;
            } catch (ReflectiveOperationException | RuntimeException unfit) {
                HookStatus.threw(FAMILY, "opened mark send", unfit);
                return false;
            }
        }
    }
}
