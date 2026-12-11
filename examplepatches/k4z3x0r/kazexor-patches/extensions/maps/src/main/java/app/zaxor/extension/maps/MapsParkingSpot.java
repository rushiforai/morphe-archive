/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.maps;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.widget.Toast;
import java.util.Locale;

/**
 * 100% offline Parking Spot Saver & Meter Countdown Timer for Google Maps.
 * Stores parked GPS coordinates, optional floor/zone note, and meter expiration timestamp locally.
 * Deliberately excluded from JSON settings export so parked location PII never leaks into backups.
 */
public final class MapsParkingSpot {
    private static final String KEY_HAS_SPOT = "parking_has_spot";
    private static final String KEY_LAT = "parking_lat";
    private static final String KEY_LNG = "parking_lng";
    private static final String KEY_NOTE = "parking_note";
    private static final String KEY_SAVED_AT_MS = "parking_saved_at_ms";
    private static final String KEY_EXPIRES_AT_MS = "parking_expires_at_ms";
    private static final int MAX_NOTE_LEN = 80;
    private static final int MAX_TIMER_MIN = 24 * 60;

    private MapsParkingSpot() {}

    public static boolean isValidLatLng(double lat, double lng) {
        return Double.isFinite(lat) && Double.isFinite(lng)
                && lat >= -90.0 && lat <= 90.0
                && lng >= -180.0 && lng <= 180.0;
    }

    public static int clampTimerMinutes(int minutes) {
        if (minutes <= 0) return 0;
        if (minutes > MAX_TIMER_MIN) return MAX_TIMER_MIN;
        return minutes;
    }

    public static String sanitizeNote(String raw) {
        if (raw == null) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < raw.length() && sb.length() < MAX_NOTE_LEN; i++) {
            char c = raw.charAt(i);
            if (Character.isISOControl(c) || Character.getType(c) == Character.FORMAT || c == '(' || c == ')') continue;
            sb.append(c);
        }
        return sb.toString().trim();
    }

    public static boolean saveSpot(Context ctx, double lat, double lng, String note, int timerMinutes) {
        if (ctx == null || !isValidLatLng(lat, lng) || ZaxorMapsPrefs.isMasterPaused()) return false;
        long now = System.currentTimeMillis();
        int clampedMin = clampTimerMinutes(timerMinutes);
        long expiresAt = clampedMin > 0 ? now + (clampedMin * 60_000L) : 0L;
        SharedPreferences.Editor ed = ZaxorMapsPrefs.prefs(ctx).edit();
        ed.putBoolean(KEY_HAS_SPOT, true);
        ed.putString(KEY_LAT, String.format(Locale.US, "%.6f", lat));
        ed.putString(KEY_LNG, String.format(Locale.US, "%.6f", lng));
        ed.putString(KEY_NOTE, sanitizeNote(note));
        ed.putLong(KEY_SAVED_AT_MS, now);
        ed.putLong(KEY_EXPIRES_AT_MS, expiresAt);
        ed.commit();
        ZaxorMapsPrefs.recordHit("parking.saved");
        return true;
    }

    public static void clearSpot(Context ctx) {
        if (ctx == null) return;
        ZaxorMapsPrefs.prefs(ctx).edit()
                .remove(KEY_HAS_SPOT)
                .remove(KEY_LAT)
                .remove(KEY_LNG)
                .remove(KEY_NOTE)
                .remove(KEY_SAVED_AT_MS)
                .remove(KEY_EXPIRES_AT_MS)
                .commit();
    }

    public static boolean hasSpot(Context ctx) {
        if (ctx == null || !ZaxorMapsPrefs.parkingSpotPatched() || ZaxorMapsPrefs.isMasterPaused()) return false;
        return ZaxorMapsPrefs.prefs(ctx).getBoolean(KEY_HAS_SPOT, false);
    }

    public static double[] getSpotCoords(Context ctx) {
        if (!hasSpot(ctx)) return null;
        try {
            SharedPreferences p = ZaxorMapsPrefs.prefs(ctx);
            double lat = Double.parseDouble(p.getString(KEY_LAT, ""));
            double lng = Double.parseDouble(p.getString(KEY_LNG, ""));
            return isValidLatLng(lat, lng) ? new double[] { lat, lng } : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static String getNote(Context ctx) {
        if (!hasSpot(ctx)) return "";
        String n = ZaxorMapsPrefs.prefs(ctx).getString(KEY_NOTE, "");
        return n != null ? n : "";
    }

    public static long getExpiresAtMs(Context ctx) {
        if (!hasSpot(ctx)) return 0L;
        return ZaxorMapsPrefs.prefs(ctx).getLong(KEY_EXPIRES_AT_MS, 0L);
    }

    /** Formats remaining meter time into compact text (e.g. "45m", "1h20m", "EXPIRED"). */
    public static String formatCountdown(long remainingMs) {
        if (remainingMs <= 0L) return "EXPIRED";
        long totalMin = ((remainingMs - 1L) / 60_000L) + 1L;
        if (totalMin < 60L) return totalMin + "m";
        long h = totalMin / 60L;
        long m = totalMin % 60L;
        return m == 0L ? (h + "h") : (h + "h" + m + "m");
    }

    /** Compact HUD badge (empty if no saved parking spot). */
    public static String hudBadge(Context ctx) {
        if (!hasSpot(ctx)) return "";
        long exp = getExpiresAtMs(ctx);
        if (exp <= 0L) return "P";
        return "P " + formatCountdown(exp - System.currentTimeMillis());
    }

    /** Human-readable summary for Hub row. */
    public static String summary(Context ctx) {
        if (ctx == null) return "";
        if (ZaxorMapsPrefs.isMasterPaused()) {
            return MapsI18n.t(ctx, "Đang tạm dừng (Master Pause)", "Paused (Master Pause)");
        }
        if (!hasSpot(ctx)) {
            return MapsI18n.t(ctx, "Chưa lưu vị trí đỗ xe", "No parked location saved");
        }
        double[] c = getSpotCoords(ctx);
        if (c == null) return MapsI18n.t(ctx, "Chưa lưu vị trí đỗ xe", "No parked location saved");
        StringBuilder sb = new StringBuilder();
        sb.append(String.format(Locale.US, "%.5f, %.5f", c[0], c[1]));
        String note = getNote(ctx);
        if (!note.isEmpty()) sb.append(" \u00B7 ").append(note);
        long exp = getExpiresAtMs(ctx);
        if (exp > 0L) {
            long rem = exp - System.currentTimeMillis();
            if (rem <= 0L) {
                sb.append(" \u00B7 ").append(MapsI18n.t(ctx, "Hết giờ đỗ!", "Meter expired!"));
            } else {
                sb.append(" \u00B7 ").append(MapsI18n.t(ctx, "Còn ", "Left ")).append(formatCountdown(rem));
            }
        }
        return sb.toString();
    }

    /** Opens Google Maps directly on the saved parked pin for 1-tap walk-back directions. */
    public static boolean navigateBack(Activity activity) {
        if (activity == null) return false;
        double[] c = getSpotCoords(activity);
        if (c == null) {
            Toast.makeText(activity, MapsI18n.t(activity, "Chưa có vị trí đỗ xe đã lưu", "No parked spot saved"), Toast.LENGTH_SHORT).show();
            return false;
        }
        String note = getNote(activity);
        String label = note.isEmpty() ? "Parked Car" : ("Parked: " + note);
        String uriStr = String.format(Locale.US, "geo:%.6f,%.6f?q=%.6f,%.6f(%s)",
                c[0], c[1], c[0], c[1], Uri.encode(label));
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(uriStr));
            intent.setPackage(activity.getPackageName());
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            activity.startActivity(intent);
            ZaxorMapsPrefs.recordHit("parking.walk_back");
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }
}
