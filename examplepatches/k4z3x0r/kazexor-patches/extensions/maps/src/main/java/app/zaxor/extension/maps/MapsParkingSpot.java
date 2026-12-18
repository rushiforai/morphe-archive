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
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.text.InputType;
import android.widget.EditText;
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

    /** Updates only the expiration timer of an existing parked spot without altering coordinates or note. */
    public static boolean updateTimerMinutes(Context ctx, int timerMinutes) {
        if (ctx == null || !hasSpot(ctx) || ZaxorMapsPrefs.isMasterPaused()) return false;
        int clampedMin = clampTimerMinutes(timerMinutes);
        long expiresAt = clampedMin > 0 ? (System.currentTimeMillis() + (clampedMin * 60_000L)) : 0L;
        ZaxorMapsPrefs.prefs(ctx).edit().putLong(KEY_EXPIRES_AT_MS, expiresAt).commit();
        ZaxorMapsPrefs.recordHit("parking.timer_updated");
        return true;
    }

    /** Extends an existing parked spot timer by addMinutes (from current expiry or now if expired/unlimited). */
    public static boolean extendTimerMinutes(Context ctx, int addMinutes) {
        if (ctx == null || !hasSpot(ctx) || ZaxorMapsPrefs.isMasterPaused() || addMinutes <= 0) return false;
        long now = System.currentTimeMillis();
        long cur = getExpiresAtMs(ctx);
        long base = (cur > now) ? cur : now;
        long maxExpiry = now + (MAX_TIMER_MIN * 60_000L);
        long next = Math.min(maxExpiry, base + (addMinutes * 60_000L));
        ZaxorMapsPrefs.prefs(ctx).edit().putLong(KEY_EXPIRES_AT_MS, next).commit();
        ZaxorMapsPrefs.recordHit("parking.timer_extended");
        return true;
    }

    /** Interactive picker to save a parked car with a dynamically chosen timer or Unlimited (no timer). */
    public static void showSaveSpotTimerDialog(final Activity activity, final double lat, final double lng, final Runnable onUpdated) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        String[] labels = new String[] {
                MapsI18n.t(activity, "Không giới hạn (Không hẹn giờ)", "Unlimited (No timer)"),
                MapsI18n.t(activity, "30 phút", "30 minutes"),
                MapsI18n.t(activity, "1 giờ (60 phút)", "1 hour (60m)"),
                MapsI18n.t(activity, "2 giờ (120 phút)", "2 hours (120m)"),
                MapsI18n.t(activity, "4 giờ (240 phút)", "4 hours (240m)"),
                MapsI18n.t(activity, "Nhập số phút tùy chỉnh…", "Custom duration (minutes)…")
        };
        final int[] presets = new int[] { 0, 30, 60, 120, 240, -1 };
        AlertDialog dlg = new AlertDialog.Builder(activity)
                .setTitle(MapsI18n.t(activity, "Lưu vị trí đỗ xe — Chọn thời gian", "Save Parked Car — Choose Timer"))
                .setItems(labels, (d, which) -> {
                    if (which < 0 || which >= presets.length) return;
                    int mins = presets[which];
                    if (mins < 0) {
                        showCustomMinutesPrompt(activity, true, lat, lng, onUpdated);
                        return;
                    }
                    saveSpot(activity, lat, lng, "", mins);
                    Toast.makeText(activity,
                            mins == 0
                                    ? MapsI18n.t(activity, "Đã lưu vị trí đỗ xe (Không giới hạn)!", "Parked car saved (Unlimited)!")
                                    : MapsI18n.t(activity, "Đã lưu vị trí đỗ xe (" + mins + " phút)!", "Parked car saved (" + mins + "m timer)!"),
                            Toast.LENGTH_SHORT).show();
                    if (onUpdated != null) onUpdated.run();
                })
                .setNegativeButton(MapsI18n.t(activity, "Hủy", "Cancel"), null)
                .create();
        MapsWindowSecurity.secureDialog(activity, dlg);
        dlg.show();
    }

    /** Interactive dialog to edit or extend the timer on an already-saved parked car spot. */
    public static void showEditTimerDialog(final Activity activity, final Runnable onUpdated) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || !hasSpot(activity)) return;
        String[] labels = new String[] {
                MapsI18n.t(activity, "Đổi sang Không giới hạn (Bỏ hẹn giờ)", "Switch to Unlimited (No timer)"),
                MapsI18n.t(activity, "Gia hạn thêm +15 phút", "Extend by +15 minutes"),
                MapsI18n.t(activity, "Gia hạn thêm +30 phút", "Extend by +30 minutes"),
                MapsI18n.t(activity, "Gia hạn thêm +1 giờ", "Extend by +1 hour"),
                MapsI18n.t(activity, "Đặt lại thành 30 phút từ bây giờ", "Reset to 30 minutes from now"),
                MapsI18n.t(activity, "Đặt lại thành 1 giờ từ bây giờ", "Reset to 1 hour from now"),
                MapsI18n.t(activity, "Đặt lại thành 2 giờ từ bây giờ", "Reset to 2 hours from now"),
                MapsI18n.t(activity, "Nhập số phút tùy chỉnh…", "Set custom duration (minutes)…")
        };
        AlertDialog dlg = new AlertDialog.Builder(activity)
                .setTitle(MapsI18n.t(activity, "Sửa đồng hồ đỗ xe (" + hudBadge(activity) + ")",
                        "Edit Parked-Car Timer (" + hudBadge(activity) + ")"))
                .setItems(labels, (d, which) -> {
                    switch (which) {
                        case 0:
                            updateTimerMinutes(activity, 0);
                            break;
                        case 1:
                            extendTimerMinutes(activity, 15);
                            break;
                        case 2:
                            extendTimerMinutes(activity, 30);
                            break;
                        case 3:
                            extendTimerMinutes(activity, 60);
                            break;
                        case 4:
                            updateTimerMinutes(activity, 30);
                            break;
                        case 5:
                            updateTimerMinutes(activity, 60);
                            break;
                        case 6:
                            updateTimerMinutes(activity, 120);
                            break;
                        case 7:
                            showCustomMinutesPrompt(activity, false, 0.0, 0.0, onUpdated);
                            return;
                        default:
                            return;
                    }
                    Toast.makeText(activity,
                            MapsI18n.t(activity, "Đã cập nhật đồng hồ đỗ xe (" + hudBadge(activity) + ")",
                                    "Updated parking timer (" + hudBadge(activity) + ")"),
                            Toast.LENGTH_SHORT).show();
                    if (onUpdated != null) onUpdated.run();
                })
                .setNegativeButton(MapsI18n.t(activity, "Đóng", "Close"), null)
                .create();
        MapsWindowSecurity.secureDialog(activity, dlg);
        dlg.show();
    }

    private static void showCustomMinutesPrompt(final Activity activity, final boolean createNew,
            final double lat, final double lng, final Runnable onUpdated) {
        final EditText input = new EditText(activity);
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        input.setHint(MapsI18n.t(activity, "Số phút (0 = Không giới hạn, tối đa 1440)", "Minutes (0 = Unlimited, max 1440)"));
        AlertDialog dlg = new AlertDialog.Builder(activity)
                .setTitle(MapsI18n.t(activity, "Thời gian đỗ xe tùy chỉnh", "Custom Parking Timer"))
                .setView(input)
                .setPositiveButton(MapsI18n.t(activity, "Lưu", "Save"), (d, w) -> {
                    int mins = 0;
                    try {
                        String raw = input.getText() != null ? input.getText().toString().trim() : "";
                        if (!raw.isEmpty()) mins = Integer.parseInt(raw);
                    } catch (Throwable ignored) {
                        mins = 0;
                    }
                    int clamped = clampTimerMinutes(mins);
                    if (createNew) {
                        saveSpot(activity, lat, lng, "", clamped);
                    } else {
                        updateTimerMinutes(activity, clamped);
                    }
                    Toast.makeText(activity,
                            clamped == 0
                                    ? MapsI18n.t(activity, "Đã đặt đỗ xe Không giới hạn!", "Parking timer set to Unlimited!")
                                    : MapsI18n.t(activity, "Đã đặt đồng hồ đỗ xe " + clamped + " phút!", "Parking timer set to " + clamped + "m!"),
                            Toast.LENGTH_SHORT).show();
                    if (onUpdated != null) onUpdated.run();
                })
                .setNegativeButton(MapsI18n.t(activity, "Hủy", "Cancel"), null)
                .create();
        MapsWindowSecurity.secureDialog(activity, dlg);
        dlg.show();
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
