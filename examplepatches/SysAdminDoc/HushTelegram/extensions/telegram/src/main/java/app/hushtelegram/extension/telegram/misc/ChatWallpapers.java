/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;

/**
 * Chats keep your own wallpaper when somebody else picked another one for them. Telegram asks one
 * method which wallpaper a chat has: the person's profile for a private chat, or the group's or
 * channel's own page. With {@link Settings#IGNORE_CHAT_WALLPAPERS} on, that method answers none for a
 * wallpaper the other person chose and for one an admin set, so the chat draws the wallpaper picked in
 * Telegram's settings. A wallpaper you set for a private chat yourself still shows.
 *
 * <p>Nothing changes on the server, and the notice in the chat that a wallpaper was set stays.
 */
public final class ChatWallpapers {
    private ChatWallpapers() {}

    static final String IGNORED = "chat wallpapers ignored";

    /** Telegram's mark on a profile whose wallpaper the other person picked for both of you. */
    private static final String THEIRS = "wallpaper_overridden";

    /**
     * Called as Telegram answers a private chat's wallpaper from the person's profile.
     *
     * @return the wallpaper, or null when the other person picked it
     */
    public static Object person(Object profile, Object wallpaper) {
        if (wallpaper == null || !on()) return wallpaper;
        try {
            if (!HostNames.field(profile.getClass(), THEIRS).getBoolean(profile)) return wallpaper;
            HookStatus.counted(FamilyNames.AMOLED_BLACK, IGNORED);
            return null;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.AMOLED_BLACK, "chat wallpaper", failure);
            return wallpaper;
        }
    }

    /** Called as Telegram answers a group's or channel's wallpaper, which only an admin sets. */
    public static Object group(Object wallpaper) {
        if (wallpaper == null || !on()) return wallpaper;
        HookStatus.counted(FamilyNames.AMOLED_BLACK, IGNORED);
        return null;
    }

    /**
     * Called with the copy Telegram saved of a chat's last wallpaper, which it shows until the profile
     * or page has loaded. The copy doesn't say who picked it, so with the switch on there is none, and
     * a wallpaper of your own comes in once the profile is there.
     */
    public static String saved(String copy) {
        return copy == null || !on() ? copy : null;
    }

    /** Whether the switch is on and HushTelegram isn't paused. */
    static boolean on() {
        HookStatus.invoked(FamilyNames.AMOLED_BLACK);
        try {
            return Utils.settingsReady() && Settings.IGNORE_CHAT_WALLPAPERS.get();
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.AMOLED_BLACK, "chat wallpaper switch", failure);
            return false;
        }
    }
}
