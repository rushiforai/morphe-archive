/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * How far a double tap at either side of a playing video skips (#160).
 *
 * <p>Telegram skips 10 seconds in the full screen viewer and in its floating picture in picture
 * player, and its skip hint counts up in the same 10 seconds. Both players load that 10 seconds as
 * a number: the viewer once for its skip and its hint and once more to decide whether a forward
 * skip still fits before the end, the floating player once each way and once for its hint. A skip
 * back from under a second in is dropped, which both read as 9 seconds below zero. The patch hands
 * each of those numbers to this class, which answers with the chosen length, or with Telegram's own
 * number when 10 seconds is picked, HushTelegram is paused or the number isn't the one it expects.
 */
public final class VideoSeek {
    private VideoSeek() {}

    /** Telegram's own skip, in seconds, and the length every hook leaves alone. */
    public static final int STOCK = 10;
    /** The lengths a person can pick, in seconds. */
    public static final List<Integer> CHOICES = Collections.unmodifiableList(Arrays.asList(3, 5, 10, 30));

    /** The 10 seconds Telegram loads for a skip and its hint, in milliseconds. */
    static final long STOCK_MILLIS = 10_000L;
    /** The floating player's skip, 10 seconds one way or the other, as the int it loads. */
    static final int STOCK_STEP = 10_000;
    /** A skip back that lands further below zero than this is dropped: under a second in. */
    static final long STOCK_FLOOR = -9_000L;

    /**
     * Injected where either player loads the 10 seconds of a skip, its hint, or the room a forward
     * skip needs before the end.
     *
     * @param stock what Telegram loaded
     * @return the chosen length in milliseconds, or {@code stock}
     */
    public static long seekMillis(long stock) {
        HookStatus.invoked(FamilyNames.KEEP_VIDEOS_MUTED);
        if (stock != STOCK_MILLIS) return stock;
        int seconds = seconds();
        return seconds == STOCK ? stock : seconds * 1000L;
    }

    /**
     * Injected where the floating player's skip, plus or minus 10 seconds, is ready to add.
     *
     * @param stock 10 seconds forward or back, in milliseconds
     * @return the chosen length the same way, or {@code stock}
     */
    public static int seekStep(int stock) {
        HookStatus.invoked(FamilyNames.KEEP_VIDEOS_MUTED);
        if (stock != STOCK_STEP && stock != -STOCK_STEP) return stock;
        int seconds = seconds();
        if (seconds == STOCK) return stock;
        return stock > 0 ? seconds * 1000 : -seconds * 1000;
    }

    /**
     * Injected where either player loads how far below zero a skip back may land and still go.
     *
     * @param stock Telegram's 9 seconds below zero
     * @return a second short of the chosen length below zero, or {@code stock}
     */
    public static long seekFloor(long stock) {
        HookStatus.invoked(FamilyNames.KEEP_VIDEOS_MUTED);
        if (stock != STOCK_FLOOR) return stock;
        int seconds = seconds();
        return seconds == STOCK ? stock : 1000L - seconds * 1000L;
    }

    /** The picked length, Telegram's own while paused, before settings load, or for a number that isn't a choice. */
    static int seconds() {
        try {
            if (!Utils.settingsReady()) return STOCK;
            int seconds = choice(Settings.VIDEO_SEEK_SECONDS.get());
            if (seconds != STOCK) HookStatus.counted(FamilyNames.KEEP_VIDEOS_MUTED, "double tap skip changed");
            return seconds;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.KEEP_VIDEOS_MUTED, "double tap skip", failure);
            return STOCK;
        }
    }

    /** A saved length that isn't one of {@link #CHOICES}, from an old or hand-edited store, reads as Telegram's. */
    public static int choice(int saved) {
        return CHOICES.contains(saved) ? saved : STOCK;
    }
}
