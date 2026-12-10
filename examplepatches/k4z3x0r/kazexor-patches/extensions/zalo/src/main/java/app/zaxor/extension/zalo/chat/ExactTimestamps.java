/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.chat;

import android.content.Context;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;

/**
 * Formats chat bubble and message timestamps with exact seconds (HH:mm:ss or h:mm:ss a)
 * when "Exact message timestamps" is enabled in Zaxor Settings.
 */
public final class ExactTimestamps {
    private ExactTimestamps() { }

    private static final ThreadLocal<SimpleDateFormat> FORMAT_24H = new ThreadLocal<>();
    private static final ThreadLocal<SimpleDateFormat> FORMAT_12H = new ThreadLocal<>();

    public static boolean isEnabled(Context context) {
        return ZaxorPrefs.bool(context, ZaxorPrefs.EXACT_TIMESTAMPS, false);
    }

    /** Hooked at entry of Zalo's 24-hour chat timestamp formatter ({@code La47;->Z(J)}). */
    public static String format24Hour(long epochMs) {
        Context context = ZaloEnv.appContext(Patch.EXACT_MESSAGE_TIMESTAMPS);
        if (!isEnabled(context)) return null;
        return formatThreadLocal(epochMs, true);
    }

    /** Hooked at entry of Zalo's 12/24-hour timestamp formatter ({@code La47;->c0(JZ)}). */
    public static String format12Or24Hour(long epochMs, boolean is24Hour) {
        Context context = ZaloEnv.appContext(Patch.EXACT_MESSAGE_TIMESTAMPS);
        if (!isEnabled(context)) return null;
        return formatThreadLocal(epochMs, is24Hour);
    }

    private static String formatThreadLocal(long epochMs, boolean is24Hour) {
        ThreadLocal<SimpleDateFormat> slot = is24Hour ? FORMAT_24H : FORMAT_12H;
        SimpleDateFormat fmt = slot.get();
        Locale locale = Locale.getDefault();
        if (fmt == null) {
            fmt = new SimpleDateFormat(is24Hour ? "HH:mm:ss" : "h:mm:ss a", locale);
            slot.set(fmt);
        }
        TimeZone tz = TimeZone.getDefault();
        if (!tz.equals(fmt.getTimeZone())) {
            fmt.setTimeZone(tz);
        }
        return fmt.format(new Date(epochMs));
    }

    /** Pure deterministic helper for unit tests. */
    public static String formatExact(long epochMs, boolean is24Hour, TimeZone tz, Locale locale) {
        SimpleDateFormat fmt = new SimpleDateFormat(is24Hour ? "HH:mm:ss" : "h:mm:ss a",
            locale == null ? Locale.US : locale);
        fmt.setTimeZone(tz == null ? TimeZone.getTimeZone("UTC") : tz);
        return fmt.format(new Date(epochMs));
    }
}
