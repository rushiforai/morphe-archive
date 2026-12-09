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
 * More recent stickers in the sticker panel (#141). Telegram's servers keep a list of the stickers
 * you've sent lately, up to a limit of their own from the app config (stickers_recent_limit), and
 * the phone keeps the same list, but the panel's Recent section cuts it to the first 20. With a
 * bigger number picked, the panel shows that many.
 *
 * <p>Where the server's limit is smaller than the pick, the phone keeps the pick's worth anyway, in
 * both places Telegram trims its copy: as a sticker is sent, and as a list is saved. The ones past
 * the server's limit stay on this phone only, since the server trims its own list and a refresh
 * from it replaces the phone's. Nothing is faked to the server.
 *
 * <p>Only the recent stickers list changes. Favorites, masks, greeting stickers, saved GIFs and
 * recent emoji keep Telegram's limits, and so does Plus Messenger's own unlimited setting, whose
 * path skips the hook.
 */
public final class RecentStickers {
    private RecentStickers() {}

    /** How many recent stickers Telegram's panel shows. */
    public static final int TELEGRAM = 20;
    /** The numbers a person can pick: Telegram's, then more. */
    public static final int[] CHOICES = {TELEGRAM, 50, 100, 200};

    /** MediaDataController's recent stickers list (TYPE_IMAGE), the one the panel's Recent section shows. */
    static final int STICKERS = 0;
    static final String SHOWN = "more recent stickers shown";
    static final String KEPT = "more recent stickers kept";

    /** The list getRecentStickers was asked for on this thread, until it cuts that list. */
    private static final ThreadLocal<int[]> KIND = new ThreadLocal<int[]>() {
        @Override protected int[] initialValue() {
            return new int[] {-1};
        }
    };

    /**
     * Called as getRecentStickers starts, with the list it was asked for. R8 reuses that register
     * before the cut, so the list is carried here.
     */
    public static void kind(int type) {
        KIND.get()[0] = type;
    }

    /**
     * Replaces the 20 getRecentStickers cuts a list to.
     *
     * @param count Telegram's 20
     * @return that, or the picked number for the recent stickers list
     */
    public static int shown(int count) {
        int[] kind = KIND.get();
        int type = kind[0];
        kind[0] = -1;
        return type == STICKERS ? raised(count, SHOWN) : count;
    }

    /**
     * Replaces the server's limit where the phone trims its copy of a recent list.
     *
     * @param type the list: recent stickers, masks or another kind
     * @param limit the server's stickers_recent_limit
     * @return that, or the picked number when it's bigger, for the recent stickers list
     */
    public static int kept(int type, int limit) {
        return type == STICKERS ? raised(limit, KEPT) : limit;
    }

    /** [stock], or the picked number when that's bigger. */
    private static int raised(int stock, String what) {
        HookStatus.invoked(FamilyNames.CHANGE_STICKER_SIZE);
        int picked = picked();
        if (picked <= stock) return stock;
        HookStatus.counted(FamilyNames.CHANGE_STICKER_SIZE, what);
        return picked;
    }

    /** A saved number that isn't one of {@link #CHOICES}, from an old or hand-edited store, reads as Telegram's. */
    public static int choice(int saved) {
        for (int choice : CHOICES) if (choice == saved) return saved;
        return TELEGRAM;
    }

    /** The picked number, or Telegram's while paused, before settings load or when they can't be read. */
    static int picked() {
        try {
            return Utils.settingsReady() ? choice(Settings.RECENT_STICKERS.get()) : TELEGRAM;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.CHANGE_STICKER_SIZE, "recent stickers", failure);
            return TELEGRAM;
        }
    }
}
