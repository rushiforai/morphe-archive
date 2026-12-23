/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.app.Dialog;
import android.content.Context;

import androidx.annotation.Nullable;

import java.lang.reflect.Proxy;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.Settings;

/**
 * Jump to first message in a chat's menu at the top. Telegram's own calendar can only be scrolled
 * back to the day a chat began, month by month, and this takes the step a tap on that day takes: the
 * chat's own jump to a date, with the earliest day the calendar knows. Telegram then asks for the
 * messages from there on, in this chat or topic, and stops at the oldest one the server hands out,
 * which is as far back as a new member of a group with a hidden history can see. Loading shows
 * Telegram's own spinner, and the button at the bottom leads back to the newest message as always.
 *
 * <p>A group that became a supergroup keeps its older half under another ID, which the jump to a date
 * doesn't look at. There the oldest message is asked for first, with the request Telegram sends for a
 * date, and the chat scrolls to it the way it scrolls to a search result in that half.
 *
 * <p>The item rides on My messages' hooks, and the switch is its own. Off by default.
 */
public final class FirstMessage {
    private FirstMessage() {
    }

    /** The item's number, which Telegram's own menu may never use, after the other menu items'. It fits the byte Telegram 13.4 keeps it in. */
    static final int ITEM = -94;

    /** August 1, 2013, the earliest day Telegram's own calendar offers, two weeks before Telegram came out. In seconds. */
    static final int EARLIEST = 1375315200;

    /** How often, and how long apart in ms, a chat still loading its first messages is looked at again. */
    static final int LOAD_TRIES = 40, LOAD_WAIT = 250;

    /** The chats that already have the item, so a later update doesn't add a second one. */
    private static final Set<Object> ADDED = Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));

    static boolean active() {
        HookStatus.invoked(FamilyNames.MY_MESSAGES);
        try {
            return Utils.settingsReady() && Settings.FIRST_MESSAGE.get() && PatchFamily.Capability.FIRST_MESSAGE.installed();
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.MY_MESSAGES, "first message switch", failure);
            return false;
        }
    }

    /** Asked from My messages' hook whenever the chat updates its own Translate item. */
    static void headerMenu(Object chat) {
        try {
            if (chat == null || ADDED.contains(chat) || !active() || !MyMessages.hasHeader(chat)) return;
            long dialog = MyMessages.dialog(chat);
            // A secret chat is only on this phone, and Telegram's jump to a date leaves it out.
            if (dialog == 0 || secret(dialog)) return;
            MyMessages.addHeaderItem(chat, ITEM, icon(), L10n.t("Jump to first message"));
            ADDED.add(chat);
            HookStatus.counted(FamilyNames.MY_MESSAGES, "first message item added");
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.MY_MESSAGES, "first message item", failure);
        }
    }

    /**
     * Asked from My messages' hook when an item of the chat's menu at the top is chosen.
     *
     * @return true when the choice was ours, so Telegram's own handling is skipped
     */
    static boolean headerClick(Object delegate, int id) {
        if (id != ITEM) return false;
        try {
            // An item left in an open menu after the switch went off is still ours, and does nothing.
            if (active()) go(MyMessages.chatOf(delegate), LOAD_TRIES);
        } catch (Throwable failure) {
            failed(failure);
        }
        return true;
    }

    /** Goes to the first message once the chat has any to start from. Until then it shows Telegram's own loading rows. */
    private static void go(@Nullable Object chat, int tries) {
        if (chat == null || !open(chat)) return;
        if (!loaded(chat)) {
            if (tries > 0) {
                Utils.runOnMainThreadDelayed(() -> {
                    try {
                        go(chat, tries - 1);
                    } catch (Throwable failure) {
                        failed(failure);
                    }
                }, LOAD_WAIT);
            }
            return;
        }
        long older = olderHalf(chat);
        if (older == 0 || !ask(chat, older)) jump(chat, EARLIEST);
        HookStatus.counted(FamilyNames.MY_MESSAGES, "first message opened");
    }

    /**
     * Asks the server for the oldest message of the half [older] and scrolls to it, or takes the plain
     * jump when it has none to give: someone who joined after the change was never in that half.
     *
     * @return false when nothing was asked
     */
    private static boolean ask(Object chat, long older) {
        int account = account(chat);
        Object request = request(account, older, EARLIEST);
        Class<?> delegate = requestDelegate();
        if (request == null || delegate == null) return false;
        AtomicBoolean canceled = new AtomicBoolean();
        Dialog spinner = spinner(chat);
        if (spinner != null) spinner.setOnCancelListener(dialog -> canceled.set(true));
        boolean sent = false;
        try {
            sent = sendRequest(account, request, callback(delegate, oldest -> Utils.runOnMainThread(() -> {
                try {
                    if (spinner != null) spinner.dismiss();
                    if (canceled.get() || !open(chat)) return;
                    if (oldest > 0) show(chat, oldest);
                    else jump(chat, EARLIEST);
                } catch (Throwable failure) {
                    failed(failure);
                }
            })));
        } finally {
            if (!sent && spinner != null) spinner.dismiss();
        }
        return sent;
    }

    /** What an answer comes to: the oldest message's number, or 0. */
    interface Oldest {
        void found(int id);
    }

    /** Telegram's request callback, which it runs away from the main thread. */
    static Object callback(Class<?> delegate, Oldest oldest) {
        return Proxy.newProxyInstance(delegate.getClassLoader(), new Class<?>[] {delegate}, (proxy, method, args) -> {
            if (method.getDeclaringClass() == Object.class) {
                switch (method.getName()) {
                    case "equals": return proxy == args[0];
                    case "hashCode": return System.identityHashCode(proxy);
                    default: return "HushTelegram first message";
                }
            }
            int id = 0;
            try {
                if (args != null && args.length > 0 && args[0] != null) id = oldest(args[0]);
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.MY_MESSAGES, "first message answer", failure);
            }
            oldest.found(id);
            return null;
        });
    }

    /** The lowest message number in a messages.Messages, or 0 when it holds no message. */
    static int oldest(Object response) throws ReflectiveOperationException {
        int oldest = 0;
        Object messages = response.getClass().getField("messages").get(response);
        if (!(messages instanceof List)) return 0;
        for (Object each : (List<?>) messages) {
            if (each == null || each.getClass().getSimpleName().startsWith("TL_messageEmpty")) continue;
            int id = each.getClass().getField("id").getInt(each);
            if (id > 0 && (oldest == 0 || id < oldest)) oldest = id;
        }
        return oldest;
    }

    /** Whether a dialog ID is a secret chat's: Telegram sets the second highest bit of those and never the highest. */
    static boolean secret(long dialog) {
        return dialog > 0 && (dialog & 0x4000000000000000L) != 0;
    }

    private static void failed(Throwable failure) {
        HookStatus.threw(FamilyNames.MY_MESSAGES, "first message choice", failure);
        Utils.showToastShort(L10n.t("Couldn't go to the first message."));
    }

    /** Telegram's arrow up, or none where it has none. */
    static int icon() {
        Context context = Utils.getContext();
        return context == null ? 0 : context.getResources().getIdentifier("msg_go_up", "drawable", context.getPackageName());
    }

    static void resetForTests() {
        ADDED.clear();
    }

    // Stubs. The patch writes their bodies.

    /** Whether the chat is still a screen of an activity, and not one that was closed. */
    public static boolean open(Object chat) { return false; }

    /** Whether the chat has any message yet. */
    public static boolean loaded(Object chat) { return false; }

    /** The dialog ID of the group this supergroup was before, as Telegram has it, or 0. */
    public static long olderHalf(Object chat) { return 0L; }

    /** The account the chat is in. */
    public static int account(Object chat) { return 0; }

    /** The chat's own jump to a date, which its calendar and the date above the messages call. */
    public static void jump(Object chat, int date) {}

    /** The chat's own scroll to a message, one in its older half. */
    public static void show(Object chat, int id) {}

    /** messages.getHistory for the first messages of a dialog from [date] on, asked the way Telegram's jump to a date asks. */
    @Nullable
    public static Object request(int account, long dialog, int date) { return null; }

    /** Telegram's request callback type. */
    @Nullable
    public static Class<?> requestDelegate() { return null; }

    /** Sends the request through Telegram's connection. */
    public static boolean sendRequest(int account, Object request, Object callback) { return false; }

    /** The spinner Telegram's jump to a date shows, set to come up when the wait passes a second. */
    @Nullable
    public static Dialog spinner(Object chat) { return null; }
}
