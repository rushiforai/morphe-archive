/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.extension.hushthreads.feed;

import android.content.Context;
import android.text.format.DateUtils;

import androidx.annotation.Nullable;

import app.morphe.extension.hushthreads.settings.FamilyNames;
import app.morphe.extension.hushthreads.settings.Settings;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.diagnostics.HookStatus;
import app.morphe.extension.shared.settings.Setting;

/**
 * The time on a post's header.
 *
 * <p>Threads writes a post's time as "3h" or "2d" while the post is recent and as a date once it's
 * older, in one function the feed, an opened post and its replies share. The patch asks
 * {@link #exact} first thing in that function. With the switch on it answers the date and time the
 * post went up, in the phone's language and its 12 or 24-hour setting, and Threads shows that
 * instead. This year's posts leave the year out.
 *
 * <p>Off, paused, before the settings are ready, for a time no post can have, or a failure in here,
 * it answers null and Threads writes its own. Threads keeps the text of a header it has drawn, so
 * one already on screen changes the next time it's drawn.
 *
 * <p>TalkBack reads an older post's header text as it's shown, but Threads writes a recent post's
 * spoken time ("3 hours ago") with a formatter of its own. The patch hands that to {@link #spoken}, so with the
 * switch on TalkBack reads the same date and time the header shows.
 *
 * <p>With the second switch on as well, a recent post keeps Threads' "3h" or "2d" in front of the
 * date and time. Then {@link #exact} only writes the date and time down for this call and answers
 * null, so Threads goes on to write its own text by its own rule for what's recent. The patch hands
 * that text to {@link #recent} or {@link #older}, depending on which of Threads' two answers it is,
 * and each puts the date and time with it. TalkBack then reads Threads' description and the date
 * and time after it.
 */
public final class PostTime {
    static final String SHOWN = "post times shown in full";
    /** Counted for each recent post that shows Threads' time and the date and time together. */
    static final String BESIDE = "post times shown beside Threads' own";
    /** Prefix for a refusal's count label; one label per fixed reason. */
    static final String LEFT_TO_THREADS = "left the post time to Threads: ";

    /**
     * The date and time {@link #exact} wrote down for the call this thread is in, until
     * {@link #recent} or {@link #older} uses it. Each call of Threads' function starts by clearing
     * it, so one left by a call that never finished can't reach another post.
     */
    private static final ThreadLocal<String> PENDING = new ThreadLocal<>();

    /** Date and time, the month short. The year shows only when it isn't this year. */
    static final int FLAGS = DateUtils.FORMAT_SHOW_DATE | DateUtils.FORMAT_SHOW_TIME | DateUtils.FORMAT_ABBREV_MONTH;

    /** 2001-09-09 and 2286-11-20 in seconds: anything outside is no post's time, NaN included. */
    private static final double EARLIEST = 1e9;
    private static final double LATEST = 1e10;

    /** The spaces a date can carry, and the no-break space that takes the place of each. */
    private static final char SPACE = ' ';
    private static final char NO_BREAK_SPACE = (char) 0x00A0;
    private static final char THIN_SPACE = (char) 0x2009;
    private static final char NARROW_NO_BREAK_SPACE = (char) 0x202F;
    /** What goes between Threads' time and the date and time. */
    private static final char MIDDLE_DOT = (char) 0x00B7;

    private PostTime() { }

    /**
     * The text for a post header's time, given in [seconds] since 1970, or null to leave Threads'
     * own. With both switches on it's null too, and the date and time waits for {@link #recent} or
     * {@link #older}. Never throws.
     */
    @Nullable
    public static String exact(@Nullable Context context, double seconds) {
        try {
            PENDING.remove();
            HookStatus.invoked(FamilyNames.EXACT_POST_TIMES);
            String off = offBecause();
            if (off == null) off = unusable(context, seconds);
            if (off != null) {
                HookStatus.counted(FamilyNames.EXACT_POST_TIMES, LEFT_TO_THREADS + off);
                return null;
            }
            String text = format(context, seconds);
            if (text == null || text.isEmpty()) {
                HookStatus.counted(FamilyNames.EXACT_POST_TIMES, LEFT_TO_THREADS + "no text for the time");
                return null;
            }
            if (keepShort()) {
                // Counted by recent or older, once Threads has picked which of its texts to write.
                PENDING.set(text);
                return null;
            }
            HookStatus.counted(FamilyNames.EXACT_POST_TIMES, SHOWN);
            return text;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.EXACT_POST_TIMES, "post header time", failure);
            return null;
        }
    }

    /**
     * What a recent post's header shows, given [threads], the "3h" or "2d" Threads just wrote: that
     * text, a dot and the date and time {@link #exact} wrote down for this call, or [threads] alone
     * when there's none. Each part keeps its spaces from breaking, so a line can only break after the
     * dot. Never throws.
     */
    @Nullable
    public static String recent(@Nullable String threads) {
        try {
            String text = PENDING.get();
            if (text == null) return threads;
            PENDING.remove();
            if (threads == null || threads.isEmpty()) {
                HookStatus.counted(FamilyNames.EXACT_POST_TIMES, SHOWN);
                return text;
            }
            HookStatus.counted(FamilyNames.EXACT_POST_TIMES, BESIDE);
            return unbroken(threads) + NO_BREAK_SPACE + MIDDLE_DOT + SPACE + text;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.EXACT_POST_TIMES, "post header recent time", failure);
            return threads;
        }
    }

    /**
     * What an older post's header shows, given [threads], the date Threads just wrote: the date and
     * time {@link #exact} wrote down for this call in its place, or [threads] when there's none.
     * Never throws.
     */
    @Nullable
    public static String older(@Nullable String threads) {
        try {
            String text = PENDING.get();
            if (text == null) return threads;
            PENDING.remove();
            HookStatus.counted(FamilyNames.EXACT_POST_TIMES, SHOWN);
            return text;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.EXACT_POST_TIMES, "post header older time", failure);
            return threads;
        }
    }

    /**
     * What TalkBack reads for a recent post's time: the header's text from {@link #exact} while
     * the switch is on, else [threads], the description Threads wrote. With the second switch on
     * too, it's [threads] and then the date and time. Counts nothing, since the header's own call
     * already did. Never throws.
     */
    @Nullable
    public static String spoken(@Nullable String threads, @Nullable Context context, double seconds) {
        try {
            if (offBecause() != null || unusable(context, seconds) != null) return threads;
            String text = format(context, seconds);
            if (text == null || text.isEmpty()) return threads;
            if (keepShort() && threads != null && !threads.isEmpty()) return threads + ", " + text;
            return text;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.EXACT_POST_TIMES, "post header spoken time", failure);
            return threads;
        }
    }

    @Nullable
    private static String format(Context context, double seconds) {
        String text = DateUtils.formatDateTime(context, Math.round(seconds * 1000d), FLAGS);
        return text == null ? null : unbroken(text);
    }

    /**
     * [text] with every space a line can break at swapped for one it can't. A header too narrow
     * for the name and the time then moves the whole time under the name, where at a large font
     * it used to split after "Nov" or "4,".
     */
    static String unbroken(String text) {
        return text.replace(SPACE, NO_BREAK_SPACE).replace(THIN_SPACE, NARROW_NO_BREAK_SPACE);
    }

    /** Why the switch doesn't apply now, or null when it's on. Reads no setting before they're ready. */
    @Nullable
    private static String offBecause() {
        if (!Utils.settingsReady()) return "settings not ready";
        if (!Settings.EXACT_POST_TIMES.get()) return Setting.isPaused() ? "HushThreads paused" : "switch off";
        return null;
    }

    /** Whether a recent post keeps Threads' own time beside the date and time. Read only once the first switch is on. */
    private static boolean keepShort() {
        return Settings.EXACT_POST_TIMES_KEEP_SHORT.get();
    }

    /** Why this call can't be answered, or null when it can. */
    @Nullable
    private static String unusable(@Nullable Context context, double seconds) {
        if (context == null) return "no context";
        if (!(seconds >= EARLIEST && seconds <= LATEST)) return "not a post's time";
        return null;
    }
}
