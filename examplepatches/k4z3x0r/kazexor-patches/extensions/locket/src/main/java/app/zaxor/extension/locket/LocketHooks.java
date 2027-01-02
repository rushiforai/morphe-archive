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

    static Integer currentWidgetId() { return WIDGET_SCOPE.get(); }

    private static boolean needsWidgetScope() {
        return LocketSettings.isActive(LocketPatchFeature.WIDGET_IMAGE_STYLE)
                || LocketSettings.isActive(LocketPatchFeature.WIDGET_LIKE);
    }

    public static android.os.Bundle widgetOptionsWithId(android.appwidget.AppWidgetManager manager, int id) {
        android.os.Bundle original = manager.getAppWidgetOptions(id);
        if (original == null || id <= 0 || !needsWidgetScope()) return original;
        android.os.Bundle local = new android.os.Bundle(original);
        local.putInt(WIDGET_SCOPE_KEY, id);
        return local;
    }

    public static void enterWidgetRender(android.os.Bundle options) {
        WIDGET_SCOPE.remove();
        if (options == null || !needsWidgetScope()) return;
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
                return (presetEnabled(LocketSettings.UiFlag.POPUPS_OFF)
                        || LocketSettings.isActive(LocketPatchFeature.STREAK_SILENCER)) ? "" : stockValue;
            case "android_streak_reminder_enabled":
            case "android_nudge_notifications_enabled":
                if (LocketSettings.isActive(LocketPatchFeature.STREAK_SILENCER)) return "false";
                break;
            case "caption_interaction_tips_enabled":
                return presetEnabled(LocketSettings.UiFlag.POPUPS_OFF) ? "false" : stockValue;
            case "android_auth_config":
                if (LocketSettings.isActive(LocketPatchFeature.EMAIL_LOGIN)) return emailAuthConfig(stockValue);
                break;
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
            case "android_gold_subscription_override":
                if (LocketSettings.isActive(LocketPatchFeature.GOLD_SUITE)) return "true";
                break;
            case "android_subscribe_gold_button_enabled":
            case "android_paywall_subscription_option_v2_enabled":
            case "android_history_friend_card_enabled":
                if (LocketSettings.isActive(LocketPatchFeature.GOLD_SUITE)) return "false";
                break;
            case "android_upsell_features":
                if (LocketSettings.isActive(LocketPatchFeature.GOLD_SUITE)) return "{}";
                break;
            case "android_overlay_items_enabled":
            case "android_rollcall_enabled":
            case "android_year_of_the_horse_icon_enabled":
            case "android_widget_frame_event_enabled":
                if (LocketSettings.isActive(LocketPatchFeature.GOLD_SUITE)) return "true";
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

    public static boolean resolveGoldBoolean(boolean stockGold) {
        if (LocketSettings.isActive(LocketPatchFeature.GOLD_SUITE) || LocketSettings.isActive(LocketPatchFeature.GOLD_ENTITLEMENTS) || LocketSettings.isActive(LocketPatchFeature.GOLD_PAYWALL_BLOCK)) {
            AuroraHookHealth.recordHookHit("locket_gold_boolean");
            return true;
        }
        return stockGold;
    }

    public static Boolean resolveGoldBadgeState(Boolean server, Boolean pending) {
        if (LocketSettings.isActive(LocketPatchFeature.GOLD_SUITE) || LocketSettings.isActive(LocketPatchFeature.GOLD_BADGE)) {
            AuroraHookHealth.recordHookHit("locket_gold_badge");
            return Boolean.TRUE;
        }
        return server;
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

    private static String emailAuthConfig(String stock) {
        try {
            org.json.JSONObject root = (stock != null && !stock.trim().isEmpty())
                    ? new org.json.JSONObject(stock)
                    : new org.json.JSONObject();
            root.put("create_account_auth_type_config", "phone_primary_email_secondary");
            root.put("sign_in_auth_type_config", "phone_primary_email_secondary");
            return root.toString();
        } catch (org.json.JSONException malformed) {
            return "{\"create_account_auth_type_config\":\"phone_primary_email_secondary\",\"sign_in_auth_type_config\":\"phone_primary_email_secondary\"}";
        }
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

    static void refreshTorch() { LocketTorch.follow(zoomCamera.get(), torchNames); }

    public static void detachZoomCamera() {
        LocketTorch.stop();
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

    /** The host treats an empty recipient list as "everyone", so self-only must be set with it. */
    public static boolean privateUploadSelfOnly(boolean stock) {
        if (!LocketSettings.isActive(LocketPatchFeature.PRIVATE_UPLOAD)) return stock;
        AuroraHookHealth.recordHookHit("locket_private_upload");
        return true;
    }

    public static boolean privateUploadAllSelected(boolean stock) {
        return !LocketSettings.isActive(LocketPatchFeature.PRIVATE_UPLOAD) && stock;
    }

    public static java.util.List<?> privateUploadRecipients(java.util.List<?> stock) {
        return LocketSettings.isActive(LocketPatchFeature.PRIVATE_UPLOAD) ? java.util.Collections.emptyList() : stock;
    }

    /** Drops the group target and its membership stamp. */
    public static Object privateUploadGroup(Object stock) {
        return LocketSettings.isActive(LocketPatchFeature.PRIVATE_UPLOAD) ? null : stock;
    }

    public static boolean openToSelfie(boolean stock) {
        if (!stock || !LocketSettings.isActive(LocketPatchFeature.DEFAULT_BACK_CAMERA)) return stock;
        AuroraHookHealth.recordHookHit("locket_back_camera");
        return false;
    }

    public static Boolean startupSelfie(Boolean stock) {
        return LocketSettings.isActive(LocketPatchFeature.DEFAULT_BACK_CAMERA) ? Boolean.FALSE : stock;
    }

    public static java.time.Instant captionInstant(java.time.Instant stock) {
        if (!LocketSettings.isActive(LocketPatchFeature.TIME_OFFSET)) return stock;
        AuroraHookHealth.recordHookHit("locket_time_offset");
        return stock.plusSeconds(LocketSettings.getTimeShiftMinutes() * 60L);
    }

    public static String timeCaption(String stock) {
        if (!LocketSettings.isActive(LocketPatchFeature.BATTERY_CAPTION)) return stock;
        Context context = LocketSettings.appContext();
        if (context == null) return stock;
        android.os.BatteryManager battery =
                (android.os.BatteryManager) context.getSystemService(Context.BATTERY_SERVICE);
        if (battery == null) return stock;
        int level = battery.getIntProperty(android.os.BatteryManager.BATTERY_PROPERTY_CAPACITY);
        if (level < 0 || level > 100) return stock;
        AuroraHookHealth.recordHookHit("locket_battery_caption");
        return stock + " \u00b7 \uD83D\uDD0B " + level + "%";
    }

    public static double captionLatitude(double stock) {
        double[] chosen = chosenLocation();
        return chosen == null ? stock : chosen[0];
    }

    public static double captionLongitude(double stock) {
        double[] chosen = chosenLocation();
        return chosen == null ? stock : chosen[1];
    }

    private static double[] chosenLocation() {
        if (!LocketSettings.isActive(LocketPatchFeature.WEATHER_LOCATION)) return null;
        double[] chosen = LocketSettings.parseLocation(LocketSettings.getWeatherLocation());
        if (chosen != null) AuroraHookHealth.recordHookHit("locket_weather_location");
        return chosen;
    }

    /** Runs for every new send state; only a terminal failure is reported, once per send. */
    public static void onSendStage(String id, Object stage) {
        if (!(stage instanceof Enum) || !LocketSettings.isActive(LocketPatchFeature.UPLOAD_NOTICE)) return;
        String name = ((Enum<?>) stage).name();
        if (!"FAILED".equals(name) && !"REJECTED".equals(name)) return;
        if (!LocketSettings.firstFailureReport(id)) return;
        Context context = LocketSettings.appContext();
        if (context == null) return;
        try {
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            manager.createNotificationChannel(new android.app.NotificationChannel(
                    "kx_upload_failure", LocketPatchFeature.UPLOAD_NOTICE.getTitle(),
                    NotificationManager.IMPORTANCE_DEFAULT));
            android.content.Intent open = context.getPackageManager()
                    .getLaunchIntentForPackage(context.getPackageName());
            Notification.Builder notice = new Notification.Builder(context, "kx_upload_failure")
                    .setSmallIcon(android.R.drawable.stat_notify_error)
                    .setContentTitle(LocketPatchFeature.UPLOAD_NOTICE.getTitle())
                    .setAutoCancel(true);
            if (open != null) {
                notice.setContentIntent(android.app.PendingIntent.getActivity(
                        context, 0, open, android.app.PendingIntent.FLAG_IMMUTABLE));
            }
            manager.notify(id.hashCode(), notice.build());
            AuroraHookHealth.recordHookHit("locket_upload_notice");
        } catch (RuntimeException unavailable) {
            AuroraHookHealth.recordCrashGuarded("locket_upload_notice", unavailable);
        }
    }

    /** Called for every colour the host builds, so the literal check comes before any settings read. */
    public static long accentColour(long argb) {
        if (argb != 0xFFFFD566L && argb != 0xFFFFC700L && argb != 0xFFFFB800L && argb != 0xFFFFB703L) return argb;
        if (!LocketSettings.isActive(LocketPatchFeature.GOLD_ACCENT)) return argb;
        String chosen = LocketSettings.getAccentColour();
        if (chosen.isEmpty()) return argb;
        AuroraHookHealth.recordHookHit("locket_accent_colour");
        return 0xFF000000L | Long.parseLong(chosen, 16);
    }

    public static int streakCount(int stock) {
        if (!LocketSettings.isActive(LocketPatchFeature.STREAK_DISPLAY)) return stock;
        int chosen = LocketSettings.getStreakDisplay();
        if (chosen == 0) return stock;
        AuroraHookHealth.recordHookHit("locket_streak_display");
        return chosen;
    }

    public static float historyVideoVolume(float stock) {
        if (!LocketSettings.isActive(LocketPatchFeature.HISTORY_SOUND)) return stock;
        AuroraHookHealth.recordHookHit("locket_history_sound");
        return 1f;
    }

    /** {@code report} is the host's suspended view request, kept so the user can still send it. */
    public static boolean hideMomentView(Object report) {
        if (!LocketSettings.isActive(LocketPatchFeature.GHOST_MODE) || LocketViewReplay.isReplay(report)) return false;
        AuroraHookHealth.recordHookHit("locket_view_hidden");
        LocketViewReplay.offer(report);
        return true;
    }

    private static boolean hideReadReceipts() {
        return LocketSettings.isActive(LocketPatchFeature.GHOST_MODE)
                || LocketSettings.isActive(LocketPatchFeature.CHAT_PEEK);
    }

    public static boolean readReceiptFlag(boolean stock) {
        return stock && !hideReadReceipts();
    }

    /** Still marks the conversation read for this account, but asks the server not to tell the sender. */
    public static String readReceiptBody(String body) {
        if (body == null || !hideReadReceipts()) return body;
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
        if (LocketSettings.isActive(LocketPatchFeature.STREAK_SILENCER) && isStreakNudgeNotification(notification)) {
            AuroraHookHealth.recordHookHit("locket_streak_silencer");
            return true;
        }
        if (!LocketSettings.isActive(LocketPatchFeature.FRIEND_DND)) return false;
        if (!suppressDuringQuietHours(notification, Calendar.getInstance().get(Calendar.HOUR_OF_DAY))) return false;
        AuroraHookHealth.recordHookHit("locket_dnd_suppress");
        android.util.Log.d("LocketRuntime", "Quiet hours suppressed a notification");
        return true;
    }

    static boolean isStreakNudgeNotification(Notification notification) {
        if (notification == null) return false;
        String channel = notification.getChannelId();
        if (channel != null) {
            String lc = channel.toLowerCase(java.util.Locale.US);
            if (lc.contains("streak") || lc.contains("nudge") || lc.contains("reminder")) return true;
        }
        if (notification.extras != null) {
            CharSequence title = notification.extras.getCharSequence(Notification.EXTRA_TITLE);
            CharSequence text = notification.extras.getCharSequence(Notification.EXTRA_TEXT);
            String combined = ((title != null ? title.toString() : "") + " " + (text != null ? text.toString() : ""))
                    .toLowerCase(java.util.Locale.US);
            return combined.contains("streak") || combined.contains("nudge") || combined.contains("keep your");
        }
        return false;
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

    public static java.time.Instant deletedMomentsSince(java.time.Instant since) {
        return shouldKeepDeletedMoments() ? java.time.Instant.parse("2100-01-01T00:00:00Z") : since;
    }

    public static boolean shouldKeepDeletedMoments() {
        if (LocketSettings.isActive(LocketPatchFeature.RECALL_VAULT)) {
            AuroraHookHealth.recordHookHit("locket_recall_vault");
            return true;
        }
        return false;
    }

    public static long resolveUnsendWindowMs(long stockMs) {
        if (LocketSettings.isActive(LocketPatchFeature.RECALL_VAULT)) {
            AuroraHookHealth.recordHookHit("locket_unsend_anytime");
            return 315_360_000_000L;
        }
        return stockMs;
    }

    public static int captionCharLimit() {
        return LocketSettings.isActive(LocketPatchFeature.LONG_CAPTIONS) ? 1000 : 200;
    }

    public static int captionLineLimit() {
        return LocketSettings.isActive(LocketPatchFeature.LONG_CAPTIONS) ? 100 : 4;
    }


    public static boolean resolveSplitFlag(LocketPatchFeature feature) {
        if (feature == null) return false;
        switch (feature) {
            case FLAG_CAM_QUALITY: return LocketSettings.isActive(LocketPatchFeature.FLAG_CAM_QUALITY);
            case FLAG_SELFIE_SETTING: return LocketSettings.isActive(LocketPatchFeature.FLAG_SELFIE_SETTING);
            case FLAG_HAPTICS: return LocketSettings.isActive(LocketPatchFeature.FLAG_HAPTICS);
            case FLAG_FRIEND_CARD: return LocketSettings.isActive(LocketPatchFeature.FLAG_FRIEND_CARD);
            case FLAG_QR_TIPS: return LocketSettings.isActive(LocketPatchFeature.FLAG_QR_TIPS);
            case FLAG_WIDGET_FRAME: return LocketSettings.isActive(LocketPatchFeature.FLAG_WIDGET_FRAME);
            case FLAG_HORSE_ICON: return LocketSettings.isActive(LocketPatchFeature.FLAG_HORSE_ICON);
            case FLAG_PRIVACY_CHOICES: return LocketSettings.isActive(LocketPatchFeature.FLAG_PRIVACY_CHOICES);
            case FLAG_USERNAME_SUGGESTIONS: return LocketSettings.isActive(LocketPatchFeature.FLAG_USERNAME_SUGGESTIONS);
            case FLAG_USERNAME_TIP: return LocketSettings.isActive(LocketPatchFeature.FLAG_USERNAME_TIP);
            case FLAG_HISTORY_ADS: return LocketSettings.isActive(LocketPatchFeature.FLAG_HISTORY_ADS);
            case FLAG_HIDE_GOLD_BTN: return LocketSettings.isActive(LocketPatchFeature.FLAG_HIDE_GOLD_BTN);
            case FLAG_POPUPS_OFF: return LocketSettings.isActive(LocketPatchFeature.FLAG_POPUPS_OFF);
            case FLAG_REVIEW_OFF: return LocketSettings.isActive(LocketPatchFeature.FLAG_REVIEW_OFF);
            case FLAG_FRESH_CACHE: return LocketSettings.isActive(LocketPatchFeature.FLAG_FRESH_CACHE);
            case FLAG_HISTORY_SIZE: return LocketSettings.isActive(LocketPatchFeature.FLAG_HISTORY_SIZE);
            case FLAG_THUMBNAIL_QUALITY: return LocketSettings.isActive(LocketPatchFeature.FLAG_THUMBNAIL_QUALITY);
            case FLAG_GROUPS_HEARTBEAT: return LocketSettings.isActive(LocketPatchFeature.FLAG_GROUPS_HEARTBEAT);
            case FLAG_QR_SCANNER: return LocketSettings.isActive(LocketPatchFeature.FLAG_QR_SCANNER);
            case FLAG_ALL_SHARE: return LocketSettings.isActive(LocketPatchFeature.FLAG_ALL_SHARE);
            case FLAG_SCREEN_BRIGHT: return LocketSettings.isActive(LocketPatchFeature.FLAG_SCREEN_BRIGHT);
            case FLAG_KEEP_SENT: return LocketSettings.isActive(LocketPatchFeature.FLAG_KEEP_SENT);
            case FLAG_HIDE_BIRTHDAY: return LocketSettings.isActive(LocketPatchFeature.FLAG_HIDE_BIRTHDAY);
            case FLAG_HIDE_CAPTION_TIPS: return LocketSettings.isActive(LocketPatchFeature.FLAG_HIDE_CAPTION_TIPS);
            case GOLD_BADGE: return LocketSettings.isActive(LocketPatchFeature.GOLD_BADGE);
            case GOLD_ENTITLEMENTS: return LocketSettings.isActive(LocketPatchFeature.GOLD_ENTITLEMENTS);
            case GOLD_UPSELL_BLOCK: return LocketSettings.isActive(LocketPatchFeature.GOLD_UPSELL_BLOCK);
            case GOLD_PAYWALL_BLOCK: return LocketSettings.isActive(LocketPatchFeature.GOLD_PAYWALL_BLOCK);
            case GOLD_OVERLAY_ITEMS: return LocketSettings.isActive(LocketPatchFeature.GOLD_OVERLAY_ITEMS);
            case GOLD_ROLLCALL: return LocketSettings.isActive(LocketPatchFeature.GOLD_ROLLCALL);
            case GOLD_LONGER_VIDEO: return LocketSettings.isActive(LocketPatchFeature.GOLD_LONGER_VIDEO);
            case GOLD_FRIEND_LIMIT: return LocketSettings.isActive(LocketPatchFeature.GOLD_FRIEND_LIMIT);
            case GOLD_DAILY_REMINDERS: return LocketSettings.isActive(LocketPatchFeature.GOLD_DAILY_REMINDERS);
            case AD_EARLY_HISTORY: return LocketSettings.isActive(LocketPatchFeature.AD_EARLY_HISTORY);
            case AD_REPORTING_BLOCK: return LocketSettings.isActive(LocketPatchFeature.AD_REPORTING_BLOCK);
            case AD_REFERRAL_POPUP: return LocketSettings.isActive(LocketPatchFeature.AD_REFERRAL_POPUP);
            case DISPLAY_120HZ: return LocketSettings.isActive(LocketPatchFeature.DISPLAY_120HZ);
            case DISPLAY_KEEP_AWAKE: return LocketSettings.isActive(LocketPatchFeature.DISPLAY_KEEP_AWAKE);
            case DISPLAY_MUTE_HAPTICS: return LocketSettings.isActive(LocketPatchFeature.DISPLAY_MUTE_HAPTICS);
            case PRIVACY_SCREENSHOT: return LocketSettings.isActive(LocketPatchFeature.PRIVACY_SCREENSHOT);
            case PRIVACY_NOTIF_SHIELD: return LocketSettings.isActive(LocketPatchFeature.PRIVACY_NOTIF_SHIELD);
            case GHOST_MOMENT_VIEWS: return LocketSettings.isActive(LocketPatchFeature.GHOST_MOMENT_VIEWS);
            case GHOST_CHAT_RECEIPTS: return LocketSettings.isActive(LocketPatchFeature.GHOST_CHAT_RECEIPTS);
            case CAM_GRID_OVERLAY: return LocketSettings.isActive(LocketPatchFeature.CAM_GRID_OVERLAY);
            case CAM_LEVEL_LINE: return LocketSettings.isActive(LocketPatchFeature.CAM_LEVEL_LINE);
            case TELEMETRY_APPSFLYER: return LocketSettings.isActive(LocketPatchFeature.TELEMETRY_APPSFLYER);
            case TELEMETRY_SENTRY: return LocketSettings.isActive(LocketPatchFeature.TELEMETRY_SENTRY);
            case TLS_SSL_PINNING: return LocketSettings.isActive(LocketPatchFeature.TLS_SSL_PINNING);
            case TLS_RECAPTCHA_BYPASS: return LocketSettings.isActive(LocketPatchFeature.TLS_RECAPTCHA_BYPASS);
            case AMOLED_STATUS_BAR: return LocketSettings.isActive(LocketPatchFeature.AMOLED_STATUS_BAR);
            case AMOLED_NAV_BAR: return LocketSettings.isActive(LocketPatchFeature.AMOLED_NAV_BAR);
            case TIMER_VOLUME_UP: return LocketSettings.isActive(LocketPatchFeature.TIMER_VOLUME_UP);
            case TIMER_VOLUME_DOWN: return LocketSettings.isActive(LocketPatchFeature.TIMER_VOLUME_DOWN);
            case POCKET_TOUCH_LOCK: return LocketSettings.isActive(LocketPatchFeature.POCKET_TOUCH_LOCK);
            case CAM_ROTATE_LOCK: return LocketSettings.isActive(LocketPatchFeature.CAM_ROTATE_LOCK);
            case WIDGET_REFRESH_GUARD: return LocketSettings.isActive(LocketPatchFeature.WIDGET_REFRESH_GUARD);
            case WIDGET_BATTERY_GUARD: return LocketSettings.isActive(LocketPatchFeature.WIDGET_BATTERY_GUARD);
            case WIDGET_CORNER_STYLE: return LocketSettings.isActive(LocketPatchFeature.WIDGET_CORNER_STYLE);
            case WIDGET_NIGHT_DIM: return LocketSettings.isActive(LocketPatchFeature.WIDGET_NIGHT_DIM);
            case SYS_QUICK_TILE: return LocketSettings.isActive(LocketPatchFeature.SYS_QUICK_TILE);
            case SYS_LAUNCHER_SHORTCUT: return LocketSettings.isActive(LocketPatchFeature.SYS_LAUNCHER_SHORTCUT);
            case FLAG_DISCOVERY_POPUP: return LocketSettings.isActive(LocketPatchFeature.FLAG_DISCOVERY_POPUP);
            case FLAG_HISTORY_WINDOW: return LocketSettings.isActive(LocketPatchFeature.FLAG_HISTORY_WINDOW);
            case FLAG_PROFILE_CACHE: return LocketSettings.isActive(LocketPatchFeature.FLAG_PROFILE_CACHE);
            default: return false;
        }
    }

    public static boolean shouldFixHistoryReactions() {
        if (LocketSettings.isActive(LocketPatchFeature.HISTORY_REACTION_FIX)) {
            AuroraHookHealth.recordHookHit("locket_history_reaction_fix");
            return true;
        }
        return false;
    }

    public static android.net.Uri fitPickedPhoto(android.net.Uri source) {
        Context context = LocketSettings.getAppContext();
        if (source == null || context == null || !LocketSettings.isActive(LocketPatchFeature.PHOTO_FIT)) return source;
        android.net.Uri fitted = LocketPhotoFit.fit(context, source);
        if (fitted != source) AuroraHookHealth.recordHookHit("locket_photo_fit");
        return fitted;
    }

    public static long resolveGoldVideoDurationMs(long stockMs) {
        if (LocketSettings.isActive(LocketPatchFeature.GOLD_LONGER_VIDEO)
                || LocketSettings.isActive(LocketPatchFeature.GOLD_SUITE)) {
            AuroraHookHealth.recordHookHit("locket_longer_video");
            return Math.max(stockMs, 60_000L);
        }
        return stockMs;
    }
}
