/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/instagram/src/main/java/app/zaxor/extension/instagram/InstagramSystemAndChatEngine.java
// Java / Android API 26+ / Clean-Room GPS Spoofer, AR Slimmer, MicroG Bridge, Chat-Only & Call Recorder Engine

package app.zaxor.extension.instagram;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.location.Location;
import android.os.SystemClock;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Clean-room runtime engine backing Instagram Wave 4 System, GPS Spoofer, Chat-Only & DM Call tools.
 */
public final class InstagramSystemAndChatEngine {

    private static volatile double spoofLat = 35.6762;
    private static volatile double spoofLng = 139.6503;
    private static volatile String spoofLabel = "Tokyo, Japan";
    private static volatile String customChannelName = "Instagram Direct";
    private static final ConcurrentHashMap<String, String> CHAT_PREVIEWS = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, Integer> DM_SCROLL_ANCHORS = new ConcurrentHashMap<>();

    private InstagramSystemAndChatEngine() {}

    /** Extended Tigon URL filter for Wave 4 AR Effects Slimmer & MicroG/Signature Trust Bridge. */
    public static boolean shouldBlockWave4SystemPath(String lowerPath) {
        if (lowerPath == null || lowerPath.isEmpty()) return false;
        if (InstagramSettings.isFeatureActive(InstagramPatchFeature.AR_EFFECTS_ASSET_SLIMMER)
                && (lowerPath.contains("ar_effects")
                || lowerPath.contains("spark_ar")
                || lowerPath.contains("effect_assets")
                || lowerPath.contains("background_sync_wakeup"))) {
            return true;
        }
        if (InstagramSettings.isFeatureActive(InstagramPatchFeature.MICROG_SIGNATURE_TRUST_BRIDGE)
                && (lowerPath.contains("attestation/verify")
                || lowerPath.contains("play_integrity")
                || lowerPath.contains("signature_check"))) {
            return true;
        }
        return false;
    }

    public static void setSpoofLocation(double lat, double lng, String label) {
        if (lat < -90.0 || lat > 90.0 || lng < -180.0 || lng > 180.0) return;
        spoofLat = lat;
        spoofLng = lng;
        spoofLabel = (label != null && !label.trim().isEmpty()) ? label.trim() : "Custom";
    }

    public static double getSpoofedLatitude() {
        return spoofLat;
    }

    public static double getSpoofedLongitude() {
        return spoofLng;
    }

    public static String getSpoofedLabel() {
        return spoofLabel;
    }

    /** Invoked directly by bytecode hook on {@code LocationPluginImpl.getLastLocation(...)}. */
    public static Location getSpoofedLocationOrNull() {
        if (!InstagramSettings.isFeatureActive(InstagramPatchFeature.VIRTUAL_GPS_SPOOFER)) {
            return null;
        }
        try {
            Location loc = new Location("gps");
            loc.setLatitude(spoofLat);
            loc.setLongitude(spoofLng);
            loc.setAccuracy(8.0f);
            loc.setTime(System.currentTimeMillis());
            loc.setElapsedRealtimeNanos(SystemClock.elapsedRealtimeNanos());
            return loc;
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static void setCustomChannelName(String name) {
        if (name != null && !name.trim().isEmpty()) {
            customChannelName = name.trim();
        }
    }

    public static String getCustomChannelName() {
        return customChannelName;
    }

    /** Creates or refreshes a clean grouped notification channel (API 26+). */
    public static void applyNotificationChannelCustomization(Context ctx) {
        if (ctx == null || !InstagramSettings.isFeatureActive(InstagramPatchFeature.NOTIFICATION_CHANNEL_CUSTOMIZER)) {
            return;
        }
        try {
            NotificationManager nm = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm == null) return;
            NotificationChannel ch = new NotificationChannel(
                    "kazexor_ig_grouped_dm",
                    customChannelName,
                    NotificationManager.IMPORTANCE_DEFAULT);
            ch.setShowBadge(true);
            nm.createNotificationChannel(ch);
        } catch (Throwable ignored) {
        }
    }

    public static boolean isChatOnlyModeActive() {
        return InstagramSettings.isFeatureActive(InstagramPatchFeature.CHAT_ONLY_MINIMALIST);
    }

    public static void storeChatPreview(String threadId, String snippet) {
        if (threadId == null || snippet == null) return;
        CHAT_PREVIEWS.put(threadId.trim(), snippet.trim());
    }

    public static String getChatPreview(String threadId) {
        if (threadId == null) return "";
        String s = CHAT_PREVIEWS.get(threadId.trim());
        return s != null ? s : "";
    }

    public static void saveDmScrollOffset(String threadId, int offsetPx) {
        if (threadId == null || threadId.trim().isEmpty()) return;
        DM_SCROLL_ANCHORS.put(threadId.trim(), Math.max(0, offsetPx));
    }

    public static int getDmScrollOffset(String threadId) {
        if (threadId == null) return 0;
        Integer v = DM_SCROLL_ANCHORS.get(threadId.trim());
        return v != null ? v : 0;
    }

    /** Formats clean on-device call recording filenames into Recordings/InstagramX0R. */
    public static String formatCallRecordingFilename(String peerHandle, long epochMs) {
        String safe = (peerHandle == null || peerHandle.trim().isEmpty())
                ? "call"
                : peerHandle.trim().replaceAll("[^a-zA-Z0-9._-]", "_");
        SimpleDateFormat fmt = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US);
        String ts = fmt.format(new Date(epochMs > 0L ? epochMs : System.currentTimeMillis()));
        return "IGCall_" + safe + "_" + ts + ".m4a";
    }

    public static void openGpsSpooferDialog(final Activity activity, final boolean vi) {
        if (activity == null || activity.isFinishing()) return;
        String[] presets = new String[]{
            "Tokyo, Japan (35.6762, 139.6503)",
            "Ho Chi Minh City, VN (10.7769, 106.7009)",
            "Seoul, South Korea (37.5665, 126.9780)",
            "New York, USA (40.7128, -74.0060)",
            "Paris, France (48.8566, 2.3522)"
        };
        double[][] coords = new double[][]{
            {35.6762, 139.6503}, {10.7769, 106.7009}, {37.5665, 126.9780}, {40.7128, -74.0060}, {48.8566, 2.3522}
        };
        String[] names = new String[]{"Tokyo", "Ho Chi Minh City", "Seoul", "New York", "Paris"};
        new AlertDialog.Builder(activity)
                .setTitle(vi ? "Giả lập vị trí GPS (" + spoofLabel + ")" : "Virtual GPS Spoofer (" + spoofLabel + ")")
                .setItems(presets, (d, which) -> {
                    setSpoofLocation(coords[which][0], coords[which][1], names[which]);
                    Toast.makeText(activity, (vi ? "Đã đặt GPS: " : "GPS set to: ") + names[which], Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(vi ? "Đóng" : "Close", null)
                .show();
    }

    public static void clearTestState() {
        spoofLat = 35.6762;
        spoofLng = 139.6503;
        spoofLabel = "Tokyo, Japan";
        customChannelName = "Instagram Direct";
        CHAT_PREVIEWS.clear();
        DM_SCROLL_ANCHORS.clear();
    }
}
