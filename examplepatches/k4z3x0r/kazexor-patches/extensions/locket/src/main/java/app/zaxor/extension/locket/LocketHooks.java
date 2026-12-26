/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketHooks.java
// Java / Android API 26+ / Static DEX bytecode hook entrypoints for Locket 2.6.0 native runtime

package app.zaxor.extension.locket;

import java.util.regex.Pattern;
import java.util.regex.Matcher;
import java.lang.ref.WeakReference;
import android.app.Activity;
import android.app.Notification;
import android.app.NotificationManager;
import android.content.Context;
import android.graphics.Bitmap;
import android.media.MediaActionSound;
import android.net.Uri;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;

import java.io.File;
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

    public static Uri videoUploadUri(File file) {
        return mediaUploadUri(file, LocketPatchFeature.VIDEO_UPLOAD_SIZE);
    }

    public static Uri photoUploadUri(File file) {
        if (presetEnabled(LocketSettings.UiFlag.KEEP_SENT)) {
            LocketSentPhoto.keep(LocketSettings.appContext(), file);
        }
        return mediaUploadUri(file, LocketPatchFeature.PHOTO_UPLOAD_SIZE);
    }

    private static Uri mediaUploadUri(File file, LocketPatchFeature feature) {
        Uri uri = Uri.fromFile(file);
        if (!LocketSettings.isActive(feature)) return uri;
        Activity owner = LocketRuntime.foregroundActivity();
        if (owner == null || owner instanceof LocketSettingsActivity) return uri;
        try {
            long bytes = file.length();
            if (bytes > 0) owner.runOnUiThread(() -> {
                if (LocketRuntime.foregroundActivity() != owner || owner.isFinishing() || owner.isDestroyed()
                        || !LocketSettings.isActive(feature)) return;
                try {
                    String message = feature.getTitle() + " · "
                            + java.text.NumberFormat.getIntegerInstance().format(bytes) + " B";
                    android.widget.Toast.makeText(owner, message, android.widget.Toast.LENGTH_SHORT).show();
                } catch (RuntimeException noticeUnavailable) {
                    // A display failure cannot interrupt the native upload.
                }
            });
        } catch (RuntimeException sizeUnavailable) {
            // Keep the original URI when the length is unavailable.
        }
        return uri;
    }

    public static boolean shouldBlockPocketShutter(Object source) {
        if (!LocketPocketShutter.shouldBlock(source)) return false;
        AuroraHookHealth.recordHookHit("locket_pocket_shutter");
        return true;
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

    private static final String WIDGET_SCOPE_KEY = "app.zaxor.locket.localWidgetId";
    private static final ThreadLocal<Integer> WIDGET_SCOPE = new ThreadLocal<>();

    public static android.os.Bundle widgetOptionsWithId(android.appwidget.AppWidgetManager manager, int id) {
        android.os.Bundle original = manager.getAppWidgetOptions(id);
        if (original == null || id <= 0 || !LocketSettings.isActive(LocketPatchFeature.WIDGET_IMAGE_STYLE)) return original;
        android.os.Bundle local = new android.os.Bundle(original);
        local.putInt(WIDGET_SCOPE_KEY, id);
        return local;
    }

    public static void enterWidgetRender(android.os.Bundle options) {
        WIDGET_SCOPE.remove();
        if (options == null || !LocketSettings.isActive(LocketPatchFeature.WIDGET_IMAGE_STYLE)) return;
        int id = options.getInt(WIDGET_SCOPE_KEY, 0);
        if (id > 0) WIDGET_SCOPE.set(id);
    }

    public static void leaveWidgetRender() { WIDGET_SCOPE.remove(); }

    public static void setStyledWidgetBitmap(android.widget.RemoteViews views, int viewId, android.graphics.Bitmap bitmap) {
        android.graphics.Bitmap styled = bitmap;
        if (bitmap != null && LocketSettings.isActive(LocketPatchFeature.WIDGET_IMAGE_STYLE)
                && !LocketSettings.isActive(LocketPatchFeature.WIDGET_PRIVACY)) {
            Integer id = WIDGET_SCOPE.get();
            android.graphics.Bitmap frame = id == null ? null : LocketWidgetFrames.read(LocketSettings.getAppContext(), id);
            styled = LocketWidgetImageStyle.transform(bitmap, Calendar.getInstance().get(Calendar.HOUR_OF_DAY), frame);
        }
        views.setImageViewBitmap(viewId, styled);
    }

    public static void updateWidget(android.appwidget.AppWidgetManager manager, int id, android.widget.RemoteViews views) {
        if (views == null) {
            throttleWidget(id, false, 0);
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
        deliverWidget(id, power != null && power.isPowerSaveMode(), android.os.SystemClock.elapsedRealtime(),
                () -> manager.updateAppWidget(id, views));
    }

    static void deliverWidget(int id, boolean saving, long now, Runnable send) {
        if (throttleWidget(id, saving, now)) {
            android.util.Log.d("LocketWidget", "Widget update deferred by battery saver interval");
            return;
        }
        boolean delivered = false;
        try {
            send.run();
            delivered = true;
        } finally {
            if (!delivered && saving) {
                synchronized (LocketHooks.class) {
                    Long reserved = widgetUpdates.get(id);
                    if (reserved != null && reserved == now) widgetUpdates.remove(id);
                }
            }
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
        if (!LocketSettings.isActive(LocketPatchFeature.RECENTS_PUSH)
                || notification.visibility == Notification.VISIBILITY_SECRET
                || (notification.visibility == Notification.VISIBILITY_PRIVATE && notification.publicVersion == null)) {
            return notification;
        }
        // Never alter the object retained by the host for a later notification update.
        Notification copy;
        try {
            copy = notification.clone();
        } catch (RuntimeException invalidExtras) {
            // A custom Notification subclass may not support cloning. Use the framework wire format.
            android.os.Parcel parcel = android.os.Parcel.obtain();
            try {
                notification.writeToParcel(parcel, 0);
                parcel.setDataPosition(0);
                copy = Notification.CREATOR.createFromParcel(parcel);
            } catch (RuntimeException invalidParcel) {
                // An unreadable notification cannot safely be forwarded with a public preview.
                android.util.Log.w("LocketRuntime", "Unable to prepare private notification");
                return null;
            } finally {
                parcel.recycle();
            }
        }
        copy.visibility = Notification.VISIBILITY_PRIVATE;
        copy.publicVersion = null;
        AuroraHookHealth.recordHookHit("locket_push_privacy");
        return copy;
    }

    public static String resolveUiFlag(String key, String stockValue) {
        if (key == null || key.startsWith("local_") || LocketSettings.isMasterPaused()) return stockValue;
        // An explicit Lab choice takes priority. Clearing it restores the dedicated switch.
        if (LocketSettings.supportsUiFlag(key) && LocketSettings.isActive(LocketPatchFeature.FLAG_LAB)) {
            String value = LocketSettings.getRemoteFlagOverrides().get(key);
            if ("true".equals(value) || "false".equals(value)) return value;
        }
        switch (key) {
            case "rewarded_referrals_popup_config":
            case "feature_discovery_popup_config":
            case "birthday_feature_config":
            case "daily_reminder_config":
                return presetEnabled(LocketSettings.UiFlag.POPUPS_OFF) ? "" : stockValue;
            case "caption_interaction_tips_enabled":
                return presetEnabled(LocketSettings.UiFlag.POPUPS_OFF) ? "false" : stockValue;
            case "android_store_review_send":
                return presetEnabled(LocketSettings.UiFlag.REVIEW_OFF) ? "0" : stockValue;
            case "android_friends_cache_threshold_ms":
            case "android_profile_cache_max_stale_ms":
                if (!presetEnabled(LocketSettings.UiFlag.FRESH_CACHE)) return stockValue;
                long limit = key.equals("android_friends_cache_threshold_ms") ? 3_600_000L : 21_600_000L;
                return boundedConfig(stockValue, limit, true, false);
            case "android_history_manager_v4_page_size":
            case "android_history_manager_max_window_size":
                if (!presetEnabled(LocketSettings.UiFlag.HISTORY_SIZE)) return stockValue;
                boolean page = key.equals("android_history_manager_v4_page_size");
                return boundedConfig(stockValue, page ? 36 : 750, false, !page);
            case "android_upload_thumbnail_image_quality":
                if (!presetEnabled(LocketSettings.UiFlag.THUMBNAIL_QUALITY)) return stockValue;
                if (stockValue == null) return "0.95";
                try {
                    double quality = Double.parseDouble(stockValue);
                    return quality >= 0 && quality < 0.95 ? "0.95" : stockValue;
                } catch (NumberFormatException invalid) {
                    return stockValue;
                }
            case "websocket_groups_heartbeat_interval":
                return presetEnabled(LocketSettings.UiFlag.GROUPS_HEARTBEAT) ? "300" : stockValue;
            case "android_qr_code_config":
                return presetEnabled(LocketSettings.UiFlag.QR_SCANNER)
                        ? "{\"profile_enabled\":true,\"scanning_enabled\":true}" : stockValue;
            case "android_history_share_config":
                return presetEnabled(LocketSettings.UiFlag.ALL_SHARE) ? shareConfig(stockValue) : stockValue;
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
        return stockValue;
    }

    private static boolean presetEnabled(LocketSettings.UiFlag preset) {
        return LocketSettings.preset(preset);
    }

    private static final String[] SHARE_TARGETS = {"Messages", "WhatsApp", "Messenger", "Telegram", "Zalo",
            "Line", "KakaoTalk", "InstagramDirectMessages", "InstagramStories", "SnapchatMessages"};

    // Keeps the server's link type and labels; only the destination list changes.
    private static String shareConfig(String stock) {
        org.json.JSONObject config;
        try {
            config = stock == null ? new org.json.JSONObject() : new org.json.JSONObject(stock);
        } catch (org.json.JSONException malformed) {
            config = new org.json.JSONObject();
        }
        try {
            return config.put("destinations", new org.json.JSONArray(java.util.Arrays.asList(SHARE_TARGETS)))
                    .toString();
        } catch (org.json.JSONException impossible) {
            return stock;
        }
    }

    private static String boundedConfig(String stock, long limit, boolean ceiling, boolean decimal) {
        if (stock == null) return Long.toString(limit);
        try {
            double value = decimal ? Double.parseDouble(stock) : Long.parseLong(stock);
            if (!Double.isFinite(value) || value < 0) return stock;
            boolean adjust = ceiling ? value > limit : value < limit;
            return adjust ? Long.toString(limit) : stock;
        } catch (NumberFormatException invalid) {
            return stock;
        }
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
        if (key == null || key.startsWith("local_")) return stockValue;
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
        if (key == null || key.startsWith("local_")) return stockValue;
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

    private static final Pattern CAMERA_ZOOM =
            Pattern.compile("CameraZoom\\(minimum=([0-9.]+), maximum=([0-9.]+), ratio=([0-9.]+)\\)");
    private static WeakReference<Object> zoomCamera = new WeakReference<>(null);
    private static String zoomSetter;
    private static float zoomMin, zoomMax, zoomRatio;

    public static void attachZoomCamera(Object camera, String setter) {
        if (zoomCamera.get() != camera) zoomRatio = 0f;
        zoomCamera = new WeakReference<>(camera);
        // "setter" or "setter,cameraField,controlGetter,torchMethod"
        String[] names = String.valueOf(setter).split(",");
        zoomSetter = names[0];
        torchNames = names;
    }

    private static String[] torchNames;

    public static void detachZoomCamera() {
        zoomCamera.clear();
        zoomRatio = 0f;
    }

    /** Reads the range and ratio the host just computed; its data class text survives renaming. */
    public static void zoomState(Object zoom) {
        LocketTorch.follow(zoomCamera.get(), torchNames);
        if (!LocketSettings.isActive(LocketPatchFeature.VOLUME_ZOOM)) return;
        Matcher match = CAMERA_ZOOM.matcher(String.valueOf(zoom));
        if (!match.matches()) return;
        zoomMin = Float.parseFloat(match.group(1));
        zoomMax = Float.parseFloat(match.group(2));
        zoomRatio = Float.parseFloat(match.group(3));
    }

    private static boolean zoomByVolumeKey(KeyEvent event) {
        int code = event.getKeyCode();
        if (code != KeyEvent.KEYCODE_VOLUME_UP && code != KeyEvent.KEYCODE_VOLUME_DOWN) return false;
        Object camera = zoomCamera.get();
        if (camera == null || zoomRatio <= 0f || !LocketSettings.isActive(LocketPatchFeature.VOLUME_ZOOM)) return false;
        if (event.getAction() != KeyEvent.ACTION_DOWN) return true;
        float step = code == KeyEvent.KEYCODE_VOLUME_UP ? 1.15f : 1f / 1.15f;
        float next = Math.max(zoomMin, Math.min(zoomMax, zoomRatio * step));
        try {
            camera.getClass().getMethod(zoomSetter, float.class, boolean.class).invoke(camera, next, false);
        } catch (ReflectiveOperationException unavailable) {
            detachZoomCamera();
            return false;
        }
        zoomRatio = next;
        AuroraHookHealth.recordHookHit("locket_volume_zoom");
        return true;
    }

    public static float historyVideoVolume(float stock) {
        if (!LocketSettings.isActive(LocketPatchFeature.HISTORY_SOUND)) return stock;
        AuroraHookHealth.recordHookHit("locket_history_sound");
        return 1f;
    }

    public static boolean hideMomentView() {
        boolean active = LocketSettings.isActive(LocketPatchFeature.GHOST_MODE);
        if (active) AuroraHookHealth.recordHookHit("locket_view_hidden");
        return active;
    }

    public static boolean readReceiptFlag(boolean stock) {
        return stock && !LocketSettings.isActive(LocketPatchFeature.GHOST_MODE);
    }

    /** Still marks the conversation read for this account, but asks the server not to tell the sender. */
    public static String readReceiptBody(String body) {
        if (body == null || !LocketSettings.isActive(LocketPatchFeature.GHOST_MODE)) return body;
        try {
            return new org.json.JSONObject(body).put("send_read_receipt", false).toString();
        } catch (org.json.JSONException malformed) {
            return body;
        }
    }

    static final int CAMERA_JPEG_MAX_EDGE = 1600;

    public static boolean compressCameraJpegWithLimit(Bitmap bitmap, Bitmap.CompressFormat format,
            int quality, OutputStream out) {
        if (bitmap == null || format != Bitmap.CompressFormat.JPEG || out == null
                || !LocketSettings.isActive(LocketPatchFeature.CAMERA_JPEG_LIMIT)) {
            return compressBitmapWithPolicy(bitmap, format, quality, out);
        }
        int width = bitmap.getWidth(), height = bitmap.getHeight();
        int longest = Math.max(width, height);
        if (longest <= CAMERA_JPEG_MAX_EDGE) return compressBitmapWithPolicy(bitmap, format, quality, out);
        Bitmap scaled = null;
        try {
            int w = Math.max(1, (int) ((long) width * CAMERA_JPEG_MAX_EDGE / longest));
            int h = Math.max(1, (int) ((long) height * CAMERA_JPEG_MAX_EDGE / longest));
            scaled = Bitmap.createScaledBitmap(bitmap, w, h, true);
            return compressBitmapWithPolicy(scaled, format, quality, out);
        } catch (IllegalArgumentException | OutOfMemoryError failed) {
            return false;
        } finally {
            if (scaled != null && scaled != bitmap) scaled.recycle();
        }
    }

    public static boolean compressBitmapWithPolicy(
            Bitmap bitmap,
            Bitmap.CompressFormat format,
            int quality,
            OutputStream out
    ) {
        if (bitmap == null || format == null || out == null) return false;
        if (format != Bitmap.CompressFormat.JPEG) return bitmap.compress(format, quality, out);
        int effectiveQuality = resolveJpegQuality(quality);
        boolean clean = LocketSettings.isActive(LocketPatchFeature.EXIF_SCRUBBER);
        boolean written;
        if (clean) {
            LocketCameraStudioEngine.PrivateJpeg buffer = new LocketCameraStudioEngine.PrivateJpeg();
            written = bitmap.compress(format, effectiveQuality, buffer) && buffer.deliver(out);
            if (written) {
                AuroraHookHealth.recordHookHit("locket_exif_scrub");
                android.util.Log.d("LocketRuntime", "JPEG metadata policy applied");
            }
        } else {
            written = bitmap.compress(format, effectiveQuality, out);
        }
        if (written && effectiveQuality != quality) {
            android.util.Log.d("LocketRuntime", "JPEG quality override applied");
        }
        return written;
    }

    public static boolean performHapticIfAllowed(View view, int feedbackConstant) {
        if (view == null) return false;
        if (LocketSettings.muteTouchFeedback()) {
            AuroraHookHealth.recordHookHit("locket_mute_haptics");
            return false;
        }
        return view.performHapticFeedback(feedbackConstant);
    }

    public static boolean performHapticIfAllowed(View view, int feedbackConstant, int flags) {
        if (view == null) return false;
        if (LocketSettings.muteTouchFeedback()) {
            AuroraHookHealth.recordHookHit("locket_mute_haptics");
            return false;
        }
        return view.performHapticFeedback(feedbackConstant, flags);
    }

    public static void notifyFiltered(NotificationManager nm, int id, Notification notification) {
        if (nm == null || notification == null) return;
        if (shouldSuppressNotificationNow(notification)) return;
        Notification filtered = filterNotification(notification);
        if (filtered != null) nm.notify(id, filtered);
    }

    public static void notifyFiltered(NotificationManager nm, String tag, int id, Notification notification) {
        if (nm == null || notification == null) return;
        if (shouldSuppressNotificationNow(notification)) return;
        Notification filtered = filterNotification(notification);
        if (filtered != null) nm.notify(tag, id, filtered);
    }

    private static boolean shouldSuppressNotificationNow(Notification notification) {
        if (!LocketSettings.isActive(LocketPatchFeature.FRIEND_DND)) return false;
        if (!suppressDuringQuietHours(notification, Calendar.getInstance().get(Calendar.HOUR_OF_DAY))) return false;
        AuroraHookHealth.recordHookHit("locket_dnd_suppress");
        android.util.Log.d("LocketRuntime", "Quiet hours suppressed a notification");
        return true;
    }

    static boolean suppressDuringQuietHours(Notification notification, int hour) {
        int ongoing = Notification.FLAG_FOREGROUND_SERVICE | Notification.FLAG_ONGOING_EVENT;
        return (notification.flags & ongoing) == 0
                && !Notification.CATEGORY_ALARM.equals(notification.category)
                && !Notification.CATEGORY_CALL.equals(notification.category)
                && isWithinQuietHours(hour);
    }

    public static boolean onDispatchKeyEvent(Activity activity, KeyEvent event) {
        if (activity == null || event == null) return false;
        if (zoomByVolumeKey(event)) return true;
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
