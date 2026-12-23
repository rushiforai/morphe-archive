/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.content.SharedPreferences;

import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;

/**
 * Everything you send goes out the way Telegram's own Send without sound sends it. Telegram keeps a
 * "silent_" flag per chat and reads it as each message, forward and game is made, so with
 * {@link Settings#SEND_SILENTLY} on the read answers yes.
 *
 * <p>The answer has to come at the read. In a private chat or a group Telegram writes the flag again
 * on every typed message, to whether that one message was sent with a sound, so a saved flag lasts
 * one message. A broadcast channel is different: its flag is the bell in the message box, which only
 * a tap changes. There a flag that was ever saved keeps its say, and the switch decides only for a
 * channel whose bell was never touched.
 */
public final class SilentSend {
    private SilentSend() {}

    /** What Telegram puts in front of the chat's ID to name its flag. */
    private static final String KEY = "silent_";
    static final String QUIET = "sent without a sound";
    static final String BELL = "channel bell kept";

    /** Whether a chat, by its positive ID, is a broadcast channel. A chat the phone can't place isn't. */
    interface Channels {
        boolean broadcast(long chatId) throws ReflectiveOperationException;
    }

    /** Telegram's own loaded chats. */
    static final Channels TELEGRAM = chatId -> Boolean.TRUE.equals(Accounts.broadcast(SilentSend.class.getClassLoader(), chatId));

    /** Replaced in tests. */
    static Channels channels = TELEGRAM;

    /**
     * Called in place of Telegram's read of the flag as a message is made, with the same arguments.
     *
     * @param fallback Telegram's own answer for a chat with no flag, 0 for no
     */
    public static boolean send(SharedPreferences flags, String key, int fallback) {
        boolean stock = flags.getBoolean(key, fallback != 0);
        return stock || quiet(flags, key);
    }

    /** {@link #send} for a read Telegram's build makes through a helper that joins the key itself. */
    public static boolean joined(String prefix, long peer, SharedPreferences flags, int fallback) {
        return send(flags, prefix + peer, fallback);
    }

    /**
     * Called in place of the message box's read of the flag, which draws the bell. Only a channel
     * shows one, so only a channel's answer changes.
     */
    public static boolean bell(SharedPreferences flags, String key, int fallback) {
        boolean stock = flags.getBoolean(key, fallback != 0);
        if (stock || !on()) return stock;
        try {
            return channel(key) && !flags.contains(key);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.ASK_BEFORE_STICKER, "silent bell", failure);
            return false;
        }
    }

    /** Whether the switch makes a message silent that Telegram would send with a sound. */
    private static boolean quiet(SharedPreferences flags, String key) {
        if (!on()) return false;
        try {
            if (channel(key) && flags.contains(key)) {
                HookStatus.counted(FamilyNames.ASK_BEFORE_STICKER, BELL);
                return false;
            }
            HookStatus.counted(FamilyNames.ASK_BEFORE_STICKER, QUIET);
            return true;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.ASK_BEFORE_STICKER, "silent send", failure);
            return false;
        }
    }

    /** Whether a flag's key names a broadcast channel. Chats have negative IDs, people and secret chats don't. */
    private static boolean channel(String key) throws ReflectiveOperationException {
        if (key == null || !key.startsWith(KEY)) return false;
        long peer = Long.parseLong(key.substring(KEY.length()));
        return peer < 0 && channels.broadcast(-peer);
    }

    /** Whether the switch is on and HushTelegram isn't paused. */
    static boolean on() {
        HookStatus.invoked(FamilyNames.ASK_BEFORE_STICKER);
        try {
            return Utils.settingsReady() && Settings.SEND_SILENTLY.get();
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.ASK_BEFORE_STICKER, "silent switch", failure);
            return false;
        }
    }
}
