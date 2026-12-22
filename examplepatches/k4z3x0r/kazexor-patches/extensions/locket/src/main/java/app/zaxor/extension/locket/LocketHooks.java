/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketHooks.java
// Java / Android API 26+ / Static DEX bytecode hook entrypoints for Locket 2.6.0 native runtime

package app.zaxor.extension.locket;

import android.app.Activity;
import android.app.Notification;
import android.app.NotificationManager;
import android.content.Context;
import android.graphics.Bitmap;
import android.media.MediaActionSound;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.util.Calendar;
import java.util.Map;

import app.zaxor.aurora.AuroraHookHealth;

public final class LocketHooks {

    private static final Map<Integer, Long> widgetUpdates = new java.util.HashMap<>();

    private LocketHooks() {}

    public static void onApplicationCreate(Context ctx) {
        LocketSettings.init(ctx);
        LocketRuntime.install(ctx);
        AuroraHookHealth.recordHookHit("locket_app_boot");
    }

    public static void markApplied(String featureId) {
        LocketSettings.markApplied(featureId);
    }

    public static boolean isFeatureActive(String featureId) {
        return LocketSettings.isActiveById(featureId);
    }

    public static boolean shouldBlockAds() {
        boolean active = LocketSettings.isActive(LocketPatchFeature.AD_SHIELD);
        if (active) AuroraHookHealth.recordHookHit("locket_ad_shield");
        return active;
    }

    public static boolean shouldBlockTelemetry() {
        boolean active = LocketSettings.isActive(LocketPatchFeature.TELEMETRY_SHIELD);
        if (active) AuroraHookHealth.recordHookHit("locket_telemetry_shield");
        return active;
    }

    public static boolean shouldBypassSslPinning() {
        boolean active = LocketSettings.isActive(LocketPatchFeature.TLS_INTEGRITY);
        if (active) AuroraHookHealth.recordHookHit("locket_tls_bypass");
        return active;
    }

    public static boolean shouldSkipDailyReminder() {
        if (LocketSettings.isActive(LocketPatchFeature.FRIEND_DND)) {
            if (isWithinQuietHours(Calendar.getInstance().get(Calendar.HOUR_OF_DAY))) {
                AuroraHookHealth.recordHookHit("locket_quiet_dnd");
                return true;
            }
        }
        return LocketSettings.isActive(LocketPatchFeature.GOLD_SUITE);
    }

    public static boolean isWithinQuietHours(int hourOfDay) {
        int start = LocketSettings.getDndStartHour();
        int end = LocketSettings.getDndEndHour();
        if (start == end) return false;
        if (start < end) {
            return hourOfDay >= start && hourOfDay < end;
        }
        return hourOfDay >= start || hourOfDay < end;
    }

    public static void onProfileContent() {
        LocketProfileEntry.schedule();
    }

    public static void updateWidget(android.appwidget.AppWidgetManager manager, int id, android.widget.RemoteViews views) {
        if (views == null) {
            manager.updateAppWidget(id, (android.widget.RemoteViews) null);
            return;
        }
        if (LocketSettings.isActive(LocketPatchFeature.WIDGET_PRIVACY)) {
            throttleWidget(id, false, 0);
            android.widget.RemoteViews placeholder = new android.widget.RemoteViews("android", android.R.layout.simple_list_item_1);
            placeholder.setTextViewText(android.R.id.text1, "Locket");
            placeholder.setTextColor(android.R.id.text1, android.graphics.Color.WHITE);
            placeholder.setInt(android.R.id.text1, "setBackgroundColor", android.graphics.Color.BLACK);
            manager.updateAppWidget(id, placeholder);
            return;
        }
        Context context = LocketSettings.getAppContext();
        android.os.PowerManager power = context != null && LocketSettings.isActive(LocketPatchFeature.WIDGET_BATTERY)
                ? context.getSystemService(android.os.PowerManager.class) : null;
        if (!throttleWidget(id, power != null && power.isPowerSaveMode(), android.os.SystemClock.elapsedRealtime())) {
            manager.updateAppWidget(id, views);
        }
    }

    static synchronized boolean throttleWidget(int id, boolean saving, long now) {
        if (!saving || !LocketSettings.isActive(LocketPatchFeature.WIDGET_BATTERY)) {
            widgetUpdates.remove(id);
            return false;
        }
        Long previous = widgetUpdates.get(id);
        if (previous != null && now >= previous && now - previous < LocketSettings.getWidgetIntervalMinutes() * 60000L) {
            return true;
        }
        if (widgetUpdates.size() >= 256) widgetUpdates.clear();
        widgetUpdates.put(id, now);
        return false;
    }

    public static void playMediaSoundIfAllowed(MediaActionSound sound, int soundName) {
        if (sound == null) return;
        if (LocketSettings.isActive(LocketPatchFeature.SILENT_SHUTTER)) {
            AuroraHookHealth.recordHookHit("locket_silent_shutter");
            return;
        }
        sound.play(soundName);
    }

    public static int resolveJpegQuality(int stockQuality) {
        if (LocketSettings.isActive(LocketPatchFeature.HQ_MEDIA)) {
            AuroraHookHealth.recordHookHit("locket_hq_jpeg");
            return LocketSettings.getJpegQualityPct();
        }
        return stockQuality;
    }

    public static Notification filterNotification(Notification notification) {
        if (notification == null) return null;
        if (notification.visibility == Notification.VISIBILITY_PUBLIC
                && LocketSettings.isActive(LocketPatchFeature.RECENTS_PUSH)) {
            notification.visibility = Notification.VISIBILITY_PRIVATE;
            AuroraHookHealth.recordHookHit("locket_push_privacy");
        }
        return notification;
    }

    public static String resolveUiFlag(String key, String stockValue) {
        if (key == null || LocketSettings.isMasterPaused()) return stockValue;
        switch (key) {
            case "android_camera_settle_wait":
                if (LocketSettings.isActive(LocketPatchFeature.FAST_SHUTTER)) return "false";
                break;
            case "android_orientation_rotation_enabled":
                if (LocketSettings.isActive(LocketPatchFeature.LANDSCAPE_POCKET)) return "true";
                break;
            case "android_catch_up_enabled":
                if (LocketSettings.isActive(LocketPatchFeature.CATCHUP_REWIND)) return "true";
                break;
            case "android_music_caption_send_enabled":
                if (LocketSettings.isActive(LocketPatchFeature.CAPTIONS_OVERLAYS)) return "true";
                break;
            case "android_standalone_ultrawide_enabled":
                if (LocketSettings.isActive(LocketPatchFeature.ZOOM_BAR)) return "true";
                break;
            case "android_user_data_export_enabled":
                if (LocketSettings.isActive(LocketPatchFeature.CLEAN_SAVE)) return "true";
                break;
            case "quick_reaction_params":
                if (LocketSettings.isActive(LocketPatchFeature.QUICK_REACTIONS)) return reactionConfig(stockValue);
                break;
            default:
                break;
        }
        if (!LocketSettings.supportsUiFlag(key) || !LocketSettings.isActive(LocketPatchFeature.FLAG_LAB)) {
            return stockValue;
        }
        String value = LocketSettings.getRemoteFlagOverrides().get(key);
        return "true".equals(value) || "false".equals(value) ? value : stockValue;
    }

    private static String reactionConfig(String stock) {
        String csv = LocketSettings.getQuickReactions();
        if (!LocketSettings.validReactions(csv) || stock == null || stock.length() > 32768) return stock;
        try {
            org.json.JSONObject config = new org.json.JSONObject(stock);
            if (config.optJSONArray("default_reactions") == null) return stock;
            config.put("default_reactions", new org.json.JSONArray(LocketCameraStudioEngine.parseQuickReactions(csv)));
            String result = config.toString();
            return result.length() <= 32768 ? result : stock;
        } catch (org.json.JSONException malformed) {
            return stock;
        }
    }

    public static boolean overrideRemoteBoolean(String key, boolean stockValue) {
        if (key == null) return stockValue;
        if (LocketSettings.supportsUiFlag(key) && LocketSettings.isActive(LocketPatchFeature.FLAG_LAB)) {
            Map<String, String> overrides = LocketSettings.getRemoteFlagOverrides();
            String raw = overrides.get(key);
            if ("true".equalsIgnoreCase(raw)) return true;
            if ("false".equalsIgnoreCase(raw)) return false;
        }
        if (LocketSettings.isActive(LocketPatchFeature.AD_SHIELD)
                && key.contains("ads_enabled")) {
            return false;
        }
        if (LocketSettings.isActive(LocketPatchFeature.UPDATE_BYPASS)
                && (key.contains("force_update") || key.contains("min_version"))) {
            return false;
        }
        if (LocketSettings.isActive(LocketPatchFeature.EMAIL_LOGIN)
                && key.contains("email_login")) {
            return true;
        }
        if (LocketSettings.isActive(LocketPatchFeature.GOLD_SUITE)
                && (key.contains("gold") || key.contains("celebrity"))) {
            return true;
        }
        if (LocketSettings.isActive(LocketPatchFeature.CAPTIONS_OVERLAYS)
                && (key.contains("overlay") || key.contains("caption"))) {
            return true;
        }
        if (LocketSettings.isActive(LocketPatchFeature.CATCHUP_REWIND)
                && (key.contains("catch_up") || key.contains("rewind"))) {
            return true;
        }
        return stockValue;
    }

    public static String overrideRemoteString(String key, String stockValue) {
        if (key == null) return stockValue;
        if (LocketSettings.supportsUiFlag(key) && LocketSettings.isActive(LocketPatchFeature.FLAG_LAB)) {
            Map<String, String> overrides = LocketSettings.getRemoteFlagOverrides();
            if (overrides.containsKey(key)) {
                return overrides.get(key);
            }
        }
        return stockValue;
    }

    public static boolean shouldKeepDeletedHistory() {
        return LocketSettings.isActive(LocketPatchFeature.RECALL_VAULT);
    }

    public static boolean shouldEnableGhostMode() {
        return LocketSettings.isActive(LocketPatchFeature.GHOST_MODE);
    }

    public static boolean compressBitmapWithPolicy(
            Bitmap bitmap,
            Bitmap.CompressFormat format,
            int quality,
            OutputStream out
    ) {
        if (bitmap == null || format == null || out == null) return false;
        int effectiveQuality = (format == Bitmap.CompressFormat.JPEG)
                ? resolveJpegQuality(quality)
                : quality;
        if (format == Bitmap.CompressFormat.JPEG
                && LocketSettings.isActive(LocketPatchFeature.EXIF_SCRUBBER)) {
            try {
                ByteArrayOutputStream buf = new ByteArrayOutputStream();
                boolean ok = bitmap.compress(format, effectiveQuality, buf);
                if (ok) {
                    byte[] cleaned = LocketCameraStudioEngine.stripJpegMetadata(buf.toByteArray());
                    out.write(cleaned);
                    AuroraHookHealth.recordHookHit("locket_exif_scrub");
                    return true;
                }
            } catch (Throwable ignored) {
            }
        }
        return bitmap.compress(format, effectiveQuality, out);
    }

    public static boolean performHapticIfAllowed(View view, int feedbackConstant) {
        if (view == null) return false;
        if (LocketSettings.isActive(LocketPatchFeature.REFRESH_AWAKE)) {
            AuroraHookHealth.recordHookHit("locket_mute_haptics");
            return false;
        }
        return view.performHapticFeedback(feedbackConstant);
    }

    public static boolean performHapticIfAllowed(View view, int feedbackConstant, int flags) {
        if (view == null) return false;
        if (LocketSettings.isActive(LocketPatchFeature.REFRESH_AWAKE)) {
            AuroraHookHealth.recordHookHit("locket_mute_haptics");
            return false;
        }
        return view.performHapticFeedback(feedbackConstant, flags);
    }

    public static void notifyFiltered(NotificationManager nm, int id, Notification notification) {
        if (nm == null || notification == null) return;
        if (shouldSuppressNotificationNow()) return;
        nm.notify(id, filterNotification(notification));
    }

    public static void notifyFiltered(NotificationManager nm, String tag, int id, Notification notification) {
        if (nm == null || notification == null) return;
        if (shouldSuppressNotificationNow()) return;
        nm.notify(tag, id, filterNotification(notification));
    }

    private static boolean shouldSuppressNotificationNow() {
        if (LocketSettings.isActive(LocketPatchFeature.FRIEND_DND)
                && isWithinQuietHours(Calendar.getInstance().get(Calendar.HOUR_OF_DAY))) {
            AuroraHookHealth.recordHookHit("locket_dnd_suppress");
            return true;
        }
        return false;
    }

    public static boolean onDispatchKeyEvent(Activity activity, KeyEvent event) {
        if (activity == null || event == null) return false;
        if (!LocketSettings.isActive(LocketPatchFeature.VOLUME_TIMER)) return false;
        int code = event.getKeyCode();
        if (code == KeyEvent.KEYCODE_VOLUME_UP || code == KeyEvent.KEYCODE_VOLUME_DOWN) {
            if (event.getAction() == KeyEvent.ACTION_DOWN && event.getRepeatCount() == 0) {
                AuroraHookHealth.recordHookHit("locket_volume_shutter");
                LocketViewfinderOverlay.triggerSelfTimerCountdown(activity, 3);
            }
            return true;
        }
        return false;
    }

    public static boolean onDispatchTouchEvent(Activity activity, MotionEvent event) {
        if (activity == null || event == null) return false;
        if (LocketSettings.isActive(LocketPatchFeature.LANDSCAPE_POCKET)
                && LocketViewfinderOverlay.isPocketLockActive()) {
            AuroraHookHealth.recordHookHit("locket_pocket_lock");
            return true;
        }
        return false;
    }
}
