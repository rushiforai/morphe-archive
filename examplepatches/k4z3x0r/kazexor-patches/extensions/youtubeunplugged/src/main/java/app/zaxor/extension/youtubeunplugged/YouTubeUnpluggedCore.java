// extensions/youtubeunplugged/src/main/java/app/zaxor/extension/youtubeunplugged/YouTubeUnpluggedCore.java
// Java / Android API 26+ / Unified YouTube TV Mobile X0R Core, DAI Disabler, Ping Filter, Speed & Gestures
// GPL-3.0 credits: semicoloncolonel/mobile-morphe-patches, MorpheApp

package app.zaxor.extension.youtubeunplugged;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import org.json.JSONObject;

import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import app.zaxor.aurora.AuroraI18n;

@SuppressWarnings("unused")
public final class YouTubeUnpluggedCore {

    public enum Feature {
        SKIP_ADS("skip_ads", "ytu_skip_ads", true, false,
                "Skip VOD & DVR Ads", "Chặn quảng cáo VOD & DVR",
                "Disables Google DAI on VOD/DVR streams and blocks client overlay/pause ads.",
                "Tắt quảng cáo Google DAI trên video theo yêu cầu, DVR và quảng cáo lớp phủ."),
        MASK_LIVE_ADS("mask_live_ads", "ytu_mask_live_ads", false, false,
                "Mask Live Ad Breaks", "Che & tắt tiếng quảng cáo trực tiếp",
                "Covers and mutes YouTube TV DAI-inserted live ad breaks cleanly.",
                "Che màn hình và tắt tiếng đoạn quảng cáo chèn trong khung live break."),
        BLOCK_TELEMETRY("block_telemetry", "ytu_block_telemetry", false, false,
                "Block Telemetry & Pings", "Chặn Telemetry & Ping theo dõi",
                "Blocks QoE/ad pings and log_event batches while preserving playback resume & watch history.",
                "Chặn ping QoE/quảng cáo và log_event, giữ nguyên lịch sử và vị trí xem."),
        FIX_PIP("fix_pip", "ytu_fix_pip", true, false,
                "Fix Picture-in-Picture", "Sửa lỗi Hình trong Hình (PiP)",
                "Locks the PiP window to the video's aspect ratio so it never flickers.",
                "Giữ tỷ lệ cửa sổ PiP ổn định theo khung hình video, không bị giật nháy."),
        HIDE_RATING_PROMPT("hide_rating_prompt", "ytu_hide_rating", true, false,
                "Hide Rating Prompt", "Ẩn nhắc đánh giá Google Play",
                "Suppresses the Google Play rate-this-app bottom sheet.",
                "Tắt hoàn toàn bảng nhắc đánh giá ứng dụng của Google Play."),
        HIDE_PROMPTS_PROMOS("hide_prompts_promos", "ytu_hide_promos", false, false,
                "Hide Prompts & Promos", "Ẩn banner & hộp thoại quảng bá",
                "Hides promo banners, app tours, and the Watch on YouTube prompt.",
                "Ẩn các banner giới thiệu, tour hướng dẫn và hộp thoại mở YouTube."),
        HIDE_MEMBERSHIP_UPSELL("hide_membership_upsell", "ytu_hide_upsell", false, false,
                "Hide Membership Upsell", "Ẩn mục mua gói bổ sung",
                "Hides Add to membership shelves on the home screen and search results.",
                "Ẩn kệ mời nâng cấp gói Add to membership ở trang chủ và tìm kiếm."),
        DISABLE_LIVE_PREVIEWS("disable_live_previews", "ytu_no_live_preview", false, false,
                "Disable Live Channel Previews", "Tắt xem trước kênh trực tiếp",
                "Shows static still thumbnails on channel tiles so live scores are not spoiled.",
                "Hiển thị ảnh tĩnh thay vì phát xem trước kênh để không lộ tỷ số thể thao."),
        CHANGE_SKIP_INTERVAL("change_skip_interval", "ytu_skip_interval", false, false,
                "Custom Skip Interval", "Tùy chỉnh bước tua nhanh",
                "Changes how many seconds skip buttons and double-tap jump in the player.",
                "Đổi số giây tua tới/lui cho nút bấm và chạm đúp trên trình phát."),
        SET_PLAYBACK_SPEED("set_playback_speed", "ytu_playback_speed", false, false,
                "Default Playback Speed", "Tốc độ phát mặc định",
                "Starts videos at your preferred speed (0.75x–2.0x) inside the X0R Hub.",
                "Tự động áp dụng tốc độ phát mong muốn (0.75x–2.0x) khi mở video."),
        PRESS_HOLD_SPEED("press_hold_speed", "ytu_hold_speed", false, false,
                "Press & Hold Speed Boost", "Nhấn giữ tăng tốc phát",
                "Hold your finger on the player to boost speed, release to return to normal.",
                "Nhấn giữ ngón tay trên màn hình phát để tăng tốc độ, thả ra trở về bình thường."),
        START_HIGH_QUALITY("start_high_quality", "ytu_high_quality", false, false,
                "Start at High Quality", "Bắt đầu ở chất lượng cao",
                "Starts recordings and VOD at high bitrate immediately instead of low quality.",
                "Khởi phát video VOD và bản ghi ở độ phân giải cao ngay từ đầu."),
        GESTURE_SLIDERS("gesture_sliders", "ytu_gestures", false, false,
                "Volume & Brightness Sliders", "Vuốt chỉnh âm lượng & độ sáng",
                "Slide vertically on fullscreen left for brightness and right for volume.",
                "Vuốt dọc bên trái để chỉnh độ sáng và bên phải để chỉnh âm lượng khi toàn màn hình."),
        GMSCORE_SUPPORT("gmscore_support", "ytu_gmscore", true, true,
                "GmsCore Support (MicroG)", "Hỗ trợ GmsCore (MicroG)",
                "Signs in with Google through MicroG-RE / GmsCore instead of Play Services.",
                "Đăng nhập tài khoản Google thông qua MicroG-RE / GmsCore."),
        CHANGE_APP_NAME("change_app_name", "ytu_app_name", false, true,
                "Change App Name", "Đổi tên ứng dụng",
                "Renames YouTube TV on your launcher home screen.",
                "Đổi tên hiển thị ứng dụng YouTube TV trên màn hình chính."),
        METERED_CELLULAR_BITRATE_GUARD("metered_cellular_bitrate_guard", "ytu_metered_cellular_bitrate_guard", true, false,
                "Metered Cellular Bitrate Guard", "Giới hạn băng thông khi dùng 4G/5G",
                "Caps live TV streaming bitrate on metered cellular networks to prevent excess mobile data use.",
                "Tự giới hạn bitrate luồng phát trực tiếp khi dùng mạng di động 4G/5G để tiết kiệm dung lượng."),
        HIGH_CONTRAST_LIVE_CAPTIONS("high_contrast_live_captions", "ytu_high_contrast_live_captions", true, false,
                "High-Contrast Live Captions (WCAG AA)", "Phụ đề trực tiếp tương phản cao",
                "Enforces crisp white-on-black WCAG AA live closed captions with boosted legibility scale.",
                "Áp dụng kiểu phụ đề trực tiếp trắng trên nền đen rõ nét chuẩn WCAG AA dễ theo dõi."),
        SLEEP_TIMER_LIVE_TV("sleep_timer_live_tv", "ytu_sleep_timer_live_tv", true, false,
                "Sleep Timer for Live TV", "Hẹn giờ tắt phát truyền hình trực tiếp",
                "Configurable sleep countdown timer (15–180 min) for hands-free bedtime live TV viewing.",
                "Hẹn giờ đếm ngược (15–180 phút) tự ngắt phát truyền hình trực tiếp khi bạn ngủ quên."),
        VOLUME_KEY_FINE_STEP("volume_key_fine_step", "ytu_volume_key_fine_step", true, false,
                "Volume Key Fine Step", "Chỉnh âm lượng bước nhỏ siêu mượt",
                "Uses fine-grained 3% volume increments for precise audio control on mobile devices.",
                "Chia nhỏ bước tăng giảm âm lượng 3% để tinh chỉnh êm ái hơn khi xem ban đêm."),
        THERMAL_STREAM_GOVERNOR("thermal_stream_governor", "ytu_thermal_stream_governor", true, false,
                "Thermal Stream Governor", "Điều tiết luồng phát theo nhiệt độ máy",
                "Steps down recommended video resolution when thermal throttling or low battery is detected.",
                "Tự giảm độ phân giải đề xuất khi máy quá nóng hoặc pin yếu giúp giảm giật lag và nóng máy."),
        LOCAL_CHANNEL_FAVORITES_NOTES("local_channel_favorites_notes", "ytu_local_channel_favorites_notes", true, false,
                "Local Channel Favorites & Notes", "Sổ kênh yêu thích & Ghi chú cục bộ",
                "Saves favorite channels and live show reminders strictly on-device with offline JSON backup.",
                "Lưu danh sách kênh yêu thích và ghi chú lịch chiếu cục bộ 100% kèm sao lưu JSON ngoại tuyến.");

        public final String featureId;
        public final String prefKey;
        public final boolean defaultEnabled;
        public final boolean buildTimeOnly;
        public final String titleEn, titleVi, descEn, descVi;

        Feature(String id, String key, boolean def, boolean bt, String te, String tv, String de, String dv) {
            this.featureId = id; this.prefKey = key; this.defaultEnabled = def; this.buildTimeOnly = bt;
            this.titleEn = te; this.titleVi = tv; this.descEn = de; this.descVi = dv;
        }
        public String title() { return t(titleEn, titleVi); }
        public String desc() { return t(descEn, descVi); }
    }

    private static final String PREFS = "zaxor_youtubeunplugged_patches";
    private static final String KEY_LANG = "ytu_language";
    private static final String KEY_PAUSE = "ytu_master_pause";
    private static final String KEY_SKIP_SEC = "ytu_skip_seconds";
    private static final String KEY_SPEED = "ytu_speed_x100";
    private static final String KEY_HOLD_SPEED = "ytu_hold_speed_x100";

    private static final Set<String> APPLIED = Collections.newSetFromMap(new ConcurrentHashMap<>());
    private static final Map<String, AtomicInteger> HITS = new ConcurrentHashMap<>();
    private static final AtomicBoolean INIT = new AtomicBoolean(false);
    private static volatile SharedPreferences prefs;
    private static volatile String daiLambdaClassName = "";
    private static volatile Object lastController;
    private static volatile WeakReference<Activity> topActivity = new WeakReference<>(null);

    private YouTubeUnpluggedCore() {}

    public static void markApplied(String id) { if (id != null && !id.isEmpty()) APPLIED.add(id); }
    public static boolean isApplied(Feature f) { return f != null && APPLIED.contains(f.featureId); }
    public static int getAppliedCount() { return APPLIED.size(); }

    public static void init(Context ctx) {
        if (ctx == null) return;
        Context app = ctx.getApplicationContext();
        Context t = app != null ? app : ctx;
        if (prefs == null) {
            synchronized (YouTubeUnpluggedCore.class) {
                if (prefs == null) prefs = t.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            }
        }
    }
    static void initForTests(SharedPreferences p) { prefs = p; }
    static void clearForTests() {
        APPLIED.clear(); HITS.clear(); prefs = null; daiLambdaClassName = "";
        topActivity = new WeakReference<>(null);
    }

    public static void onApplicationCreate(Application app) {
        if (app == null || !INIT.compareAndSet(false, true)) return;
        init(app);
        YouTubeUnpluggedWaveVHelpers.init(app);
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override public void onActivityCreated(Activity a, Bundle b) { init(a); YouTubeUnpluggedWaveVHelpers.init(a); handleDeepLink(a, a.getIntent()); }
            @Override public void onActivityStarted(Activity a) {}
            @Override public void onActivityResumed(Activity a) {
                if (a != null && !(a instanceof YouTubeUnpluggedSettingsActivity)) {
                    topActivity = new WeakReference<>(a);
                }
                YouTubeUnpluggedWaveVHelpers.onActivityResumed(a);
            }
            @Override public void onActivityPaused(Activity a) { YouTubeUnpluggedWaveVHelpers.onActivityPaused(a); }
            @Override public void onActivityStopped(Activity a) {}
            @Override public void onActivitySaveInstanceState(Activity a, Bundle b) {}
            @Override public void onActivityDestroyed(Activity a) {
                YouTubeUnpluggedWaveVHelpers.onActivityDestroyed(a);
                if (topActivity.get() == a) topActivity = new WeakReference<>(null);
            }
        });
    }

    public static Activity getActiveActivity() {
        Activity a = topActivity.get();
        return (a != null && !a.isFinishing() && !a.isDestroyed()) ? a : null;
    }

    public static void onActivityNewIntent(Activity a, Intent i) { handleDeepLink(a, i); }

    private static void handleDeepLink(Activity a, Intent i) {
        if (a == null || i == null || a instanceof YouTubeUnpluggedSettingsActivity) return;
        Uri d = i.getData();
        if (d != null && "zaxor-youtubeunplugged".equalsIgnoreCase(d.getScheme()) && "settings".equalsIgnoreCase(d.getHost())) {
            i.setData(null);
            new Handler(Looper.getMainLooper()).post(() -> openSettingsHub(a));
        }
    }

    public static void openSettingsHub(Context ctx) {
        if (ctx == null) return;
        try {
            Intent i = new Intent(ctx, YouTubeUnpluggedSettingsActivity.class);
            if (!(ctx instanceof Activity)) i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ctx.startActivity(i);
        } catch (Throwable ignored) {}
    }

    public static String getLanguage() { SharedPreferences p = prefs; return p == null ? "auto" : p.getString(KEY_LANG, "auto"); }
    public static void setLanguage(String lang) {
        String c = AuroraI18n.normalizeMode(lang);
        AuroraI18n.syncActiveLanguageMode(c);
        SharedPreferences p = prefs;
        if (p != null) p.edit().putString(KEY_LANG, c).commit();
    }
    public static boolean isVi() { String l = getLanguage(); AuroraI18n.syncActiveLanguageMode(l); return AuroraI18n.isVietnamese(l); }
    public static String t(String en, String vi) { String l = getLanguage(); AuroraI18n.syncActiveLanguageMode(l); return AuroraI18n.selectEnViOrTr(l, en, vi); }

    public static boolean isMasterPaused() { SharedPreferences p = prefs; return p != null && p.getBoolean(KEY_PAUSE, false); }
    public static void setMasterPaused(boolean v) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putBoolean(KEY_PAUSE, v).commit();
        YouTubeUnpluggedWaveVHelpers.syncActivityState(getActiveActivity());
    }

    public static boolean isToggledOn(Feature f) {
        if (f == null) return false;
        SharedPreferences p = prefs;
        return p == null ? f.defaultEnabled : (p.contains(f.prefKey) ? p.getBoolean(f.prefKey, f.defaultEnabled) : f.defaultEnabled);
    }
    public static boolean isActive(Feature f) { return f != null && isApplied(f) && !isMasterPaused() && isToggledOn(f); }
    public static void setEnabled(Feature f, boolean on) {
        SharedPreferences p = prefs;
        if (f != null && p != null) p.edit().putBoolean(f.prefKey, on).commit();
        YouTubeUnpluggedWaveVHelpers.syncActivityState(getActiveActivity());
    }

    public static int getActiveCount() {
        int c = 0;
        for (Feature f : Feature.values()) {
            if (!isApplied(f)) continue;
            if (f.buildTimeOnly || isActive(f)) c++;
        }
        return c;
    }

    // ---- Numeric Preferences ----
    public static int getSkipIntervalSeconds() { SharedPreferences p = prefs; return p == null ? 15 : Math.max(5, Math.min(60, p.getInt(KEY_SKIP_SEC, 15))); }
    public static void setSkipIntervalSeconds(int sec) { SharedPreferences p = prefs; if (p != null) p.edit().putInt(KEY_SKIP_SEC, Math.max(5, Math.min(60, sec))).commit(); }

    public static float getPlaybackSpeed() { SharedPreferences p = prefs; int v = p == null ? 100 : p.getInt(KEY_SPEED, 100); return Math.max(0.5f, Math.min(2.5f, v / 100f)); }
    public static void setPlaybackSpeed(float spd) { SharedPreferences p = prefs; if (p != null) p.edit().putInt(KEY_SPEED, Math.round(Math.max(0.5f, Math.min(2.5f, spd)) * 100f)).commit(); }

    public static float getHoldSpeed() { SharedPreferences p = prefs; int v = p == null ? 200 : p.getInt(KEY_HOLD_SPEED, 200); return Math.max(1.25f, Math.min(3.0f, v / 100f)); }
    public static void setHoldSpeed(float spd) { SharedPreferences p = prefs; if (p != null) p.edit().putInt(KEY_HOLD_SPEED, Math.round(Math.max(1.25f, Math.min(3.0f, spd)) * 100f)).commit(); }

    // ---- Runtime DEX Bridge Hooks ----

    public static void setDaiLambdaClass(String clsName) {
        if (clsName != null && !clsName.isEmpty()) daiLambdaClassName = clsName;
    }

    public static void setController(Object controller) { lastController = controller; }

    public static void onCuePointProvider(Object provider) {
        Activity act = getActiveActivity();
        if (act != null) {
            YouTubeUnpluggedWaveVHelpers.applyMeteredCellularBitrateGuard(act);
            YouTubeUnpluggedWaveVHelpers.applyThermalStreamGovernor(act);
        }
        if (provider == null || !isActive(Feature.SKIP_ADS)) return;
        hit(Feature.SKIP_ADS.featureId);
        try {
            if (!daiLambdaClassName.isEmpty()) {
                Class<?> lambdaCls = Class.forName(daiLambdaClassName, false, provider.getClass().getClassLoader());
                for (Constructor<?> ctor : lambdaCls.getDeclaredConstructors()) {
                    if (ctor.getParameterTypes().length == 1 && ctor.getParameterTypes()[0].isInstance(provider)) {
                        ctor.setAccessible(true);
                        Object runnable = ctor.newInstance(provider);
                        if (runnable instanceof Runnable) {
                            ((Runnable) runnable).run();
                            return;
                        }
                    }
                }
            }
            for (Method m : provider.getClass().getDeclaredMethods()) {
                if ("nativeSetDaiDisabledByNoConfig".equals(m.getName()) && m.getParameterTypes().length == 0) {
                    m.setAccessible(true);
                    m.invoke(provider);
                    return;
                }
            }
        } catch (Throwable ignored) {}
    }

    public static boolean isSkipAdsActive() {
        boolean on = isActive(Feature.SKIP_ADS);
        if (on) hit(Feature.SKIP_ADS.featureId);
        return on;
    }

    public static boolean isMaskLiveAdsActive() {
        boolean on = isActive(Feature.MASK_LIVE_ADS);
        if (on) hit(Feature.MASK_LIVE_ADS.featureId);
        return on;
    }

    public static boolean shouldBlockPing(Uri uri) {
        if (uri == null || !isActive(Feature.BLOCK_TELEMETRY)) return false;
        String u = uri.toString().toLowerCase(Locale.ROOT);
        if (u.contains("/api/stats/watchtime") || u.contains("/api/stats/playback") || u.contains("heartbeat")) return false;
        if (u.contains("/api/stats/qoe") || u.contains("/api/stats/atr") || u.contains("pagead")
                || u.contains("doubleclick") || u.contains("/ptracking") || u.contains("error_204")) {
            hit(Feature.BLOCK_TELEMETRY.featureId);
            return true;
        }
        return false;
    }

    public static boolean isBlockTelemetryActive() {
        boolean on = isActive(Feature.BLOCK_TELEMETRY);
        if (on) hit(Feature.BLOCK_TELEMETRY.featureId);
        return on;
    }

    public static boolean isHideRatingPromptActive() { return isActive(Feature.HIDE_RATING_PROMPT); }
    public static boolean isHidePromptsActive() { return isActive(Feature.HIDE_PROMPTS_PROMOS); }
    public static boolean isHideMembershipUpsellActive() { return isActive(Feature.HIDE_MEMBERSHIP_UPSELL); }
    public static boolean isDisableLivePreviewsActive() { return isActive(Feature.DISABLE_LIVE_PREVIEWS); }
    public static boolean isFixPipActive() { return isActive(Feature.FIX_PIP); }
    public static boolean isStartHighQualityActive() { return isActive(Feature.START_HIGH_QUALITY); }
    public static boolean isGesturesActive() { return isActive(Feature.GESTURE_SLIDERS); }

    public static void showSleepTimerDialog(final Activity host, final Runnable onChanged) {
        if (host == null || host.isFinishing() || host.isDestroyed()) return;
        YouTubeUnpluggedWaveVHelpers.init(host);
        final int[] presets = new int[]{0, 15, 30, 45, 60, 90, 120, 180};
        String[] labels = new String[]{
                t("Off (Cancel Timer)", "Tắt (Hủy hẹn giờ)"),
                t("15 minutes", "15 phút"),
                t("30 minutes", "30 phút"),
                t("45 minutes", "45 phút"),
                t("60 minutes", "60 phút"),
                t("90 minutes", "90 phút"),
                t("120 minutes", "120 phút"),
                t("180 minutes", "180 phút")
        };
        long remSec = YouTubeUnpluggedWaveVHelpers.getSleepRemainingSeconds(System.currentTimeMillis());
        String title = remSec > 0L
                ? t("Live TV Sleep Timer (" + ((remSec + 59) / 60) + "m left)", "Hẹn giờ ngủ Live TV (còn " + ((remSec + 59) / 60) + " phút)")
                : t("Live TV Sleep Timer", "Hẹn giờ ngủ Live TV");
        new AlertDialog.Builder(host)
                .setTitle(title)
                .setItems(labels, (d, which) -> {
                    int mins = presets[which];
                    if (mins <= 0) {
                        YouTubeUnpluggedWaveVHelpers.cancelSleepTimer();
                        Toast.makeText(host, t("Sleep timer cancelled", "Đã hủy hẹn giờ ngủ"), Toast.LENGTH_SHORT).show();
                    } else {
                        YouTubeUnpluggedWaveVHelpers.armSleepTimerMinutes(mins, System.currentTimeMillis());
                        Toast.makeText(host, t("Sleep timer set for " + mins + " min", "Đã hẹn giờ ngủ sau " + mins + " phút"), Toast.LENGTH_SHORT).show();
                    }
                    if (onChanged != null) onChanged.run();
                })
                .setNegativeButton(t("Close", "Đóng"), null)
                .show();
    }

    public static void showChannelFavoritesNotesDialog(final Activity host) {
        if (host == null || host.isFinishing() || host.isDestroyed()) return;
        YouTubeUnpluggedWaveVHelpers.init(host);
        final Map<String, String> notes = YouTubeUnpluggedWaveVHelpers.getChannelNotes();
        final String[] keys = notes.keySet().toArray(new String[0]);
        final String[] items = new String[keys.length];
        for (int i = 0; i < keys.length; i++) {
            items[i] = keys[i] + " — " + notes.get(keys[i]);
        }
        AlertDialog.Builder b = new AlertDialog.Builder(host)
                .setTitle(t("Channel Favorites & Notes (" + keys.length + ")", "Kênh yêu thích & Ghi chú (" + keys.length + ")"))
                .setPositiveButton(t("Add Note", "Thêm mới"), (d, w) -> showAddChannelNoteDialog(host))
                .setNeutralButton(t("Export / Import", "Xuất / Nhập"), (d, w) -> showChannelNotesJsonDialog(host))
                .setNegativeButton(t("Close", "Đóng"), null);
        if (items.length == 0) {
            b.setMessage(t("No local channel notes saved yet. Tap 'Add Note' to store favorite channel numbers or show times.",
                    "Chưa có ghi chú kênh nào. Nhấn 'Thêm mới' để lưu kênh yêu thích hoặc lịch phát sóng."));
        } else {
            b.setItems(items, (d, which) -> {
                final String targetChannel = keys[which];
                new AlertDialog.Builder(host)
                        .setTitle(targetChannel)
                        .setMessage(notes.get(targetChannel))
                        .setPositiveButton(t("Remove", "Xóa"), (dd, ww) -> {
                            YouTubeUnpluggedWaveVHelpers.removeChannelNote(targetChannel);
                            showChannelFavoritesNotesDialog(host);
                        })
                        .setNegativeButton(t("Back", "Quay lại"), (dd, ww) -> showChannelFavoritesNotesDialog(host))
                        .show();
            });
        }
        b.show();
    }

    private static void showAddChannelNoteDialog(final Activity host) {
        LinearLayout box = new LinearLayout(host);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(36, 18, 36, 12);
        final EditText chInput = new EditText(host);
        chInput.setHint(t("Channel (e.g. ESPN, NBC 4)", "Tên kênh (VD: ESPN, VTV3)"));
        final EditText noteInput = new EditText(host);
        noteInput.setHint(t("Schedule or note", "Lịch chiếu hoặc ghi chú"));
        box.addView(chInput);
        box.addView(noteInput);
        new AlertDialog.Builder(host)
                .setTitle(t("Add Favorite Channel Note", "Thêm ghi chú kênh yêu thích"))
                .setView(box)
                .setPositiveButton(t("Save", "Lưu"), (d, w) -> {
                    boolean ok = YouTubeUnpluggedWaveVHelpers.addChannelNote(
                            chInput.getText().toString(), noteInput.getText().toString());
                    Toast.makeText(host, ok
                            ? t("Channel note saved locally", "Đã lưu ghi chú kênh cục bộ")
                            : t("Could not save note (check input or enable feature)", "Không thể lưu (kiểm tra nội dung hoặc bật tính năng)"),
                            Toast.LENGTH_SHORT).show();
                    showChannelFavoritesNotesDialog(host);
                })
                .setNegativeButton(t("Cancel", "Hủy"), null)
                .show();
    }

    private static void showChannelNotesJsonDialog(final Activity host) {
        final String exported = YouTubeUnpluggedWaveVHelpers.exportNotesJson();
        final EditText jsonInput = new EditText(host);
        jsonInput.setText(exported);
        new AlertDialog.Builder(host)
                .setTitle(t("Channel Notes JSON", "JSON Kênh yêu thích"))
                .setView(jsonInput)
                .setPositiveButton(t("Import", "Nhập JSON"), (d, w) -> {
                    boolean ok = YouTubeUnpluggedWaveVHelpers.importNotesJson(jsonInput.getText().toString());
                    Toast.makeText(host, ok
                            ? t("Channel notes imported", "Đã nhập ghi chú kênh")
                            : t("Invalid JSON schema", "Định dạng JSON không hợp lệ"), Toast.LENGTH_SHORT).show();
                    showChannelFavoritesNotesDialog(host);
                })
                .setNeutralButton(t("Copy", "Sao chép"), (d, w) -> {
                    try {
                        ClipboardManager cm = (ClipboardManager) host.getSystemService(Context.CLIPBOARD_SERVICE);
                        if (cm != null) {
                            cm.setPrimaryClip(ClipData.newPlainText("zaxor_ytu_channel_notes", exported));
                            Toast.makeText(host, t("Copied JSON", "Đã sao chép JSON"), Toast.LENGTH_SHORT).show();
                        }
                    } catch (Throwable ignored) {}
                })
                .setNegativeButton(t("Close", "Đóng"), null)
                .show();
    }

    public static String exportJson() {
        try {
            JSONObject root = new JSONObject();
            root.put("schema", "zaxor-youtubeunplugged-v1");
            root.put(KEY_LANG, getLanguage());
            root.put(KEY_SKIP_SEC, getSkipIntervalSeconds());
            JSONObject f = new JSONObject();
            for (Feature feat : Feature.values()) if (!feat.buildTimeOnly) f.put(feat.prefKey, isToggledOn(feat));
            root.put("features", f);
            return root.toString(2);
        } catch (Throwable e) { return "{}"; }
    }

    public static boolean importJson(String raw) {
        if (raw == null || raw.length() > 65536) return false;
        try {
            JSONObject root = new JSONObject(raw);
            if (!"zaxor-youtubeunplugged-v1".equals(root.optString("schema"))) return false;
            SharedPreferences p = prefs;
            if (p != null) {
                SharedPreferences.Editor ed = p.edit();
                JSONObject f = root.optJSONObject("features");
                if (f != null) {
                    Set<String> allowed = new HashSet<>();
                    for (Feature feat : Feature.values()) if (!feat.buildTimeOnly) allowed.add(feat.prefKey);
                    Iterator<String> it = f.keys();
                    while (it.hasNext()) {
                        String k = it.next();
                        if (allowed.contains(k) && f.opt(k) instanceof Boolean) ed.putBoolean(k, (Boolean) f.opt(k));
                    }
                }
                ed.commit();
            }
            return true;
        } catch (Throwable e) { return false; }
    }

    static void hit(String id) { HITS.computeIfAbsent(id, k -> new AtomicInteger(0)).incrementAndGet(); }
    public static String formatHits() {
        if (HITS.isEmpty()) return t("No YouTube TV hooks fired yet.", "Chưa ghi nhận lượt hook YouTube TV nào.");
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, AtomicInteger> e : HITS.entrySet()) sb.append("• ").append(e.getKey()).append(": ").append(e.getValue().get()).append('\n');
        return sb.toString().trim();
    }
}
