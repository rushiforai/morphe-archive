/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.messenger;

import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;

/**
 * Clean-room exact-second ({@code HH:mm:ss}) and per-contact timezone formatter for Messenger X0R.
 *
 * <p>Formats exact message sent timestamps and recall timestamps down to the second, supporting
 * both device local timezone and configurable per-thread (contact) or global timezone offsets.
 * 100% Non-Root, Android API 26 compile-clean.
 */
public final class MessengerTimestampHelper {
    public static final String TZ_DEVICE = "device";

    /** Curated timezone presets shown in Settings Hub & per-thread timezone picker. */
    public static final String[][] TIMEZONE_PRESETS = {
            {TZ_DEVICE, "Theo máy (Mặc định)", "Device local (Default)"},
            {"Asia/Ho_Chi_Minh", "UTC+7 · Việt Nam / Thái Lan", "UTC+7 · Vietnam / Thailand"},
            {"Asia/Tokyo", "UTC+9 · Nhật Bản / Hàn Quốc", "UTC+9 · Japan / Korea"},
            {"Asia/Shanghai", "UTC+8 · Trung Quốc / Đài Loan / Singapore", "UTC+8 · China / Taiwan / Singapore"},
            {"Australia/Sydney", "UTC+10/11 · Úc (Sydney)", "UTC+10/11 · Australia (Sydney)"},
            {"Europe/London", "UTC+0/+1 · Anh (London)", "UTC+0/+1 · UK (London)"},
            {"Europe/Berlin", "UTC+1/+2 · Châu Âu (Đức/Pháp)", "UTC+1/+2 · Central Europe"},
            {"America/New_York", "UTC-5/-4 · Mỹ (New York)", "UTC-5/-4 · US Eastern (NY)"},
            {"America/Los_Angeles", "UTC-8/-7 · Mỹ (California)", "UTC-8/-7 · US Pacific (LA)"},
            {"UTC", "UTC+0 · Giờ quốc tế (UTC)", "UTC+0 · Coordinated Universal Time"}
    };

    private static final Object TZ_MAP_LOCK = new Object();
    private static Map<String, String> cachedThreadTz;

    private MessengerTimestampHelper() {}

    public static void resetCaches() {
        synchronized (TZ_MAP_LOCK) {
            cachedThreadTz = null;
        }
    }

    /** Resolves the effective contact/display timezone for {@code threadKey} (thread override -> global -> device). */
    public static TimeZone resolveDisplayTimeZone(String threadKey) {
        String tzId = getThreadTimeZoneId(threadKey);
        if (tzId.isEmpty() || TZ_DEVICE.equals(tzId)) {
            tzId = MessengerSettings.getTimestampDefaultTimezone();
        }
        if (tzId == null || tzId.isEmpty() || TZ_DEVICE.equals(tzId)) {
            return TimeZone.getDefault();
        }
        return TimeZone.getTimeZone(tzId);
    }

    public static String getThreadTimeZoneId(String threadKey) {
        if (threadKey == null || threadKey.trim().isEmpty()) return "";
        Map<String, String> map = loadThreadTimeZones();
        String v = map.get(threadKey.trim());
        return v != null ? v : "";
    }

    public static void setThreadTimeZoneId(String threadKey, String tzId) {
        if (threadKey == null || threadKey.trim().isEmpty()) return;
        String cleanKey = threadKey.trim();
        String cleanTz = tzId == null ? "" : tzId.trim();
        synchronized (TZ_MAP_LOCK) {
            Map<String, String> map = new LinkedHashMap<>(loadThreadTimeZonesLocked());
            if (cleanTz.isEmpty() || TZ_DEVICE.equals(cleanTz)) {
                map.remove(cleanKey);
            } else {
                map.put(cleanKey, cleanTz);
            }
            cachedThreadTz = Collections.unmodifiableMap(map);
            persistThreadTimeZonesLocked(map);
        }
    }

    public static Map<String, String> getAllThreadTimeZones() {
        return loadThreadTimeZones();
    }

    /**
     * Formats a live message sent timestamp with exact seconds ({@code HH:mm:ss}).
     * If the resolved contact/display timezone differs in UTC offset from the device timezone,
     * displays BOTH local time and the contact's timezone time (e.g. {@code 🕒 04:05:24 · UTC+9: 06:05:24}).
     */
    public static String formatSentBadge(long sentMs, String threadKey) {
        if (sentMs <= 0L) return "";
        return formatSentBadgeWithZones(sentMs, TimeZone.getDefault(), resolveDisplayTimeZone(threadKey), System.currentTimeMillis());
    }

    /** Pure-JVM testable formatter for live sent timestamp badges. */
    static String formatSentBadgeWithZones(long sentMs, TimeZone deviceTz, TimeZone contactTz, long nowMs) {
        if (sentMs <= 0L) return "";
        TimeZone dev = deviceTz != null ? deviceTz : TimeZone.getDefault();
        TimeZone target = contactTz != null ? contactTz : dev;

        boolean sameDay = isSameCalendarDay(sentMs, nowMs, dev);
        String pattern = sameDay ? "HH:mm:ss" : "HH:mm:ss · dd/MM";
        String localStr = formatWithTz(sentMs, pattern, dev);

        int devOff = dev.getOffset(sentMs);
        int targetOff = target.getOffset(sentMs);
        if (devOff == targetOff) {
            return "◷ " + localStr;
        }
        String contactStr = formatWithTz(sentMs, "HH:mm:ss", target);
        String tag = formatUtcOffsetTag(targetOff);
        return "◷ " + localStr + " · " + tag + ": " + contactStr;
    }

    /** Formats a single exact timestamp as {@code HH:mm:ss} in the device local timezone. */
    public static String formatSingleExactTime(long tsMs, String threadKey) {
        if (tsMs <= 0L) return "";
        TimeZone dev = TimeZone.getDefault();
        return formatWithTz(tsMs, "HH:mm:ss", dev);
    }

    /**
     * Formats exact recall + sent time string for in-chat recalled badges (e.g. {@code 04:10:15 · Gửi 04:05:24}).
     */
    public static String formatRecalledInlineTime(long recalledMs, long sentMs, String threadKey) {
        return formatRecalledInlineTimeWithZones(
                recalledMs, sentMs, TimeZone.getDefault(), resolveDisplayTimeZone(threadKey));
    }

    static String formatRecalledInlineTimeWithZones(
            long recalledMs, long sentMs, TimeZone deviceTz, TimeZone contactTz) {
        TimeZone dev = deviceTz != null ? deviceTz : TimeZone.getDefault();
        TimeZone target = contactTz != null ? contactTz : dev;
        long refTs = recalledMs > 0L ? recalledMs : sentMs;
        if (refTs <= 0L) return "";

        StringBuilder sb = new StringBuilder();
        if (recalledMs > 0L) {
            sb.append(formatWithTz(recalledMs, "HH:mm:ss", dev));
            int devOff = dev.getOffset(recalledMs);
            int targetOff = target.getOffset(recalledMs);
            if (devOff != targetOff) {
                sb.append(" (").append(formatUtcOffsetTag(targetOff)).append(": ")
                        .append(formatWithTz(recalledMs, "HH:mm:ss", target)).append(')');
            }
        }
        if (sentMs > 0L) {
            if (sb.length() > 0) sb.append(" · ");
            sb.append(MessengerI18n.t("Gửi ", "Sent ")).append(formatWithTz(sentMs, "HH:mm:ss", dev));
        }
        return sb.toString();
    }

    /**
     * Formats detailed multi-field timestamp line for Vault Studio cards (exact seconds + date + contact TZ if different).
     */
    public static String formatVaultFullDateTime(long tsMs, String threadKey) {
        return formatVaultFullDateTimeWithZones(tsMs, TimeZone.getDefault(), resolveDisplayTimeZone(threadKey));
    }

    static String formatVaultFullDateTimeWithZones(long tsMs, TimeZone deviceTz, TimeZone contactTz) {
        if (tsMs <= 0L) return "";
        TimeZone dev = deviceTz != null ? deviceTz : TimeZone.getDefault();
        TimeZone target = contactTz != null ? contactTz : dev;
        String base = formatWithTz(tsMs, "HH:mm:ss · dd/MM/yyyy", dev);
        int devOff = dev.getOffset(tsMs);
        int targetOff = target.getOffset(tsMs);
        if (devOff == targetOff) {
            return base;
        }
        return base + " (" + formatUtcOffsetTag(targetOff) + ": " + formatWithTz(tsMs, "HH:mm:ss", target) + ")";
    }

    public static String formatUtcOffsetTag(int offsetMs) {
        int totalMin = offsetMs / 60_000;
        String sign = totalMin >= 0 ? "+" : "-";
        int absMin = Math.abs(totalMin);
        int hours = absMin / 60;
        int mins = absMin % 60;
        if (mins == 0) {
            return "UTC" + sign + hours;
        }
        return String.format(Locale.US, "UTC%s%d:%02d", sign, hours, mins);
    }

    public static String describeTimeZoneId(String tzId) {
        if (tzId == null || tzId.isEmpty() || TZ_DEVICE.equals(tzId)) {
            return MessengerI18n.t("Theo máy (" + formatUtcOffsetTag(TimeZone.getDefault().getOffset(System.currentTimeMillis())) + ")",
                    "Device (" + formatUtcOffsetTag(TimeZone.getDefault().getOffset(System.currentTimeMillis())) + ")");
        }
        for (String[] p : TIMEZONE_PRESETS) {
            if (p[0].equals(tzId)) {
                return MessengerI18n.t(p[1], p[2]);
            }
        }
        TimeZone tz = TimeZone.getTimeZone(tzId);
        return tzId + " (" + formatUtcOffsetTag(tz.getOffset(System.currentTimeMillis())) + ")";
    }

    static boolean containsTimestampBadge(String s) {
        return s != null && (s.startsWith("◷ ") || s.startsWith("🕒 "));
    }

    private static String formatWithTz(long tsMs, String pattern, TimeZone tz) {
        SimpleDateFormat fmt = new SimpleDateFormat(pattern, Locale.US);
        fmt.setTimeZone(tz);
        return fmt.format(new Date(tsMs));
    }

    private static boolean isSameCalendarDay(long tsA, long tsB, TimeZone tz) {
        Calendar a = Calendar.getInstance(tz);
        a.setTimeInMillis(tsA);
        Calendar b = Calendar.getInstance(tz);
        b.setTimeInMillis(tsB);
        return a.get(Calendar.YEAR) == b.get(Calendar.YEAR)
                && a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR);
    }

    private static Map<String, String> loadThreadTimeZones() {
        synchronized (TZ_MAP_LOCK) {
            return loadThreadTimeZonesLocked();
        }
    }

    private static Map<String, String> loadThreadTimeZonesLocked() {
        if (cachedThreadTz != null) return cachedThreadTz;
        Map<String, String> out = new LinkedHashMap<>();
        String raw = MessengerSettings.getThreadTimezonesJson();
        if (raw != null && !raw.isEmpty()) {
            try {
                JSONObject o = new JSONObject(raw);
                Iterator<String> it = o.keys();
                while (it.hasNext()) {
                    String k = it.next();
                    String v = o.optString(k, "");
                    if (!k.isEmpty() && !v.isEmpty()) out.put(k, v);
                }
            } catch (Throwable ignored) {}
        }
        cachedThreadTz = Collections.unmodifiableMap(out);
        return cachedThreadTz;
    }

    private static void persistThreadTimeZonesLocked(Map<String, String> map) {
        try {
            JSONObject o = new JSONObject();
            for (Map.Entry<String, String> e : map.entrySet()) {
                o.put(e.getKey(), e.getValue());
            }
            MessengerSettings.setThreadTimezonesJson(o.toString());
        } catch (Throwable ignored) {}
    }
}
