/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.content.Context;

import androidx.annotation.Nullable;

import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.Settings;

/**
 * Reload this message in a message's menu: asks the server for the message again, or for its whole
 * album, and hands what comes back to Telegram as the edit it would have heard about on its own. So
 * a missed edit, a view count or reactions show in the open chat and are what's stored, and Keep edit
 * history keeps the old text as it does for any edit. Asking for a message doesn't mark it read, and
 * an edit keeps its read state. One the server no longer has is left as it is, with a note.
 */
public final class MessageReload {
    private MessageReload() {}

    private static final String EMPTY = "TL_messageEmpty";

    /** What the server's answer came to. */
    enum Outcome { RELOADED, GONE, FAILED }

    /** Whether the menu offers it: a message the server knows by this number, so not in a secret chat, scheduled, still sending or being edited. */
    static boolean offered(Object message) {
        if (message == null || !MessageMenu.on(Settings.MESSAGE_MENU_RELOAD) || !PatchFamily.Capability.RELOAD_MESSAGE.installed()) return false;
        try {
            return known(MessageMenu.id(message), MessageMenu.dialog(message)) && !apart(message);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, "reload message item", failure);
            return false;
        }
    }

    private static boolean known(int id, long dialog) {
        return id > 0 && dialog != 0 && !MessageMenu.secret(dialog);
    }

    /** Asks for the message and, when it's in an album, the rest of it. The answer shows as a toast. */
    static void reload(Context context, Object chat, Object message) {
        try {
            ArrayList<Integer> ids = new ArrayList<>();
            long channel = channel(message);
            for (Object each : MessageMenu.batch(chat, message)) {
                if (known(MessageMenu.id(each), MessageMenu.dialog(each)) && !apart(each) && channel(each) == channel) ids.add(MessageMenu.id(each));
            }
            int account = MessageMenu.account(message);
            Object request = ids.isEmpty() ? null : request(account, channel, ids);
            if (request == null || !sendRequest(account, request, callback(requestDelegate(), context, account, channel, ids))) {
                told(context, Outcome.FAILED);
                return;
            }
            HookStatus.counted(FamilyNames.MESSAGE_MENU_REPEAT, "message reload asked for");
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, "reload message", failure);
            told(context, Outcome.FAILED);
        }
    }

    /** Telegram's request callback. Telegram runs it on the thread its updates are handled on, which is where the edit goes in. */
    static Object callback(Class<?> delegate, Context context, int account, long channel, List<Integer> ids) {
        if (delegate == null) throw new IllegalStateException("Telegram's request callback isn't patched in");
        return Proxy.newProxyInstance(delegate.getClassLoader(), new Class<?>[] {delegate}, (proxy, method, args) -> {
            if (method.getDeclaringClass() == Object.class) {
                switch (method.getName()) {
                    case "equals": return proxy == args[0];
                    case "hashCode": return System.identityHashCode(proxy);
                    default: return "HushTelegram message reload";
                }
            }
            Object response = args != null && args.length > 0 ? args[0] : null;
            Object error = args != null && args.length > 1 ? args[1] : null;
            Outcome outcome = Outcome.FAILED;
            try {
                if (error == null && response != null) {
                    outcome = answered(response, ids, (fresh, users, chats) -> edited(account, channel != 0, fresh, users, chats));
                }
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, "reloaded message", failure);
            }
            told(context, outcome);
            return null;
        });
    }

    /** Hands fresh TLRPC.Messages to Telegram as edits, with the people and chats they name. */
    interface Edits {
        boolean put(ArrayList<Object> fresh, ArrayList<Object> users, ArrayList<Object> chats);
    }

    /**
     * Puts the messages in a messages.Messages the server still has through [edits]. An id it left out,
     * or sent back as an empty message, is gone: nothing about it goes to Telegram, which would take
     * the message out of the chat.
     */
    static Outcome answered(Object response, List<Integer> ids, Edits edits) throws ReflectiveOperationException {
        ArrayList<Object> fresh = new ArrayList<>();
        for (Object each : list(response, "messages")) {
            if (each == null || each.getClass().getSimpleName().startsWith(EMPTY)) continue;
            if (ids.contains(each.getClass().getField("id").getInt(each))) fresh.add(each);
        }
        if (!fresh.isEmpty() && !edits.put(fresh, list(response, "users"), list(response, "chats"))) return Outcome.FAILED;
        return fresh.size() < ids.size() ? Outcome.GONE : Outcome.RELOADED;
    }

    @SuppressWarnings("unchecked")
    private static ArrayList<Object> list(Object response, String name) throws ReflectiveOperationException {
        Field field = response.getClass().getField(name);
        Object value = field.get(response);
        return value == null ? new ArrayList<>() : (ArrayList<Object>) value;
    }

    private static void told(@Nullable Context context, Outcome outcome) {
        if (context == null) return;
        MessageMenu.feedback(context, outcome == Outcome.RELOADED ? L10n.t(context, "Message reloaded")
                : outcome == Outcome.GONE ? L10n.t(context, "This message isn't on the server anymore")
                : L10n.t(context, "Couldn't complete that action. Try again."));
        if (outcome != Outcome.FAILED) {
            HookStatus.counted(FamilyNames.MESSAGE_MENU_REPEAT, outcome == Outcome.GONE ? "reloaded message was gone" : "message reloaded");
        }
    }

    /**
     * Whether the message's number isn't the server's for this chat, or it's changing: scheduled, a
     * quick reply, one only a bot shows you, still sending or being edited. Replaced when patching.
     */
    public static boolean apart(Object message) { return true; }

    /** The channel or supergroup the message is in, 0 when it's in neither. Replaced when patching. */
    public static long channel(Object message) { return 0L; }

    /** channels.getMessages for [channel], messages.getMessages when it's 0. Replaced when patching. */
    public static Object request(int account, long channel, ArrayList<Integer> ids) { return null; }

    /** Telegram's request callback type. Replaced when patching. */
    public static Class<?> requestDelegate() { return null; }

    /** Sends the request through Telegram's connection. Replaced when patching. */
    public static boolean sendRequest(int account, Object request, Object callback) { return false; }

    /** Wraps each fresh message in Telegram's edit update and has Telegram handle them. Replaced when patching. */
    public static boolean edited(int account, boolean channel, ArrayList<Object> fresh, ArrayList<Object> users, ArrayList<Object> chats) { return false; }

    /** The menu item's icon. Replaced when patching. */
    public static int icon() { return 0; }
}
