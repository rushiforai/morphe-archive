/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import java.util.ArrayList;
import java.util.List;

import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;
import app.hushtelegram.extension.telegram.settings.SettingsLock;

/**
 * A cache size limit of your own (#166). Telegram's Storage Usage page has a slider for the most
 * its cache may hold, but it builds the slider's stops from the phone's storage: a phone with room
 * to spare gets 5 GB, 16 GB, 32 GB and No limit, so nobody there can pick 300 MB, 1 GB or 3 GB.
 * Telegram keeps the pick in its own settings as a code ({@code cache_limit}: 1 for 300 MB, any
 * other number that many of its gigabytes, Integer.MAX_VALUE for no limit), and its automatic
 * cleanup (AutoDeleteMediaTask) deletes the files used longest ago while the cache is over it.
 *
 * <p>With a size picked here, that cleanup keeps the cache under it instead, and Telegram's slider
 * offers this list's sizes, showing the pick, so the slider never shows a size the cleanup isn't
 * keeping. A pick in that slider is saved here. Telegram's own code stays as it was, so Telegram's
 * size comes back when this goes back to Telegram's size, or the patch is left out. A slider built
 * from Telegram's own stops (one that was on screen as this changed) saves to Telegram and hands
 * the size back to it.
 *
 * <p>Sizes count the way Telegram's do: a megabyte is 2^20 bytes and a gigabyte a thousand of them.
 */
public final class CacheLimit {
    private CacheLimit() {}

    /** Telegram's own slider decides, as Telegram ships. */
    public static final int TELEGRAM = 0;
    /** No limit: Telegram's own code for it too. */
    public static final int NO_LIMIT = Integer.MAX_VALUE;
    /**
     * The sizes a person can pick, after Telegram's own: in Telegram's megabytes, then no limit.
     * Telegram's slider offers every one but the first while one is picked.
     */
    public static final int[] CHOICES = {TELEGRAM, 300, 500, 1000, 2000, 3000, 5000, 10000, 20000, NO_LIMIT};

    /** Telegram's code for 300 MB, the one stop its cleanup counts in megabytes. */
    static final int TELEGRAM_300_MB = 1;
    /** A megabyte as Telegram counts it. */
    static final long MEGABYTE = 1L << 20;
    /** The bytes Telegram's cleanup holds the cache to for {@link #TELEGRAM_300_MB}. */
    static final long TELEGRAM_300_MB_BYTES = 300 * MEGABYTE;

    static final String ENFORCED = "cache held to the picked size";
    static final String OFFERED = "cache slider showing the picked sizes";
    static final String SAVED = "cache size picked in Telegram's slider";

    /**
     * The bytes {@link #cleanupCode} decided for the cleanup running on this thread, until
     * {@link #cleanupBytes} takes them, or 0 when it left Telegram's own size in place.
     */
    private static final ThreadLocal<long[]> DECIDED = new ThreadLocal<long[]>() {
        @Override protected long[] initialValue() {
            return new long[1];
        }
    };

    /** The bytes [megabytes] stand for, the way Telegram counts them. */
    static long bytes(int megabytes) {
        return megabytes * MEGABYTE;
    }

    /**
     * Telegram's code for [megabytes], or -1 where Telegram has none: 300 MB is 1, a whole number of
     * gigabytes from 2 up is that number, and no limit is no limit. 500 MB and 1 GB have none, since
     * Telegram reads 1 as 300 MB.
     */
    static int telegramCode(int megabytes) {
        if (megabytes == NO_LIMIT) return NO_LIMIT;
        if (megabytes == 300) return TELEGRAM_300_MB;
        if (megabytes >= 2000 && megabytes % 1000 == 0) return megabytes / 1000;
        return -1;
    }

    /** The megabytes Telegram's code [code] stands for, or -1 for a code Telegram doesn't use. */
    static int megabytes(int code) {
        if (code == NO_LIMIT) return NO_LIMIT;
        if (code == TELEGRAM_300_MB) return 300;
        if (code < 2 || code > 2_000_000) return -1;
        return code * 1000;
    }

    /** A saved size that isn't one of {@link #CHOICES}, from an old or hand-edited store, reads as Telegram's. */
    public static int choice(int saved) {
        for (int choice : CHOICES) if (choice == saved) return saved;
        return TELEGRAM;
    }

    /** A size's name: Telegram's, no limit, or the size the way Telegram's slider writes it. */
    public static String label(int megabytes) {
        int choice = choice(megabytes);
        if (choice == TELEGRAM) return L10n.t("Telegram's size");
        if (choice == NO_LIMIT) return L10n.t("No limit");
        return sizeName(choice);
    }

    /** 300 MB, 1 GB: the unit words Telegram's slider uses in every language. */
    static String sizeName(int megabytes) {
        return megabytes < 1000 ? megabytes + " MB" : (megabytes / 1000) + " GB";
    }

    /** The picked size, or Telegram's while paused, before settings load or when they can't be read. */
    static int picked() {
        try {
            return Utils.settingsReady() ? choice(Settings.CACHE_SIZE_LIMIT.get()) : TELEGRAM;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.CHANGE_STICKER_SIZE, "cache size limit", failure);
            return TELEGRAM;
        }
    }

    /**
     * Replaces the code the cleanup read from Telegram's settings. With a size picked, the cleanup
     * is told no limit for no limit, and otherwise Telegram's 300 MB, whose bytes
     * {@link #cleanupBytes} then answers with the pick's.
     *
     * @param stored Telegram's code
     * @return that, or the code that leads the cleanup to the picked size
     */
    public static int cleanupCode(int stored) {
        long[] decided = DECIDED.get();
        decided[0] = 0L;
        HookStatus.invoked(FamilyNames.CHANGE_STICKER_SIZE);
        int pick = picked();
        if (pick == TELEGRAM) return stored;
        if (pick == NO_LIMIT) return NO_LIMIT;
        decided[0] = bytes(pick);
        HookStatus.counted(FamilyNames.CHANGE_STICKER_SIZE, ENFORCED);
        return TELEGRAM_300_MB;
    }

    /**
     * Replaces the 300 MB the cleanup holds the cache to for Telegram's code 1.
     *
     * @param stock Telegram's 300 MB in bytes
     * @return the picked size's bytes when {@link #cleanupCode} just picked them on this thread, else [stock]
     */
    public static long cleanupBytes(long stock) {
        long[] decided = DECIDED.get();
        long bytes = decided[0];
        decided[0] = 0L;
        return bytes > 0 ? bytes : stock;
    }

    /** The stops Telegram's slider offers while a size is picked: every choice but Telegram's own. */
    static List<Integer> stops() {
        List<Integer> stops = new ArrayList<>(CHOICES.length - 1);
        for (int choice : CHOICES) if (choice != TELEGRAM) stops.add(choice);
        return stops;
    }

    /** Whether [list] holds this class's stops, as {@link #sliderLabels} leaves a slider's list. */
    static boolean ours(List<?> list) {
        return stops().equals(list);
    }

    /**
     * Called as Storage Usage hands its cache slider its stops. With a size picked, the slider's
     * list of codes becomes this class's stops, the same list its callback saves from, and the
     * names become theirs. Telegram's own name for no limit stays, in the phone's language.
     *
     * @param stops the slider's list of Telegram codes, which the callback reads too
     * @param labels the names Telegram made for them
     * @return [labels], or the names of this class's stops
     */
    @SuppressWarnings("unchecked")
    public static String[] sliderLabels(Object stops, String[] labels) {
        HookStatus.invoked(FamilyNames.CHANGE_STICKER_SIZE);
        try {
            if (picked() == TELEGRAM || !(stops instanceof List) || labels == null) return labels;
            List<Object> list = (List<Object>) stops;
            int last = list.size() - 1;
            String noLimit = last >= 0 && last < labels.length && Integer.valueOf(NO_LIMIT).equals(list.get(last))
                    && labels[last] != null ? labels[last] : L10n.t("No limit");
            List<Integer> mine = stops();
            String[] names = new String[mine.size()];
            for (int i = 0; i < names.length; i++) {
                int stop = mine.get(i);
                names[i] = stop == NO_LIMIT ? noLimit : sizeName(stop);
            }
            list.clear();
            list.addAll(mine);
            HookStatus.counted(FamilyNames.CHANGE_STICKER_SIZE, OFFERED);
            return names;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.CHANGE_STICKER_SIZE, OFFERED, failure);
            return labels;
        }
    }

    /**
     * Called right after {@link #sliderLabels}, with the stop Telegram found for its own code.
     *
     * @return [index], or where the picked size sits in this class's stops
     */
    public static int sliderIndex(Object stops, int index) {
        try {
            int pick = picked();
            if (pick == TELEGRAM || !(stops instanceof List) || !ours((List<?>) stops)) return index;
            int at = ((List<?>) stops).indexOf(pick);
            return at >= 0 ? at : index;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.CHANGE_STICKER_SIZE, OFFERED, failure);
            return index;
        }
    }

    /**
     * Called as the slider's callback starts, before it saves the stop picked as Telegram's code. A
     * stop from this class's list is saved here and Telegram's code stays; a stop from Telegram's
     * own list hands the size back to Telegram. Settings that are locked keep the size and say so.
     *
     * @param stops the slider's list
     * @param index the stop picked
     * @return whether the pick is taken here, so Telegram's own save is skipped
     */
    public static boolean sliderPicked(Object stops, int index) {
        HookStatus.invoked(FamilyNames.CHANGE_STICKER_SIZE);
        try {
            if (!(stops instanceof List)) return false;
            List<?> list = (List<?>) stops;
            boolean mine = ours(list);
            // This list's stops aren't Telegram's codes, so it never gets one of them to save.
            if (!Utils.settingsReady() || index < 0 || index >= list.size()) return mine;
            int was = choice(Settings.CACHE_SIZE_LIMIT.get());
            int to;
            if (mine) {
                to = (Integer) list.get(index);
            } else {
                if (was == TELEGRAM) return false;
                to = TELEGRAM;
            }
            if (to != was) {
                if (SettingsLock.refuses()) return true;
                Settings.CACHE_SIZE_LIMIT.save(to);
                HookStatus.counted(FamilyNames.CHANGE_STICKER_SIZE, SAVED);
            }
            return to != TELEGRAM;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.CHANGE_STICKER_SIZE, SAVED, failure);
            return false;
        }
    }
}
