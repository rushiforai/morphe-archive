/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.content.Context;
import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.Settings;
import java.lang.reflect.Proxy;
import java.util.ArrayList;

/**
 * Remind me in a message's menu: the message comes back in Saved Messages at the time you pick. The
 * time is asked for with the picker Telegram's own Set reminder uses, and what's sent is a forward
 * scheduled to your own chat, the same request that button makes for a date in a message, so the
 * reminder sits with Telegram's scheduled messages and is changed or deleted there. In a group or
 * channel that doesn't allow saving, only a link to the message goes, never its words or its file.
 * A secret chat has neither, so the item stays out.
 */
public final class Reminder {
    private Reminder() {}

    static final int NOTHING = 0, FORWARD = 1, LINK = 2;

    static boolean on() {
        return MessageMenu.on(Settings.MESSAGE_MENU_REMIND) && PatchFamily.Capability.REMIND_ME.installed();
    }

    /**
     * What a reminder about the message can hold.
     *
     * @param forwardable whether Telegram offered its own Forward for it
     */
    static int kind(Object chat, Object message, boolean forwardable) {
        long dialog = MessageMenu.dialog(message);
        if (dialog == 0 || MessageMenu.id(message) <= 0 || MessageMenu.secret(dialog)) return NOTHING;
        int account = MessageMenu.account(message);
        if (MessageMenu.selfId(account) == 0) return NOTHING;
        if (MessageMenu.restricted(message)) return dialog < 0 && channel(account, dialog) ? LINK : NOTHING;
        return forwardable && MessageMenu.quickable(chat, message) ? FORWARD : NOTHING;
    }

    static boolean offered(Object chat, Object message, boolean forwardable) {
        return on() && kind(chat, message, forwardable) != NOTHING;
    }

    /** A link to a message that opens for anyone who is in its group or channel. */
    static String link(long dialog, int id) {
        return "https://t.me/c/" + -dialog + "/" + id;
    }

    /** Runs the menu item: Telegram's picker once the menu has closed, then the reminder. */
    static void choose(Context context, Object chat, Object message) {
        // Read again here, since a chat can stop allowing saving while its menu is open.
        int kind = kind(chat, message, true);
        if (kind == NOTHING) {
            failed(context);
            return;
        }
        ArrayList<Object> batch = MessageMenu.batch(chat, message);
        int account = MessageMenu.account(message);
        long self = MessageMenu.selfId(account);
        String link = kind == LINK ? link(MessageMenu.dialog(message), MessageMenu.id(message)) : null;
        Utils.runOnMainThread(() -> {
            if (!on()) return;
            try {
                if (!pick(context, self, picked(pickerAnswer(), date -> set(context, account, self, batch, link, date)))) {
                    throw new IllegalStateException("Telegram's time picker didn't open");
                }
                HookStatus.counted(FamilyNames.MESSAGE_MENU_REPEAT, "reminder time asked for");
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, "reminder time picker", failure);
                failed(context);
            }
        });
    }

    interface Picked {
        void at(int date);
    }

    /**
     * Telegram's own answer to its picker. It gives the date and how often to repeat in one call, both
     * whole seconds, and a date is always the larger of them.
     */
    static Object picked(Class<?> answer, Picked then) {
        if (answer == null) throw new IllegalStateException("Telegram's time picker isn't in this build");
        return Proxy.newProxyInstance(answer.getClassLoader(), new Class<?>[]{answer}, (proxy, method, args) -> {
            if (method.getDeclaringClass() == Object.class) {
                switch (method.getName()) {
                    case "equals": return proxy == args[0];
                    case "hashCode": return System.identityHashCode(proxy);
                    default: return "HushTelegram reminder";
                }
            }
            int date = 0;
            if (args != null) {
                for (Object arg : args) if (arg instanceof Integer) date = Math.max(date, (Integer) arg);
            }
            then.at(date);
            return null;
        });
    }

    /** Hands Telegram the scheduled message. A date that has passed would go out at once, so it's turned down. */
    static void set(Context context, int account, long self, ArrayList<Object> batch, String link, int date) {
        if (!on()) return;
        try {
            boolean sent = date > System.currentTimeMillis() / 1000
                    && (link != null ? linkAt(account, self, link, date) : forwardAt(account, batch, self, date) == 0);
            if (!sent) {
                failed(context);
                return;
            }
            MessageMenu.feedback(context, L10n.t(context, "Reminder set in Saved Messages"));
            HookStatus.counted(FamilyNames.MESSAGE_MENU_REPEAT, link != null ? "reminder set with a link" : "reminder set");
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, "reminder", failure);
            failed(context);
        }
    }

    private static void failed(Context context) {
        MessageMenu.feedback(context, L10n.t(context, "Couldn't set the reminder. Try again."));
    }

    /** The icon beside Remind me. Replaced when patching. */
    public static int icon() { return 0; }

    /** Whether the chat is a channel or a supergroup, the two whose messages have links. Replaced when patching. */
    public static boolean channel(int account, long dialog) { return false; }

    /** The interface Telegram's time picker answers. Null on a build that isn't patched. Replaced when patching. */
    public static Class<?> pickerAnswer() { return null; }

    /** Opens the time picker Telegram's Set reminder uses, for your own chat. Replaced when patching. */
    public static boolean pick(Context context, long self, Object answer) { return false; }

    /** Telegram's own forward of the messages to your own chat at the date, senders and captions kept. 0 for sent. Replaced when patching. */
    public static int forwardAt(int account, ArrayList<Object> messages, long self, int date) { return 1; }

    /** Telegram's own text send to your own chat at the date. Replaced when patching. */
    public static boolean linkAt(int account, long self, String text, int date) { return false; }
}
