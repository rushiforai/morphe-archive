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
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.location.Location;
import android.os.Build;
import android.os.PersistableBundle;
import android.util.TypedValue;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.lang.ref.WeakReference;
import java.util.Locale;

/**
 * 100% offline high-contrast Emergency SOS Coordinate Card.
 * Displays large readable Lat/Lng, DMS, Google Plus Code, Altitude, Accuracy, and live Battery %,
 * warns explicitly if Virtual GPS spoofing is active, and offers 1-tap Copy or SMS/App Share.
 * Protected against MapsAppLock / MapsPrivacyShield bypass via FLAG_SECURE & automatic dismissal.
 */
public final class MapsSosCard {
    private static WeakReference<AlertDialog> activeDialog = new WeakReference<>(null);

    private MapsSosCard() {}

    public static boolean isEnabled() {
        return ZaxorMapsPrefs.emergencySosPatched() && !ZaxorMapsPrefs.isMasterPaused();
    }

    public static void dismissDialog() {
        AlertDialog dlg = activeDialog.get();
        activeDialog = new WeakReference<>(null);
        if (dlg != null) {
            try {
                if (dlg.isShowing()) dlg.dismiss();
            } catch (Throwable ignored) {}
        }
    }

    /** Formats a clean plain-text SOS location message (zero network needed; unit-tested directly). */
    public static String formatSosPayload(
            double lat, double lng, double altMeters, float accMeters,
            int batteryPct, boolean virtualActive, boolean vi) {
        if (!MapsParkingSpot.isValidLatLng(lat, lng)) return "";
        String coords = String.format(Locale.US, "%.6f, %.6f", lat, lng);
        String dms = MapsCoordToolkit.formatDms(lat, lng);
        String plus = MapsCoordToolkit.encodePlusCode(lat, lng);
        String gmaps = String.format(Locale.US, "https://maps.google.com/?q=%.6f,%.6f", lat, lng);
        StringBuilder sb = new StringBuilder();
        sb.append(vi ? "[VỊ TRÍ KHẨN CẤP - SOS]\n" : "[EMERGENCY SOS LOCATION]\n");
        if (virtualActive) {
            sb.append(vi
                    ? "(!) Lưu ý: GPS Ảo đang bật — tọa độ dưới đây có thể bị làm nhiễu/ảo!\n"
                    : "(!) Warning: Virtual GPS is active — coordinates below may be masked/spoofed!\n");
        }
        sb.append(vi ? "Tọa độ: " : "Coords: ").append(coords).append('\n');
        sb.append("DMS: ").append(dms).append('\n');
        if (!plus.isEmpty()) sb.append("Plus Code: ").append(plus).append('\n');
        if (Double.isFinite(altMeters) && altMeters > -500.0 && altMeters < 10_000.0) {
            sb.append(vi ? "Độ cao: " : "Altitude: ").append(Math.round(altMeters)).append(" m\n");
        }
        if (Float.isFinite(accMeters) && accMeters > 0f) {
            sb.append(vi ? "Sai số GPS: ±" : "Accuracy: ±").append(Math.round(accMeters)).append(" m\n");
        }
        if (batteryPct >= 0 && batteryPct <= 100) {
            sb.append(vi ? "Pin máy: " : "Battery: ").append(batteryPct).append("%\n");
        }
        sb.append("Maps: ").append(gmaps);
        return sb.toString();
    }

    public static void show(final Activity activity, Location loc) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()
                || MapsAppLock.isLockedOrUnauthenticated(activity) || !isEnabled()) {
            return;
        }
        boolean vi = MapsI18n.isVietnamese(activity);
        if (loc == null || !MapsParkingSpot.isValidLatLng(loc.getLatitude(), loc.getLongitude())) {
            loc = MapsLiveHud.resolveBestKnownLocation(activity);
        }
        if (loc == null || !MapsParkingSpot.isValidLatLng(loc.getLatitude(), loc.getLongitude())) {
            Toast.makeText(activity,
                    vi ? "Chưa có tín hiệu GPS — hãy bật GPS ngoài trời" : "No GPS fix available yet",
                    Toast.LENGTH_LONG).show();
            return;
        }
        final double lat = loc.getLatitude();
        final double lng = loc.getLongitude();
        final double alt = loc.hasAltitude() ? loc.getAltitude() : Double.NaN;
        final float acc = loc.hasAccuracy() ? loc.getAccuracy() : -1f;
        final int bat = MapsThermalShield.readLiveBatteryPercent(activity);
        final boolean virtualActive = MapsVirtualLocation.isActive();
        final String payload = formatSosPayload(lat, lng, alt, acc, bat, virtualActive, vi);

        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = Math.round(20 * activity.getResources().getDisplayMetrics().density);
        box.setPadding(pad, pad, pad, pad / 2);

        TextView bigCoords = new TextView(activity);
        bigCoords.setText(String.format(Locale.US, "%.6f, %.6f", lat, lng));
        bigCoords.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        bigCoords.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        bigCoords.setTextColor(0xFFFF5252);
        bigCoords.setTextIsSelectable(true);
        box.addView(bigCoords);

        TextView details = new TextView(activity);
        details.setText("\n" + payload);
        details.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        details.setTextIsSelectable(true);
        box.addView(details);

        ScrollView sv = new ScrollView(activity);
        sv.addView(box);

        dismissDialog();
        ZaxorMapsPrefs.recordHit("sos_card.opened");
        AlertDialog dlg = new AlertDialog.Builder(activity)
                .setTitle(vi ? "Thẻ Tọa Độ Khẩn Cấp (SOS)" : "Emergency SOS Coordinate Card")
                .setView(sv)
                .setPositiveButton(vi ? "Chia sẻ SMS / App" : "Share via SMS / App", (d, w) -> {
                    if (MapsAppLock.isLockedOrUnauthenticated(activity)) return;
                    try {
                        Intent send = new Intent(Intent.ACTION_SEND);
                        send.setType("text/plain");
                        send.putExtra(Intent.EXTRA_TEXT, payload);
                        activity.startActivity(Intent.createChooser(send, vi ? "Chia sẻ vị trí SOS" : "Share SOS location"));
                    } catch (Throwable ignored) {
                        Toast.makeText(activity,
                                vi ? "Không tìm thấy ứng dụng chia sẻ" : "No sharing app available",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNeutralButton(vi ? "Sao chép" : "Copy", (d, w) -> {
                    if (MapsAppLock.isLockedOrUnauthenticated(activity)) return;
                    try {
                        ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
                        if (cm != null) {
                            ClipData clip = ClipData.newPlainText("Zaxor SOS Location", payload);
                            if (Build.VERSION.SDK_INT >= 24) {
                                PersistableBundle extras = new PersistableBundle();
                                extras.putBoolean("android.content.extra.IS_SENSITIVE", true);
                                clip.getDescription().setExtras(extras);
                            }
                            cm.setPrimaryClip(clip);
                            Toast.makeText(activity,
                                    vi ? "Đã sao chép tọa độ SOS" : "SOS coordinates copied",
                                    Toast.LENGTH_SHORT).show();
                        }
                    } catch (Throwable ignored) {}
                })
                .setNegativeButton(vi ? "Đóng" : "Close", null)
                .create();
        MapsWindowSecurity.secureDialog(activity, dlg);
        activeDialog = new WeakReference<>(dlg);
        dlg.show();
    }
}
