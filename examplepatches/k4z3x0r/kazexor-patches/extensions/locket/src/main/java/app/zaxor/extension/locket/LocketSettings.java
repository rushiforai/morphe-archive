/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketSettings.java
// Java / Android API 26+ / live-toggleable preference store for Locket 2.6.0 with strict isApplied gating

package app.zaxor.extension.locket;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONObject;

import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import app.zaxor.aurora.AuroraFlagLabStore;
import app.zaxor.aurora.AuroraI18n;
import app.zaxor.aurora.AuroraSealedValues;

public final class LocketSettings {

    private static final String PREFS_NAME = "kazexor_locket_native_prefs";
    private static final String KEY_MASTER_PAUSE = "lk_kx_master_pause";
    private static final String KEY_FLOATING_PILL = "lk_kx_floating_pill";
    private static final String KEY_JPEG_QUALITY = "lk_kx_jpeg_quality_pct";
    private static final String KEY_ACCENT_HEX = "lk_kx_accent_hex";
    private static final String KEY_FONT_SCALE_PCT = "lk_kx_font_scale_pct";
    private static final String KEY_REFRESH_HZ = "lk_kx_refresh_hz";
    private static final String KEY_WIDGET_INTERVAL_MIN = "lk_kx_widget_interval_min";
    private static final String KEY_DND_START_HOUR = "lk_kx_dnd_start_hour";
    private static final String KEY_DND_END_HOUR = "lk_kx_dnd_end_hour";
    private static final String KEY_LOCK_PIN = "lk_kx_lock_pin";
    private static final String KEY_QUICK_REACTIONS = "lk_kx_quick_reactions";
    private static final String KEY_ZOOM_STOPS = "lk_kx_zoom_stops";
    private static final String KEY_FILM_PRESET = "lk_kx_film_preset";
    private static final String KEY_FLAG_OVERRIDES_JSON = "lk_kx_flag_overrides_json";
    private static final String KEY_DENSITY_PCT = "lk_kx_density_pct";
    private static final String KEY_CAPTION_DRAFT = "lk_kx_caption_draft";
    private static final String KEY_BIRTHDAY_NOTES = "lk_kx_birthday_notes";

    private static final Set<String> APPLIED_IDS = Collections.newSetFromMap(new ConcurrentHashMap<>());
    private static final ConcurrentHashMap<String, Boolean> MEM_BOOLS = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, Integer> MEM_INTS = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, String> MEM_STRINGS = new ConcurrentHashMap<>();

    private static volatile Context appContext;
    private static volatile SharedPreferences prefs;

    private LocketSettings() {}

    public static void init(Context ctx) {
        if (ctx == null) return;
        Context app = ctx.getApplicationContext();
        appContext = app != null ? app : ctx;
        AuroraFlagLabStore.registerContext(appContext);
        try {
            prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        } catch (Throwable ignored) {
        }
    }

    public static Context getAppContext() {
        return appContext;
    }

    public static SharedPreferences getPrefs() {
        return prefs;
    }

    public static void markApplied(String featureId) {
        if (featureId != null && !featureId.isEmpty()) {
            APPLIED_IDS.add(featureId);
        }
    }

    public static boolean isApplied(LocketPatchFeature feature) {
        return feature != null && APPLIED_IDS.contains(feature.id);
    }

    public static boolean isAppliedId(String featureId) {
        return featureId != null && APPLIED_IDS.contains(featureId);
    }

    static boolean hasProTuning() {
        return isApplied(LocketPatchFeature.HQ_MEDIA)
                || isApplied(LocketPatchFeature.WIDGET_BATTERY)
                || isApplied(LocketPatchFeature.CUSTOM_FONT)
                || isApplied(LocketPatchFeature.REFRESH_AWAKE)
                || isApplied(LocketPatchFeature.FRIEND_DND);
    }

    // A marker only records patch selection. Expose switches with a connected consumer.
    static boolean hasLiveControl(LocketPatchFeature feature) {
        if (!isApplied(feature)) return false;
        switch (feature) {
            case EMAIL_LOGIN:
            case UPDATE_BYPASS:
            case GOLD_SUITE:
            case RECALL_VAULT:
            case PHOTO_FIT:
            case LONG_CAPTIONS:
            case GHOST_MODE:
            case HISTORY_SOUND:
            case PRIVATE_UPLOAD:
            case STREAK_DISPLAY:
            case HISTORY_REACTION_FIX:
            case HISTORY_SWIPE_FIX:
            case STREAK_SILENCER:
            case GOLD_ACCENT:
            case UPLOAD_NOTICE:
            case WEATHER_LOCATION:
            case TIME_OFFSET:
            case BATTERY_CAPTION:
            case KEEP_FLASH:
            case VIEWFINDER_TOOLS:
            case SKIP_CROP:
            case MOTION_STILL:
            case FEED_LIKE:
            case HISTORY_LIBRARY:
            case WIDGET_LIKE:
            case WIDGET_FRIENDS:
            case DEFAULT_BACK_CAMERA:
            case VOLUME_ZOOM:
            case WIDGET_BATTERY:
            case WIDGET_IMAGE_STYLE:
            case WIDGET_PRIVACY:
            case MONTHLY_ZIP:
            case GALLERY_IMPORT:
            case REAR_UNMIRROR:
            case EXPOSURE_FOCUS:
            case FILM_FILTERS:
            case LUT_GRADING:
            case DUAL_PHOTOBOOTH:
            case LOCAL_JPEG_MODEL:
            case STUDIO_SHARE:
            case FILM_STRIP:
            case DATE_STAMP:
            case DOODLE_STICKER:
            case DRAFTS_VAULT:
            case VIDEO_FX:
            case FAST_SHUTTER:
            case LANDSCAPE_POCKET:
            case CATCHUP_REWIND:
            case CAPTIONS_OVERLAYS:
            case QUICK_REACTIONS:
            case CLEAN_SAVE:
            case ZOOM_BAR:
            case ZOOM_TAP_STOPS:
            case FLAG_LAB:
            case VOLUME_TIMER:
            case SILENT_SHUTTER:
            case GRID_HORIZON:
            case SELFIE_FLASH:
            case PHOTO_UPLOAD_SIZE:
            case VIDEO_UPLOAD_SIZE:
            case POCKET_SHUTTER:
            case CAMERA_JPEG_LIMIT:
            case HQ_MEDIA:
            case AD_SHIELD:
            case CAPTION_PHRASES:
            case CAPTION_PACKS:
            case TIMESTAMPS_COPY:
            case TELEMETRY_SHIELD:
            case APP_LOCK:
            case CONTACT_MASK:
            case RECENTS_PUSH:
            case EXIF_SCRUBBER:
            case FRIEND_DND:
            case GALLERY_VIDEO:
            case AUTO_SAVE:
            case CHAT_PEEK:
            case AMOLED_THEME:
            case CUSTOM_FONT:
            case REFRESH_AWAKE:
            case FLAG_CAM_QUALITY:
            case FLAG_SELFIE_SETTING:
            case FLAG_HAPTICS:
            case FLAG_FRIEND_CARD:
            case FLAG_QR_TIPS:
            case FLAG_WIDGET_FRAME:
            case FLAG_HORSE_ICON:
            case FLAG_PRIVACY_CHOICES:
            case FLAG_USERNAME_SUGGESTIONS:
            case FLAG_USERNAME_TIP:
            case FLAG_HISTORY_ADS:
            case FLAG_HIDE_GOLD_BTN:
            case FLAG_POPUPS_OFF:
            case FLAG_REVIEW_OFF:
            case FLAG_FRESH_CACHE:
            case FLAG_HISTORY_SIZE:
            case FLAG_THUMBNAIL_QUALITY:
            case FLAG_GROUPS_HEARTBEAT:
            case FLAG_QR_SCANNER:
            case FLAG_ALL_SHARE:
            case FLAG_SCREEN_BRIGHT:
            case FLAG_KEEP_SENT:
            case FLAG_HIDE_BIRTHDAY:
            case FLAG_HIDE_CAPTION_TIPS:
            case GOLD_BADGE:
            case GOLD_ENTITLEMENTS:
            case GOLD_UPSELL_BLOCK:
            case GOLD_PAYWALL_BLOCK:
            case GOLD_OVERLAY_ITEMS:
            case GOLD_ROLLCALL:
            case GOLD_LONGER_VIDEO:
            case GOLD_FRIEND_LIMIT:
            case GOLD_DAILY_REMINDERS:
            case AD_EARLY_HISTORY:
            case AD_REPORTING_BLOCK:
            case AD_REFERRAL_POPUP:
            case DISPLAY_120HZ:
            case DISPLAY_KEEP_AWAKE:
            case DISPLAY_MUTE_HAPTICS:
            case PRIVACY_SCREENSHOT:
            case PRIVACY_NOTIF_SHIELD:
            case GHOST_MOMENT_VIEWS:
            case GHOST_CHAT_RECEIPTS:
            case CAM_GRID_OVERLAY:
            case CAM_LEVEL_LINE:
            case TELEMETRY_APPSFLYER:
            case TELEMETRY_SENTRY:
            case TLS_SSL_PINNING:
            case TLS_RECAPTCHA_BYPASS:
            case AMOLED_STATUS_BAR:
            case AMOLED_NAV_BAR:
            case TIMER_VOLUME_UP:
            case TIMER_VOLUME_DOWN:
            case POCKET_TOUCH_LOCK:
            case CAM_ROTATE_LOCK:
            case WIDGET_REFRESH_GUARD:
            case WIDGET_BATTERY_GUARD:
            case WIDGET_CORNER_STYLE:
            case WIDGET_NIGHT_DIM:
            case SYS_QUICK_TILE:
            case SYS_LAUNCHER_SHORTCUT:
            case FLAG_DISCOVERY_POPUP:
            case FLAG_HISTORY_WINDOW:
            case FLAG_PROFILE_CACHE:
                return true;
            default:
                return false;
        }
    }

    static int liveControlCount() {
        int count = 0;
        for (LocketPatchFeature feature : LocketPatchFeature.values()) {
            if (hasLiveControl(feature)) count++;
        }
        return count;
    }

    public static int appliedCount() {
        return APPLIED_IDS.size();
    }

    public static int activeCount() {
        int count = 0;
        for (LocketPatchFeature f : LocketPatchFeature.values()) {
            if (isActive(f)) count++;
        }
        return count;
    }

    public static boolean isMasterPaused() {
        return getBool(KEY_MASTER_PAUSE, false);
    }

    public static void setMasterPaused(boolean paused) {
        setBool(KEY_MASTER_PAUSE, paused);
        if (appContext != null) LocketPocketShutter.syncForeground();
    }

    /** Floating X0R pill strictly defaults to OFF (false) on fresh installs per KazeXor constitution. */
    public static boolean isFloatingPillEnabled() {
        return getBool(KEY_FLOATING_PILL, false);
    }

    public static void setFloatingPillEnabled(boolean enabled) {
        setBool(KEY_FLOATING_PILL, enabled);
    }

    public static boolean isEnabled(LocketPatchFeature feature) {
        if (feature == null) return false;
        return getBool("feat_" + feature.id, feature == LocketPatchFeature.MOTION_STILL
                ? "1".equals(getString("locket_motion_still", "0")) : feature.defaultEnabled);
    }

    public static void setEnabled(LocketPatchFeature feature, boolean enabled) {
        if (feature == null) return;
        setBool("feat_" + feature.id, enabled);
        if (appContext != null && feature == LocketPatchFeature.POCKET_SHUTTER) {
            LocketPocketShutter.syncForeground();
        }
    }

    public static boolean isActive(LocketPatchFeature feature) {
        // Saved settings from older builds must not activate invisible controls.
        // Pausing visual and media features must never suspend access control.
        return hasLiveControl(feature) && (feature == LocketPatchFeature.APP_LOCK || !isMasterPaused())
                && isEnabled(feature);
    }

    public static boolean isActiveById(String featureId) {
        return isActive(LocketPatchFeature.fromId(featureId));
    }

    public static boolean isVietnamese() {
        String lang = AuroraI18n.getActiveLanguageMode();
        if (lang != null && !lang.isEmpty() && !"auto".equalsIgnoreCase(lang)) {
            return lang.toLowerCase(Locale.ROOT).startsWith("vi");
        }
        return "vi".equalsIgnoreCase(Locale.getDefault().getLanguage());
    }

    public static int getJpegQualityPct() {
        int v = getInt(KEY_JPEG_QUALITY, 92);
        return Math.max(75, Math.min(100, v));
    }

    public static void setJpegQualityPct(int pct) {
        setInt(KEY_JPEG_QUALITY, Math.max(75, Math.min(100, pct)));
    }

    public static String getAccentHex() {
        return getString(KEY_ACCENT_HEX, "#FFB800");
    }

    public static void setAccentHex(String hex) {
        if (hex != null && hex.matches("^#?[0-9A-Fa-f]{6}$")) {
            String clean = hex.startsWith("#") ? hex.toUpperCase(Locale.ROOT) : ("#" + hex.toUpperCase(Locale.ROOT));
            setString(KEY_ACCENT_HEX, clean);
        }
    }

    public static int getFontScalePct() {
        int v = getInt(KEY_FONT_SCALE_PCT, 100);
        return Math.max(80, Math.min(140, v));
    }

    public static void setFontScalePct(int pct) {
        setInt(KEY_FONT_SCALE_PCT, Math.max(80, Math.min(140, pct)));
    }

    public static int getCompactDensityPct() {
        int v = getInt(KEY_DENSITY_PCT, 100);
        return Math.max(75, Math.min(115, v));
    }

    public static void setCompactDensityPct(int pct) {
        setInt(KEY_DENSITY_PCT, Math.max(75, Math.min(115, pct)));
    }

    public static String getSavedCaptionDraft() {
        return getString(KEY_CAPTION_DRAFT, "");
    }

    public static void setSavedCaptionDraft(String draft) {
        setString(KEY_CAPTION_DRAFT, draft == null ? "" : draft.trim());
    }

    public static String getBirthdayNotes() {
        return getString(KEY_BIRTHDAY_NOTES, "");
    }

    public static void setBirthdayNotes(String notes) {
        setString(KEY_BIRTHDAY_NOTES, notes == null ? "" : notes.trim());
    }

    enum DisplayOption {
        RATE("request_rate"), AWAKE("keep_awake"), MUTE("mute_touch");

        final String key;
        private final String preference;
        DisplayOption(String key) {
            this.key = key;
            this.preference = "lk_kx_" + key;
        }

        // Profiles saved before the split applied all three options together.
        boolean selected() { return getBool(preference, true); }
        void select(boolean selected) { setBool(preference, selected); }
        boolean active() { return isActive(LocketPatchFeature.REFRESH_AWAKE) && selected(); }
    }

    public static int getPreferredRefreshHz() {
        int v = getInt(KEY_REFRESH_HZ, 120);
        return (v == 60 || v == 90 || v == 120) ? v : 120;
    }

    public static void setPreferredRefreshHz(int hz) {
        if (hz == 60 || hz == 90 || hz == 120) setInt(KEY_REFRESH_HZ, hz);
    }

    public static int getWidgetIntervalMinutes() {
        int v = getInt(KEY_WIDGET_INTERVAL_MIN, 30);
        return Math.max(15, Math.min(240, v));
    }

    public static void setWidgetIntervalMinutes(int minutes) {
        setInt(KEY_WIDGET_INTERVAL_MIN, Math.max(15, Math.min(240, minutes)));
    }

    public static int getDndStartHour() {
        return Math.max(0, Math.min(23, getInt(KEY_DND_START_HOUR, 23)));
    }

    public static int getDndEndHour() {
        return Math.max(0, Math.min(23, getInt(KEY_DND_END_HOUR, 7)));
    }

    public static void setDndWindow(int startHour, int endHour) {
        setInt(KEY_DND_START_HOUR, Math.max(0, Math.min(23, startHour)));
        setInt(KEY_DND_END_HOUR, Math.max(0, Math.min(23, endHour)));
    }

    private static final AuroraSealedValues PIN_STORE = new AuroraSealedValues("locket.pin.v1");

    static boolean hasLockPin() {
        return !getString(KEY_LOCK_PIN, "").isEmpty();
    }

    // Only call from the PIN worker. Commit the record and enabled state together.
    static synchronized boolean saveLockPin(String pin) {
        return writeLockPin(pin, pin != null && !pin.isEmpty());
    }

    private static boolean writeLockPin(String pin, boolean enable) {
        SharedPreferences storage = prefs;
        if (storage == null || pin == null) return false;
        String enabledKey = "feat_" + LocketPatchFeature.APP_LOCK.id;
        try {
            String encoded = PIN_STORE.encode(KEY_LOCK_PIN, pin);
            SharedPreferences.Editor editor = storage.edit().putBoolean(enabledKey, enable);
            if (!pin.isEmpty()) editor.putString(KEY_LOCK_PIN, encoded);
            else editor.remove(KEY_LOCK_PIN);
            String previous = storage.getString(KEY_LOCK_PIN, null);
            boolean wasEnabled = isEnabled(LocketPatchFeature.APP_LOCK);
            if (!editor.commit()) {
                // Android updates the in-process preference map before the disk write completes.
                storage.edit().putString(KEY_LOCK_PIN, previous).putBoolean(enabledKey, wasEnabled).apply();
                return false;
            }
            MEM_STRINGS.put(KEY_LOCK_PIN, encoded);
            MEM_BOOLS.put(enabledKey, enable);
            return true;
        } catch (java.security.GeneralSecurityException | RuntimeException unavailable) {
            return false;
        }
    }

    enum PinResult { MATCH, WRONG, UNAVAILABLE, MIGRATION_PENDING }

    static synchronized PinResult verifyLockPin(String input) {
        String record = getString(KEY_LOCK_PIN, "");
        if (record.isEmpty() || input == null || input.isEmpty()) return PinResult.WRONG;
        try {
            String expected = PIN_STORE.decode(KEY_LOCK_PIN, record);
            if (!java.security.MessageDigest.isEqual(expected.getBytes(java.nio.charset.StandardCharsets.UTF_8),
                    input.getBytes(java.nio.charset.StandardCharsets.UTF_8))) return PinResult.WRONG;
            if (!record.startsWith(AuroraSealedValues.PREFIX) && !writeLockPin(input, isEnabled(LocketPatchFeature.APP_LOCK))) {
                return PinResult.MIGRATION_PENDING;
            }
            return PinResult.MATCH;
        } catch (java.security.GeneralSecurityException | RuntimeException unavailable) {
            return PinResult.UNAVAILABLE;
        }
    }

    public static String getQuickReactions() {
        return getString(KEY_QUICK_REACTIONS, "❤️,🔥,😂,😍,😮,👏");
    }

    static boolean validReactions(String csv) {
        if (csv == null || csv.length() > 520) return false;
        String[] items = csv.split(",", -1);
        if (items.length > 8) return false;
        Set<String> unique = new java.util.HashSet<>();
        for (String item : items) {
            String value = item.trim();
            if (value.isEmpty() || value.length() > 64 || !unique.add(value)
                    || value.codePoints().noneMatch(c -> c >= 0x1f000 && c <= 0x1faff
                        || c >= 0x2300 && c <= 0x2bff || c == 0x20e3 || c == 0xfe0f)) return false;
        }
        return true;
    }

    public static void setQuickReactions(String csv) {
        if (validReactions(csv)) {
            setString(KEY_QUICK_REACTIONS, csv.trim());
        }
    }

    /** Minutes added to the time caption; 0 leaves it alone. */
    public static int getTimeShiftMinutes() {
        Integer value = parseTimeShift(getString("locket_time_shift_minutes", "0"));
        return value == null ? 0 : value;
    }

    static Integer parseTimeShift(String raw) {
        try {
            int value = Integer.parseInt(raw == null ? "" : raw.trim());
            return value >= -525_600 && value <= 525_600 ? value : null;
        } catch (NumberFormatException invalid) {
            return null;
        }
    }

    public static boolean setTimeShiftMinutes(String raw) {
        Integer value = parseTimeShift(raw);
        if (value != null) setString("locket_time_shift_minutes", value.toString());
        return value != null;
    }

    public static String getWeatherLocation() {
        return getString("locket_weather_location", "");
    }

    /** "latitude,longitude" in range, or null. */
    static double[] parseLocation(String raw) {
        String[] parts = raw == null ? new String[0] : raw.split(",", -1);
        if (parts.length != 2) return null;
        try {
            double latitude = Double.parseDouble(parts[0].trim());
            double longitude = Double.parseDouble(parts[1].trim());
            return Math.abs(latitude) <= 90 && Math.abs(longitude) <= 180 ? new double[] {latitude, longitude} : null;
        } catch (NumberFormatException invalid) {
            return null;
        }
    }

    public static boolean setWeatherLocation(String raw) {
        if (parseLocation(raw) == null) return false;
        setString("locket_weather_location", raw.trim());
        return true;
    }

    /** Sub-option of the library video switch: keep a Motion Photo as its still image. */
    public static boolean isMotionPhotoStill() {
        return isEnabled(LocketPatchFeature.MOTION_STILL);
    }

    public static void setMotionPhotoStill(boolean still) {
        setEnabled(LocketPatchFeature.MOTION_STILL, still);
    }

    /** Persisted, because the host rebuilds old failed sends on every launch. */
    static synchronized boolean firstFailureReport(String id) {
        if (id == null || id.trim().isEmpty() || id.length() > 256 || id.indexOf('|') >= 0) return false;
        String seen = getString("locket_failed_sends", "|");
        if (seen.contains("|" + id + "|")) return false;
        seen += id + "|";
        if (seen.length() > 4000) seen = seen.substring(seen.indexOf('|', seen.length() - 4000));
        setString("locket_failed_sends", seen);
        return true;
    }

    /** "RRGGBB", or empty for the stock accent. */
    public static String getAccentColour() {
        return getString("locket_accent_colour", "");
    }

    public static boolean setAccentColour(String raw) {
        String value = raw == null ? "" : raw.trim().replace("#", "");
        if (!value.matches("[0-9a-fA-F]{6}")) return false;
        setString("locket_accent_colour", value);
        return true;
    }

    /** 0 keeps the real streak. */
    public static int getStreakDisplay() {
        try {
            return Math.max(0, Integer.parseInt(getString("locket_streak_display", "0")));
        } catch (NumberFormatException invalid) {
            return 0;
        }
    }

    public static boolean setStreakDisplay(String raw) {
        String value = raw == null ? "" : raw.trim();
        if (!value.matches("[0-9]{1,5}")) return false;
        setString("locket_streak_display", value);
        return true;
    }

    public static String getZoomStops() {
        return getString(KEY_ZOOM_STOPS, "0.5,1.0,2.0,3.0,5.0");
    }

    public static void setZoomStops(String csv) {
        if (LocketZoomRuntime.validEditorInput(csv)) {
            setString(KEY_ZOOM_STOPS, csv.trim());
        }
    }

    public static String getFilmPreset() {
        return getString(KEY_FILM_PRESET, "classic");
    }

    public static void setFilmPreset(String preset) {
        if (preset != null && !preset.trim().isEmpty()) {
            setString(KEY_FILM_PRESET, preset.trim().toLowerCase(Locale.ROOT));
        }
    }

    enum UiFlag {
        QUALITY("android_camera_quality_setting_enabled", "Camera quality setting", "Tùy chọn chất lượng ảnh"),
        SELFIE("android_camera_selfie_setting_enabled", "Selfie camera setting", "Tùy chọn camera trước"),
        ROTATE("android_orientation_rotation_enabled", "Camera rotation", "Xoay camera"),
        HAPTICS("android_haptics_enabled", "Haptic feedback", "Phản hồi rung"),
        CATCH_UP("android_catch_up_enabled", "Catch Up", "Xem nhanh"),
        FRIEND_CARD("android_history_friend_card_enabled", "Friend cards in history", "Thẻ bạn bè trong lịch sử"),
        QR("android_qr_code_discovery_tooltips_enabled", "QR tips", "Gợi ý mã QR"),
        FRAME("android_widget_frame_event_enabled", "Seasonal widget frame", "Khung tiện ích theo mùa"),
        HORSE("android_year_of_the_horse_icon_enabled", "Year of the Horse icon", "Biểu tượng năm Ngọ"),
        PRIVACY("android_privacy_choices_setting_enabled", "Show Privacy Choices", "Hiện mục lựa chọn quyền riêng tư", true),
        UPLOAD_ALERT("android_upload_failure_notification_enabled", "Upload failure notifications", "Thông báo khi đăng thất bại", true),
        USERNAME("android_username_suggestions_enabled", "Username suggestions", "Gợi ý tên người dùng", true),
        USERNAME_TIP("android_username_tip_enabled", "Username tip", "Mẹo đặt tên người dùng", true),
        HISTORY_ADS("android_history_ads_enabled", "Show ads in History", "Hiện quảng cáo trong lịch sử", true),
        SUBSCRIBE("android_subscribe_gold_button_enabled", "Show Gold subscription button", "Hiện nút đăng ký Gold", true),
        POPUPS_OFF("local_popups_off", "Skip promotional popups and tips",
                "B\u1ECF popup qu\u1EA3ng b\u00E1 v\u00E0 m\u1EB9o d\u00F9ng", true),
        REVIEW_OFF("local_review_off", "Skip review prompts after sending", "Bỏ lời nhắc đánh giá sau khi gửi", true),
        FRESH_CACHE("local_fresh_cache", "Cache limits for friends (1 h) and profiles (6 h)",
                "Giới hạn bộ nhớ đệm bạn bè 1 giờ, hồ sơ 6 giờ", true),
        HISTORY_SIZE("local_history_size", "Larger History pages and cache (36 / 750)",
                "Tăng số mục mỗi trang và bộ nhớ đệm Lịch sử (36 / 750)", true),
        THUMBNAIL_QUALITY("local_thumbnail_quality", "Thumbnail quality of at least 95%",
                "Chất lượng ảnh thu nhỏ tối thiểu 95%", true),
        GROUPS_HEARTBEAT("local_groups_heartbeat", "Slower group connection checks (5 min) to save data",
                "Giãn kiểm tra kết nối nhóm (5 phút) để tiết kiệm dữ liệu", true),
        QR_SCANNER("local_qr_scanner", "Profile QR code and scanner", "Mã QR hồ sơ và trình quét", true),
        ALL_SHARE("local_all_share", "All share destinations in History", "Đủ đích chia sẻ trong Lịch sử", true),
        SCREEN_BRIGHT("local_screen_bright", "Full screen brightness while Locket is open",
                "Sáng màn hình tối đa khi mở Locket", true),
        KEEP_SENT("local_keep_sent", "Save sent photos to Pictures/Locket (needs Photo Upload Size, Android 10+)",
                "Lưu ảnh đã gửi vào Pictures/Locket (cần Photo Upload Size, Android 10+)", true),
        TORCH("local_torch", "Keep the flashlight on with the camera (needs Hardware Button Zoom)",
                "Giữ đèn pin sáng khi dùng camera (cần Hardware Button Zoom)", true);

        boolean isPreset() {
            return key.startsWith("local_");
        }

        final String key, en, vi;
        final boolean additional;

        UiFlag(String key, String en, String vi) {
            this(key, en, vi, false);
        }

        UiFlag(String key, String en, String vi, boolean additional) {
            this.key = key;
            this.en = en;
            this.vi = vi;
            this.additional = additional;
        }

        static UiFlag[] group(boolean additional) {
            java.util.ArrayList<UiFlag> group = new java.util.ArrayList<>();
            for (UiFlag flag : values()) {
                if (flag.additional == additional && (flag != TORCH || !isApplied(LocketPatchFeature.KEEP_FLASH))) group.add(flag);
            }
            return group.toArray(new UiFlag[0]);
        }
    }

    private static final Set<String> UI_KEYS = new java.util.HashSet<>();
    static {
        for (UiFlag flag : UiFlag.values()) UI_KEYS.add(flag.key);
    }

    static boolean preset(UiFlag flag) {
        return isActive(LocketPatchFeature.FLAG_LAB) && "true".equals(getRemoteFlagOverrides().get(flag.key));
    }

    static Context appContext() {
        return appContext;
    }

    static boolean supportsUiFlag(String key) {
        return UI_KEYS.contains(key);
    }

    private static final class FlagSnapshot {
        final String raw;
        final Map<String, String> values;
        FlagSnapshot(String raw, Map<String, String> values) {
            this.raw = raw;
            this.values = Collections.unmodifiableMap(values);
        }
    }

    private static volatile FlagSnapshot flags;

    static boolean muteTouchFeedback() {
        if (!isActive(LocketPatchFeature.REFRESH_AWAKE)) return false;
        if (isActive(LocketPatchFeature.FLAG_LAB)) {
            String override = getRemoteFlagOverrides().get(UiFlag.HAPTICS.key);
            if ("true".equals(override)) return false;
            if ("false".equals(override)) return true;
        }
        return DisplayOption.MUTE.selected();
    }

    public static Map<String, String> getRemoteFlagOverrides() {
        String raw = getString(KEY_FLAG_OVERRIDES_JSON, "{}");
        FlagSnapshot cached = flags;
        if (cached != null && cached.raw.equals(raw)) return cached.values;
        Map<String, String> out = new HashMap<>();
        try {
            JSONObject obj = new JSONObject(raw);
            Iterator<String> keys = obj.keys();
            while (keys.hasNext()) {
                String k = keys.next();
                out.put(k, obj.optString(k, ""));
            }
        } catch (Throwable ignored) {
        }
        FlagSnapshot snapshot = new FlagSnapshot(raw, out);
        flags = snapshot;
        return snapshot.values;
    }

    public static synchronized void setRemoteFlagOverride(String key, String value) {
        if (key == null || key.trim().isEmpty()) return;
        Map<String, String> map = new HashMap<>(getRemoteFlagOverrides());
        if (value == null) {
            map.remove(key.trim());
        } else {
            map.put(key.trim(), value);
        }
        try {
            JSONObject obj = new JSONObject();
            for (Map.Entry<String, String> e : map.entrySet()) {
                obj.put(e.getKey(), e.getValue());
            }
            setString(KEY_FLAG_OVERRIDES_JSON, obj.toString());
        } catch (Throwable ignored) {
        }
    }

    public static String exportProfileJson() {
        try {
            JSONObject root = new JSONObject();
            root.put("app", "com.locket.Locket");
            root.put("schema", "kazexor.locket.native.v1");
            root.put("floating_pill", isFloatingPillEnabled());
            root.put("jpeg_quality_pct", getJpegQualityPct());
            root.put("accent_hex", getAccentHex());
            root.put("font_scale_pct", getFontScalePct());
            root.put("refresh_hz", getPreferredRefreshHz());
            for (DisplayOption option : DisplayOption.values()) root.put(option.key, option.selected());
            root.put("widget_interval_min", getWidgetIntervalMinutes());
            String zoomStops = getZoomStops();
            if (LocketZoomRuntime.validEditorInput(zoomStops)) root.put("zoom_stops", zoomStops);
            root.put("film_preset", getFilmPreset());
            if (isApplied(LocketPatchFeature.FRIEND_DND)) {
                root.put("dnd_start_hour", getDndStartHour());
                root.put("dnd_end_hour", getDndEndHour());
            }
            if (isApplied(LocketPatchFeature.FLAG_LAB)) {
                JSONObject flags = new JSONObject();
                for (Map.Entry<String, String> entry : getRemoteFlagOverrides().entrySet()) {
                    String value = entry.getValue();
                    if (supportsUiFlag(entry.getKey()) && ("true".equals(value) || "false".equals(value))) {
                        flags.put(entry.getKey(), Boolean.parseBoolean(value));
                    }
                }
                root.put("ui_flags", flags);
            }
            if (isApplied(LocketPatchFeature.QUICK_REACTIONS)) root.put("quick_reactions", getQuickReactions());
            JSONObject feats = new JSONObject();
            for (LocketPatchFeature f : LocketPatchFeature.values()) {
                if (hasLiveControl(f) && f != LocketPatchFeature.APP_LOCK) {
                    feats.put(f.id, isEnabled(f));
                }
            }
            root.put("features", feats);
            return root.toString(2);
        } catch (Throwable t) {
            return "{}";
        }
    }

    private static boolean inRange(JSONObject obj, String key, int min, int max) {
        if (!obj.has(key)) return true;
        Object value = obj.opt(key);
        return value instanceof Integer && (Integer) value >= min && (Integer) value <= max;
    }

    private static boolean validProfile(JSONObject root) {
        if (root.has("app") && !"com.locket.Locket".equals(root.opt("app"))) return false;
        if (root.has("schema") && !"kazexor.locket.native.v1".equals(root.opt("schema"))) return false;
        if (root.has("floating_pill") && !(root.opt("floating_pill") instanceof Boolean)) return false;
        if (root.has("quick_reactions") && (!(root.opt("quick_reactions") instanceof String)
                || !validReactions(root.optString("quick_reactions")))) return false;
        if (root.has("dnd_start_hour") != root.has("dnd_end_hour")
                || !inRange(root, "dnd_start_hour", 0, 23) || !inRange(root, "dnd_end_hour", 0, 23)
                || !inRange(root, "jpeg_quality_pct", 75, 100) || !inRange(root, "font_scale_pct", 80, 140)
                || !inRange(root, "widget_interval_min", 15, 240)) return false;
        for (DisplayOption option : DisplayOption.values()) {
            if (root.has(option.key) && !(root.opt(option.key) instanceof Boolean)) return false;
        }
        if (root.has("refresh_hz")) {
            Object hz = root.opt("refresh_hz");
            if (!Integer.valueOf(60).equals(hz) && !Integer.valueOf(90).equals(hz)
                    && !Integer.valueOf(120).equals(hz)) return false;
        }
        if (root.has("accent_hex") && !root.optString("accent_hex").matches("#?[0-9A-Fa-f]{6}")) return false;
        if (root.has("zoom_stops") && (!(root.opt("zoom_stops") instanceof String)
                || !LocketZoomRuntime.validEditorInput(root.optString("zoom_stops")))) return false;
        for (String key : new String[]{"accent_hex", "film_preset"}) {
            if (root.has(key) && (!(root.opt(key) instanceof String) || root.optString(key).trim().isEmpty())) return false;
        }
        for (String group : new String[]{"features", "ui_flags"}) {
            if (!root.has(group)) continue;
            JSONObject values = root.optJSONObject(group);
            if (values == null) return false;
            Iterator<String> keys = values.keys();
            while (keys.hasNext()) {
                String key = keys.next();
                if (!(values.opt(key) instanceof Boolean)) return false;
                if ("ui_flags".equals(group) && !supportsUiFlag(key)) return false;
            }
        }
        return true;
    }

    public static boolean importProfileJson(String raw) {
        if (raw == null || raw.trim().isEmpty()) return false;
        try {
            JSONObject root = new JSONObject(raw);
            if (!validProfile(root)) return false;
            if (root.has("quick_reactions") && isApplied(LocketPatchFeature.QUICK_REACTIONS)) {
                setQuickReactions(root.getString("quick_reactions"));
            }
            if (root.has("dnd_start_hour") && isApplied(LocketPatchFeature.FRIEND_DND)) {
                setDndWindow(root.getInt("dnd_start_hour"), root.getInt("dnd_end_hour"));
            }
            if (root.has("ui_flags") && isApplied(LocketPatchFeature.FLAG_LAB)) {
                setString(KEY_FLAG_OVERRIDES_JSON, root.getJSONObject("ui_flags").toString());
            }
            if (root.has("floating_pill")) setFloatingPillEnabled(root.optBoolean("floating_pill", false));
            if (root.has("jpeg_quality_pct")) setJpegQualityPct(root.optInt("jpeg_quality_pct", 92));
            if (root.has("accent_hex")) setAccentHex(root.optString("accent_hex", "#FFB800"));
            if (root.has("font_scale_pct")) setFontScalePct(root.optInt("font_scale_pct", 100));
            if (isApplied(LocketPatchFeature.REFRESH_AWAKE)) {
                for (DisplayOption option : DisplayOption.values()) {
                    if (root.has(option.key)) option.select(root.getBoolean(option.key));
                }
            }
            if (root.has("refresh_hz")) setPreferredRefreshHz(root.optInt("refresh_hz", 120));
            if (root.has("widget_interval_min")) setWidgetIntervalMinutes(root.optInt("widget_interval_min", 30));
            if (root.has("zoom_stops")) setZoomStops(root.optString("zoom_stops", "0.5,1.0,2.0,3.0,5.0"));
            if (root.has("film_preset")) setFilmPreset(root.optString("film_preset", "classic"));
            JSONObject feats = root.optJSONObject("features");
            if (feats != null) {
                Iterator<String> it = feats.keys();
                while (it.hasNext()) {
                    String k = it.next();
                    LocketPatchFeature f = LocketPatchFeature.fromId(k);
                    if (hasLiveControl(f) && f != LocketPatchFeature.APP_LOCK) {
                        setEnabled(f, feats.optBoolean(k, f.defaultEnabled));
                    }
                }
            }
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    public static void resetAllForTests() {
        APPLIED_IDS.clear();
        MEM_BOOLS.clear();
        MEM_INTS.clear();
        MEM_STRINGS.clear();
        if (prefs != null) {
            try {
                prefs.edit().clear().apply();
            } catch (Throwable ignored) {
            }
        }
    }

    static boolean getBool(String key, boolean defVal) {
        Boolean cached = MEM_BOOLS.get(key);
        if (cached != null) return cached;
        SharedPreferences p = prefs;
        if (p != null) {
            try {
                boolean v = p.getBoolean(key, defVal);
                MEM_BOOLS.put(key, v);
                return v;
            } catch (Throwable ignored) {
            }
        }
        return defVal;
    }

    static void setBool(String key, boolean val) {
        MEM_BOOLS.put(key, val);
        SharedPreferences p = prefs;
        if (p != null) {
            try {
                p.edit().putBoolean(key, val).apply();
            } catch (Throwable ignored) {
            }
        }
    }

    static int getInt(String key, int defVal) {
        Integer cached = MEM_INTS.get(key);
        if (cached != null) return cached;
        SharedPreferences p = prefs;
        if (p != null) {
            try {
                int v = p.getInt(key, defVal);
                MEM_INTS.put(key, v);
                return v;
            } catch (Throwable ignored) {
            }
        }
        return defVal;
    }

    static void setInt(String key, int val) {
        MEM_INTS.put(key, val);
        SharedPreferences p = prefs;
        if (p != null) {
            try {
                p.edit().putInt(key, val).apply();
            } catch (Throwable ignored) {
            }
        }
    }

    static String getString(String key, String defVal) {
        String cached = MEM_STRINGS.get(key);
        if (cached != null) return cached;
        SharedPreferences p = prefs;
        if (p != null) {
            try {
                String v = p.getString(key, defVal);
                if (v != null) {
                    MEM_STRINGS.put(key, v);
                    return v;
                }
            } catch (Throwable ignored) {
            }
        }
        return defVal;
    }

    static void setString(String key, String val) {
        if (val == null) {
            MEM_STRINGS.remove(key);
        } else {
            MEM_STRINGS.put(key, val);
        }
        SharedPreferences p = prefs;
        if (p != null) {
            try {
                p.edit().putString(key, val).apply();
            } catch (Throwable ignored) {
            }
        }
    }
}
