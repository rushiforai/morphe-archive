// extensions/youtubevr/src/main/java/app/zaxor/extension/youtubevr/YouTubeVrCore.java
// Java / Android API 26+ / Unified YouTube VR (Meta Quest) X0R Core, Ad Hooks, SponsorBlock, Quality & QUIC
// GPL-3.0 credits: commit-regrets/morphe-youtube-vr-patches, MorpheApp

package app.zaxor.extension.youtubevr;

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
import android.text.InputType;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import org.json.JSONObject;

import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import app.zaxor.aurora.AuroraI18n;

@SuppressWarnings("unused")
public final class YouTubeVrCore {

    public enum Feature {
        HIDE_ADS("hide_ads", "ytvr_hide_ads", true, false,
                "Hide Video & Pre-Roll Ads", "Chặn quảng cáo video & pre-roll VR",
                "Disables AdBreakRenderer, AdBreakRequest, PlayerBytes slots/layout, and SABR cue-point ad lists.",
                "Chặn toàn bộ quảng cáo pre-roll, mid-roll và danh sách cue-point quảng cáo trong VR."),
        SPONSORBLOCK("sponsorblock", "ytvr_sponsorblock", true, false,
                "SponsorBlock Auto-Skip", "Tự động bỏ qua SponsorBlock",
                "Skips sponsor, intro, outro, and interaction-reminder segments in VR playback.",
                "Tự động lướt qua đoạn tài trợ, mở đầu và kết thúc khi xem VR."),
        DEFAULT_VIDEO_QUALITY("default_video_quality", "ytvr_quality", true, false,
                "Default Video Quality (Up to 8K)", "Chất lượng video mặc định (Tới 8K)",
                "Starts every VR video at your chosen resolution cap (Auto, 1080p, 1440p, 4K, 8K).",
                "Tự động chọn độ phân giải khởi phát cho mọi video VR (Auto, 1080p, 1440p, 4K, 8K)."),
        QUIC_HTTP3("quic_http3", "ytvr_quic", true, false,
                "QUIC (HTTP/3) Transport", "Giao thức QUIC (HTTP/3)",
                "Controls Cronet UDP/QUIC transport; turn off on networks throttling UDP 443 to force TCP/TLS.",
                "Bật/tắt truyền tải Cronet QUIC/UDP; tắt nếu mạng chặn UDP 443 để ép TCP/TLS."),
        VIEWER_DISCRETION("viewer_discretion", "ytvr_viewer_discretion", true, false,
                "Remove Viewer Discretion Dialog", "Tự xác nhận hộp thoại cảnh báo",
                "Automatically accepts viewer discretion confirmation dialogs for eligible videos.",
                "Tự động xác nhận hộp thoại cảnh báo nội dung (không bỏ qua giới hạn tuổi)."),
        SPOOF_APP_VERSION("spoof_app_version", "ytvr_spoof_ver", true, true,
                "Spoof App Version", "Giả lập phiên bản ứng dụng",
                "Overrides the reported app version name and code sent in InnerTube requests.",
                "Tùy chỉnh versionName và versionCode báo lên máy chủ InnerTube."),
        SPOOF_UA_PACKAGE("spoof_ua_package", "ytvr_spoof_ua", true, true,
                "Spoof User-Agent Package Name", "Giả lập Package Name trong User-Agent",
                "Reports the official com.google.android.apps.youtube.vr.oculus package in Cronet User-Agent headers on clone installs.",
                "Giữ nguyên package gốc trong Cronet User-Agent khi cài bản song song."),
        PATCH_SETTINGS_HUB("patch_settings_hub", "ytvr_patch_settings", true, false,
                "Headset Patch Settings Hub", "Trình cài đặt Patch trong kính VR",
                "Enables the in-headset Aurora X0R Control Hub & SponsorBlock settings screen.",
                "Kích hoạt trung tâm điều khiển Aurora X0R & SponsorBlock trực tiếp trong kính VR."),
        APP_NAME("app_name", "ytvr_app_name", false, true,
                "Custom App Name", "Đổi tên ứng dụng trong thư viện",
                "Distinguishes YouTube VR X0R from the Horizon Store stock YouTube VR app.",
                "Đổi tên hiển thị trong thư viện Meta Quest để phân biệt với bản gốc."),
        INSTALL_AS_CLONE("install_as_clone", "ytvr_clone_pkg", true, true,
                "Install as Side-by-Side Clone", "Cài song song với bản Store",
                "Installs under a separate package name so Horizon OS never prompts to restore the store copy.",
                "Cài riêng biệt cạnh bản Store để Horizon OS không hiện cảnh báo khôi phục."),
        COMFORT_VIGNETTE_MOTION_GUARD("comfort_vignette_motion_guard", "ytvr_comfort_vignette_motion_guard", true, false,
                "Comfort Vignette Motion Guard", "Viền mờ chống say chuyển động VR",
                "Dynamically adjusts peripheral comfort vignette density during fast 360° camera motion.",
                "Tự động tạo viền mờ vùng biên khi xoay khung hình 360° nhanh giúp chống chóng mặt say kính VR."),
        THERMAL_FRAME_PACING_GUARD("thermal_frame_pacing_guard", "ytvr_thermal_frame_pacing_guard", true, false,
                "Thermal Frame Pacing Guard", "Ổn định khung hình theo nhiệt độ kính",
                "Steps down target VR resolution and refresh rate under Quest thermal load to prevent frame drops.",
                "Tự hạ nhịp độ phân giải và tần số quét khi kính nóng giúp khung hình mượt, tránh giật hình."),
        HIGH_CONTRAST_VR_SUBTITLES("high_contrast_vr_subtitles", "ytvr_high_contrast_vr_subtitles", true, false,
                "High-Contrast VR Subtitles", "Phụ đề VR chống chói tương phản cao",
                "Uses anti-halation warm-white subtitles on dark backdrop to prevent lens glare in 360° videos.",
                "Dùng phụ đề trắng ấm chống lóa thấu kính trên nền tối giúp đọc dễ dàng trong không gian 360°."),
        SPATIAL_AUDIO_VOLUME_CEILING("spatial_audio_volume_ceiling", "ytvr_spatial_audio_volume_ceiling", true, false,
                "Spatial Audio Volume Ceiling", "Giới hạn âm lượng bảo vệ tai VR",
                "Enforces a safe maximum headphone volume cap (default 75%) during spatial audio playback.",
                "Áp trần âm lượng tai nghe an toàn (mặc định 75%) bảo vệ thính lực khi xem âm thanh không gian."),
        SESSION_EYE_BREAK_REMINDER("session_eye_break_reminder", "ytvr_session_eye_break_reminder", true, false,
                "Session Eye Break Reminder", "Nhắc nghỉ mắt định kỳ khi đeo kính VR",
                "Monitors continuous VR session duration and prompts gentle eye-rest breaks (default 30 min).",
                "Theo dõi thời gian đeo kính liên tục và nhắc bạn tháo kính nghỉ mắt định kỳ (mặc định 30 phút)."),
        LOCAL_VR_BOOKMARK_NOTES("local_vr_bookmark_notes", "ytvr_local_vr_bookmark_notes", true, false,
                "Local VR Bookmark Notes", "Sổ đánh dấu mốc thời gian VR cục bộ",
                "Stores 360°/8K video timestamp bookmarks and notes strictly offline with JSON export/import.",
                "Lưu mốc thời gian video 360°/8K và ghi chú cục bộ hoàn toàn trên máy kèm xuất/nhập JSON.");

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

    private static final String PREFS = "zaxor_youtubevr_patches";
    private static final String KEY_LANG = "ytvr_language";
    private static final String KEY_PAUSE = "ytvr_master_pause";
    private static final String KEY_QUALITY = "ytvr_default_quality_p";

    private static final Set<String> APPLIED = Collections.newSetFromMap(new ConcurrentHashMap<>());
    private static final Map<String, AtomicInteger> HITS = new ConcurrentHashMap<>();
    private static final AtomicBoolean INIT = new AtomicBoolean(false);
    private static volatile SharedPreferences prefs;
    private static volatile WeakReference<Activity> topActivity = new WeakReference<>(null);

    public static volatile boolean quicBuildDefault = true;

    private YouTubeVrCore() {}

    public static void markApplied(String id) { if (id != null && !id.isEmpty()) APPLIED.add(id); }
    public static boolean isApplied(Feature f) { return f != null && APPLIED.contains(f.featureId); }
    public static int getAppliedCount() { return APPLIED.size(); }

    public static void init(Context ctx) {
        if (ctx == null) return;
        Context app = ctx.getApplicationContext();
        Context t = app != null ? app : ctx;
        if (prefs == null) {
            synchronized (YouTubeVrCore.class) {
                if (prefs == null) prefs = t.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            }
        }
    }
    static void initForTests(SharedPreferences p) { prefs = p; }
    static void clearForTests() {
        APPLIED.clear(); HITS.clear(); prefs = null; quicBuildDefault = true;
        topActivity = new WeakReference<>(null);
    }

    public static void onApplicationCreate(Application app) {
        if (app == null || !INIT.compareAndSet(false, true)) return;
        init(app);
        YouTubeVrWaveVHelpers.init(app);
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override public void onActivityCreated(Activity a, Bundle b) { init(a); YouTubeVrWaveVHelpers.init(a); handleDeepLink(a, a.getIntent()); }
            @Override public void onActivityStarted(Activity a) {}
            @Override public void onActivityResumed(Activity a) {
                if (a != null && !(a instanceof YouTubeVrSettingsActivity)) {
                    topActivity = new WeakReference<>(a);
                }
                YouTubeVrWaveVHelpers.onActivityResumed(a);
            }
            @Override public void onActivityPaused(Activity a) { YouTubeVrWaveVHelpers.onActivityPaused(a); }
            @Override public void onActivityStopped(Activity a) {}
            @Override public void onActivitySaveInstanceState(Activity a, Bundle b) {}
            @Override public void onActivityDestroyed(Activity a) {
                YouTubeVrWaveVHelpers.onActivityDestroyed(a);
                if (topActivity.get() == a) topActivity = new WeakReference<>(null);
            }
        });
    }

    public static Activity getActiveActivity() {
        Activity a = topActivity.get();
        return (a != null && !a.isFinishing() && !a.isDestroyed()) ? a : null;
    }

    private static void handleDeepLink(Activity a, Intent i) {
        if (a == null || i == null || a instanceof YouTubeVrSettingsActivity) return;
        Uri d = i.getData();
        if (d != null && "zaxor-youtubevr".equalsIgnoreCase(d.getScheme()) && "settings".equalsIgnoreCase(d.getHost())) {
            i.setData(null);
            new Handler(Looper.getMainLooper()).post(() -> openSettingsHub(a));
        }
    }

    public static void openSettingsHub(Context ctx) {
        if (ctx == null) return;
        try {
            Intent i = new Intent(ctx, YouTubeVrSettingsActivity.class);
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
        YouTubeVrWaveVHelpers.syncActivityState(getActiveActivity());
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
        YouTubeVrWaveVHelpers.syncActivityState(getActiveActivity());
    }

    public static int getActiveCount() {
        int c = 0;
        for (Feature f : Feature.values()) {
            if (!isApplied(f)) continue;
            if (f.buildTimeOnly || isActive(f)) c++;
        }
        return c;
    }

    // ---- Runtime DEX Bridge Hooks ----

    public static boolean isHideAdsActive(String pathTag) {
        boolean on = isActive(Feature.HIDE_ADS);
        if (on) hit(pathTag != null && !pathTag.isEmpty() ? "ad:" + pathTag : Feature.HIDE_ADS.featureId);
        return on;
    }

    public static boolean isQuicEnabled() {
        SharedPreferences p = prefs;
        if (p == null || !p.contains(Feature.QUIC_HTTP3.prefKey)) return quicBuildDefault;
        return p.getBoolean(Feature.QUIC_HTTP3.prefKey, quicBuildDefault);
    }

    public static boolean isViewerDiscretionActive() {
        boolean on = isActive(Feature.VIEWER_DISCRETION);
        if (on) hit(Feature.VIEWER_DISCRETION.featureId);
        return on;
    }

    public static int getPreferredQualityHeight() {
        SharedPreferences p = prefs;
        return p == null ? 0 : p.getInt(KEY_QUALITY, 0);
    }

    public static int getEffectivePreferredQualityHeight() {
        return YouTubeVrWaveVHelpers.computeThermalQualityCapHeight(
                getPreferredQualityHeight(), YouTubeVrWaveVHelpers.getLastThermalStatus());
    }

    public static void setPreferredQualityHeight(int height) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putInt(KEY_QUALITY, Math.max(0, Math.min(4320, height))).commit();
    }

    public static void showBookmarkNotesDialog(final Activity host) {
        if (host == null || host.isFinishing() || host.isDestroyed()) return;
        YouTubeVrWaveVHelpers.init(host);
        final Map<String, String> bookmarks = YouTubeVrWaveVHelpers.getBookmarks();
        final String[] keys = bookmarks.keySet().toArray(new String[0]);
        final String[] items = new String[keys.length];
        for (int i = 0; i < keys.length; i++) {
            items[i] = keys[i] + " — " + bookmarks.get(keys[i]);
        }
        AlertDialog.Builder b = new AlertDialog.Builder(host)
                .setTitle(t("Local VR Bookmarks (" + keys.length + ")", "Đánh dấu VR cục bộ (" + keys.length + ")"))
                .setPositiveButton(t("Add Bookmark", "Thêm mốc"), (d, w) -> showAddBookmarkDialog(host))
                .setNeutralButton(t("Export / Import", "Xuất / Nhập"), (d, w) -> showBookmarksJsonDialog(host))
                .setNegativeButton(t("Close", "Đóng"), null);
        if (items.length == 0) {
            b.setMessage(t("No VR video timestamp bookmarks saved yet. Tap 'Add Bookmark' to save 360°/8K scene notes offline.",
                    "Chưa có mốc đánh dấu VR nào. Nhấn 'Thêm mốc' để lưu mốc thời gian video 360°/8K ngoại tuyến."));
        } else {
            b.setItems(items, (d, which) -> {
                final String targetKey = keys[which];
                new AlertDialog.Builder(host)
                        .setTitle(targetKey)
                        .setMessage(bookmarks.get(targetKey))
                        .setPositiveButton(t("Remove", "Xóa"), (dd, ww) -> {
                            YouTubeVrWaveVHelpers.removeBookmark(targetKey);
                            showBookmarkNotesDialog(host);
                        })
                        .setNegativeButton(t("Back", "Quay lại"), (dd, ww) -> showBookmarkNotesDialog(host))
                        .show();
            });
        }
        b.show();
    }

    private static void showAddBookmarkDialog(final Activity host) {
        LinearLayout box = new LinearLayout(host);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(36, 18, 36, 12);
        final EditText idInput = new EditText(host);
        idInput.setHint(t("Video ID or title (e.g. vr8k_aurora)", "Mã hoặc tên video VR"));
        final EditText secInput = new EditText(host);
        secInput.setInputType(InputType.TYPE_CLASS_NUMBER);
        secInput.setHint(t("Timestamp seconds (e.g. 142)", "Mốc giây (VD: 142)"));
        final EditText noteInput = new EditText(host);
        noteInput.setHint(t("Spatial scene note", "Ghi chú cảnh 360°/8K"));
        box.addView(idInput);
        box.addView(secInput);
        box.addView(noteInput);
        new AlertDialog.Builder(host)
                .setTitle(t("Add VR Bookmark Note", "Thêm mốc ghi chú VR"))
                .setView(box)
                .setPositiveButton(t("Save", "Lưu"), (d, w) -> {
                    int sec = 0;
                    try {
                        String rawSec = secInput.getText().toString().trim();
                        if (!rawSec.isEmpty()) sec = Integer.parseInt(rawSec);
                    } catch (Throwable ignored) {}
                    boolean ok = YouTubeVrWaveVHelpers.addBookmark(
                            idInput.getText().toString(), sec, noteInput.getText().toString());
                    Toast.makeText(host, ok
                            ? t("VR bookmark saved locally", "Đã lưu mốc VR cục bộ")
                            : t("Could not save bookmark (check input or enable feature)", "Không thể lưu (kiểm tra nội dung hoặc bật tính năng)"),
                            Toast.LENGTH_SHORT).show();
                    showBookmarkNotesDialog(host);
                })
                .setNegativeButton(t("Cancel", "Hủy"), null)
                .show();
    }

    private static void showBookmarksJsonDialog(final Activity host) {
        final String exported = YouTubeVrWaveVHelpers.exportBookmarksJson();
        final EditText jsonInput = new EditText(host);
        jsonInput.setText(exported);
        new AlertDialog.Builder(host)
                .setTitle(t("VR Bookmarks JSON", "JSON Đánh dấu VR"))
                .setView(jsonInput)
                .setPositiveButton(t("Import", "Nhập JSON"), (d, w) -> {
                    boolean ok = YouTubeVrWaveVHelpers.importBookmarksJson(jsonInput.getText().toString());
                    Toast.makeText(host, ok
                            ? t("VR bookmarks imported", "Đã nhập mốc đánh dấu VR")
                            : t("Invalid JSON schema", "Định dạng JSON không hợp lệ"), Toast.LENGTH_SHORT).show();
                    showBookmarkNotesDialog(host);
                })
                .setNeutralButton(t("Copy", "Sao chép"), (d, w) -> {
                    try {
                        ClipboardManager cm = (ClipboardManager) host.getSystemService(Context.CLIPBOARD_SERVICE);
                        if (cm != null) {
                            cm.setPrimaryClip(ClipData.newPlainText("zaxor_ytvr_bookmarks", exported));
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
            root.put("schema", "zaxor-youtubevr-v1");
            root.put(KEY_LANG, getLanguage());
            root.put(KEY_QUALITY, getPreferredQualityHeight());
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
            if (!"zaxor-youtubevr-v1".equals(root.optString("schema"))) return false;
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
        if (HITS.isEmpty()) return t("No VR hooks fired yet.", "Chưa ghi nhận lượt hook VR nào.");
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, AtomicInteger> e : HITS.entrySet()) sb.append("• ").append(e.getKey()).append(": ").append(e.getValue().get()).append('\n');
        return sb.toString().trim();
    }
}
