package app.template.extension.samsungkeyboard.controls;

import java.util.List;

import app.template.extension.hevalcontrols.HevalSettings;

/**
 * "More pinned clips": how many clipboard items can be pinned (stock 20), and the message shown when that is reached.
 * Pinned items count towards the clipboard history, so the limit always leaves 20 places for new ones.
 *
 * The ids and values must match the registry written by the patch (samsungkeyboard/features/PinnedClipsPatch.kt).
 */
@SuppressWarnings("unused")
public final class PinnedClips {
    static final String PREFIX = "samsungkeyboard.pinned_clips_";
    static final int[] LIMITS = {50, 100};

    /** The keyboard's own limit, also the number written in its message. */
    static final int STOCK = 20;

    /** Where the keyboard compares with its limit: [stock] is its own 20, [history] the size of the clipboard history. */
    public static int limit(int stock, int history) {
        return clamp(stock, chosen(), history);
    }

    /** The keyboard's "Can't pin more than 20 items." with the number that holds now. */
    public static String message(String text, int history) {
        return renumber(text, clamp(STOCK, chosen(), history));
    }

    /** The chosen limit, but never more than the history less 20 places, and never below the keyboard's own. */
    static int clamp(int stock, int choice, int history) {
        return Math.max(stock, Math.min(choice, history - stock));
    }

    /**
     * Where the clean-up compares the history with its size [history]: never fewer places than the pinned items of
     * [clips] and 20 more, or a history full of pinned items would keep nothing but the last copy. With the keyboard's
     * own limits this is always its own number.
     */
    public static int room(int history, List<?> clips) {
        try {
            int pinned = 0;
            for (Object clip : clips) if (pinned(clip)) pinned++;
            return room(history, pinned);
        } catch (Throwable failure) {
            HevalSettings.reportFailure(PREFIX + LIMITS[0], failure);
            return history;
        }
    }

    static int room(int history, int pinned) {
        return Math.max(history, pinned + STOCK);
    }

    /** Replaced by the patch: whether a stored clip is pinned. */
    private static boolean pinned(Object clip) {
        throw new IllegalStateException("not finished by the patch");
    }

    /** Replaces the first 20 in [text] by [limit], in the digits the text uses (Arabic, Bengali, ...). */
    static String renumber(String text, int limit) {
        if (text == null || limit == STOCK) return text;
        for (int i = 0; i + 1 < text.length(); i++) {
            char two = text.charAt(i);
            if (Character.digit(two, 10) != 2 || Character.digit(text.charAt(i + 1), 10) != 0) continue;
            if (i > 0 && Character.isDigit(text.charAt(i - 1))) continue;
            if (i + 2 < text.length() && Character.isDigit(text.charAt(i + 2))) continue;
            char zero = (char) (two - 2);
            StringBuilder number = new StringBuilder();
            for (char digit : Integer.toString(limit).toCharArray()) number.append((char) (zero + (digit - '0')));
            return text.substring(0, i) + number + text.substring(i + 2);
        }
        return text;
    }

    /** The limit picked in Patch settings, or 0 for "Normal". */
    private static int chosen() {
        try {
            for (int limit : LIMITS) {
                if (HevalSettings.isEnabled(PREFIX + limit)) return limit;
            }
        } catch (Throwable ignored) {
            // Stock behaviour on any error.
        }
        return 0;
    }

    private PinnedClips() { }
}
