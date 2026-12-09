// extensions/youtubekids/src/main/java/app/zaxor/extension/youtubekids/YouTubeKidsCore.java
// Java / Android API 26+ / Unified YouTube Kids X0R Feature Enum, Settings, Hooks, AllowList & Runtime

package app.zaxor.extension.youtubekids;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.lang.ref.WeakReference;
import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import app.zaxor.aurora.AuroraI18n;

@SuppressWarnings("unused")
public final class YouTubeKidsCore {

    public enum Feature {
        HIDE_VIDEO_ADS("hide_video_ads", "yk_hide_video_ads", true, false,
                "Hide Video Ads", "Chặn quảng cáo video",
                "Stops pre-roll and mid-roll video ads cleanly while keeping slot expiration intact.",
                "Chặn quảng cáo đầu và giữa video mượt mà, giữ ổn định trình phát."),
        BLOCK_TRACKING("block_tracking", "yk_block_tracking", true, false,
                "Block Tracking & Telemetry", "Chặn theo dõi & Telemetry",
                "Drops qoe/ad/remarketing HTTP pings and log_event batches while preserving Watch It Again history.",
                "Chặn ping theo dõi qoe/quảng cáo và log_event nhưng vẫn giữ lịch sử xem lại."),
        HIDE_REVIEW_PROMPT("hide_review_prompt", "yk_hide_review_prompt", true, false,
                "Hide Review Prompt", "Ẩn lời nhắc đánh giá ứng dụng",
                "Suppresses the in-app rate YouTube Kids card automatically.",
                "Tắt bảng nhắc đánh giá YouTube Kids xuất hiện trên màn hình chính."),
        SKIP_PARENT_TOUR("skip_parent_tour", "yk_skip_parent_tour", true, false,
                "Skip Parent Feature Tour", "Bỏ qua hướng dẫn phụ huynh",
                "Automatically completes onboarding feature tour slides.",
                "Tự động bỏ qua các trang giới thiệu tính năng phụ huynh khi cài mới."),
        HIDE_SIGNIN_TAB("hide_signin_tab", "yk_hide_signin_tab", false, false,
                "Hide Sign-In Tab", "Ẩn tab Đăng nhập",
                "Opt-in toggle hiding the bottom Sign-in tab when signed out.",
                "Tùy chọn ẩn tab Đăng nhập ở thanh dưới cùng khi chưa đăng nhập."),
        REMOVE_PERMISSIONS("remove_permissions", "yk_remove_permissions", true, true,
                "Remove Unneeded Permissions", "Gỡ quyền không cần thiết",
                "Strips mic, external storage, boot, package size, and GServices permissions.",
                "Gỡ quyền micro, bộ nhớ ngoài, tự khởi động và đọc GServices."),
        CHANNEL_ALLOWLIST("channel_allowlist", "yk_channel_allowlist", true, false,
                "Channel Allow-List & GMS Resilience", "Danh sách kênh cho phép & Ổn định GMS",
                "Prevents GMS SecurityException crashes on re-signed builds and provides local parent channel notes.",
                "Chặn crash GMS SecurityException trên bản ký lại và lưu danh sách kênh phụ huynh."),
        GMSCORE_SUPPORT("gmscore_support", "yk_gmscore_support", false, true,
                "GmsCore Support (MicroG)", "Hỗ trợ GmsCore (MicroG)",
                "Opt-in GmsCore/MicroG package & authority rewriting for Google sign-in.",
                "Tùy chọn chuyển hướng GmsCore/MicroG để đăng nhập Google."),
        NIGHT_DIMMER_BEDTIME("night_dimmer_bedtime", "yk_night_dimmer", true, false,
                "OLED Night Dimmer", "Lọc dịu mắt ban đêm cho bé",
                "Adjustable warm amber night screen filter protecting kids' eyes at bedtime.",
                "Lớp lọc tông ấm dịu mắt giúp bảo vệ thị lực cho bé vào buổi tối."),
        CUSTOM_APP_NAME("custom_app_name", "yk_custom_app_name", false, true,
                "Custom App Name", "Đổi tên ứng dụng",
                "Build-time manifest option to rename YouTube Kids (e.g. YouTube Kids X0R).",
                "Đặt tên hiển thị tùy chỉnh cho ứng dụng trên màn hình chính."),
        CHANGE_PACKAGE_NAME("change_package_name", "yk_change_package_name", false, true,
                "Side-by-Side Clone Package", "Cài song song (Đổi Package Name)",
                "Installs YouTube Kids X0R alongside the official YouTube Kids app.",
                "Đổi mã gói để cài YouTube Kids X0R song song với bản gốc."),
        BEDTIME_GENTLE_DIMMER("bedtime_gentle_dimmer", "yk_bedtime_gentle_dimmer", true, false,
                "Bedtime Gentle Dimmer", "Giảm sáng dịu mắt theo giờ đi ngủ",
                "Progressively ramps a warm amber screen filter during configured bedtime hours (20:00–06:00).",
                "Tự động tăng dần lớp lọc dịu mắt tông ấm trong khung giờ đi ngủ (20:00–06:00)."),
        SESSION_BREAK_REMINDER("session_break_reminder", "yk_session_break_reminder", true, false,
                "Session Break Reminder", "Nhắc bé nghỉ giải lao mắt",
                "Tracks continuous viewing sessions and displays a gentle eye-rest break reminder.",
                "Theo dõi thời lượng xem liên tục và nhắc bé nghỉ mắt định kỳ."),
        SAFE_VOLUME_CEILING("safe_volume_ceiling", "yk_safe_volume_ceiling", true, false,
                "Safe Volume Ceiling", "Giới hạn âm lượng an toàn cho tai bé",
                "Caps media volume at a kid-safe ceiling (default 65%) to protect developing ears.",
                "Khống chế mức âm lượng tối đa an toàn (mặc định 65%) bảo vệ thính giác của bé."),
        HIGH_CONTRAST_CAPTIONS("high_contrast_captions", "yk_high_contrast_captions", true, false,
                "High-Contrast Captions (WCAG AA)", "Phụ đề tương phản cao (WCAG AA)",
                "Applies bold high-contrast subtitle styling and enlarged legibility scaling for young readers.",
                "Áp dụng kiểu phụ đề tương phản cao chuẩn WCAG AA rõ chữ cho bé tập đọc."),
        ACCIDENTAL_BACK_LOCK("accidental_back_lock", "yk_accidental_back_lock", true, false,
                "Accidental Back Lock", "Khóa bấm Back nhầm khi đang xem",
                "Requires pressing Back twice within 2 seconds so toddlers do not exit videos by accident.",
                "Yêu cầu bấm Back 2 lần trong 2 giây để tránh bé chạm nhầm thoát video."),
        LOCAL_WATCH_TIME_SUMMARY("local_watch_time_summary", "yk_local_watch_time_summary", true, false,
                "Local Watch Time Summary", "Thống kê thời lượng xem cục bộ",
                "Logs daily viewing minutes strictly on-device with offline JSON summary for parents.",
                "Ghi nhận số phút xem mỗi ngày hoàn toàn trên máy kèm báo cáo JSON cho phụ huynh.");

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

    public static final class DroppingList extends AbstractList<Object> {
        @Override public Object get(int index) { throw new IndexOutOfBoundsException(); }
        @Override public int size() { return 0; }
        @Override public boolean add(Object e) { return true; }
    }

    private static final String PREFS = "zaxor_ytkids_patches";
    private static final String KEY_LANG = "yk_language";
    private static final String KEY_PAUSE = "yk_master_pause";
    private static final String KEY_DIMMER = "yk_dimmer_level";
    private static final String KEY_ALLOWLIST = "yk_allowed_channels";
    private static final String PILL_TAG = "zaxor_yk_pill";
    private static final String DIMMER_TAG = "zaxor_yk_dimmer";

    private static final Set<String> APPLIED = Collections.newSetFromMap(new ConcurrentHashMap<>());
    private static final Map<String, String> DEFAULTS = new ConcurrentHashMap<>();
    private static final Map<String, AtomicInteger> HITS = new ConcurrentHashMap<>();
    private static final AtomicBoolean INIT = new AtomicBoolean(false);
    private static final ThreadLocal<Boolean> LAST_SIGNED_IN = new ThreadLocal<>();
    private static volatile SharedPreferences prefs;
    private static volatile WeakReference<Activity> topAct = new WeakReference<>(null);

    private YouTubeKidsCore() {}

    public static void markApplied(String id) { if (id != null && !id.isEmpty()) APPLIED.add(id); }
    public static void applyPatchDefault(String kv) {
        if (kv == null) return;
        int i = kv.indexOf('=');
        if (i > 0) DEFAULTS.put(kv.substring(0, i).trim(), kv.substring(i + 1).trim());
    }
    public static boolean isApplied(Feature f) { return f != null && APPLIED.contains(f.featureId); }
    public static int getAppliedCount() { return APPLIED.size(); }

    public static void init(Context ctx) {
        if (ctx == null) return;
        Context app = ctx.getApplicationContext();
        Context t = app != null ? app : ctx;
        if (prefs == null) {
            synchronized (YouTubeKidsCore.class) {
                if (prefs == null) prefs = t.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            }
        }
    }
    static void initForTests(SharedPreferences p) { prefs = p; }
    static void clearForTests() { APPLIED.clear(); DEFAULTS.clear(); HITS.clear(); prefs = null; }

    public static void onApplicationCreate(Application app) {
        if (app == null || !INIT.compareAndSet(false, true)) return;
        init(app);
        YouTubeKidsWaveVHelpers.init(app);
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override public void onActivityCreated(Activity a, Bundle b) { init(a); YouTubeKidsWaveVHelpers.init(a); applyWindow(a); handleDeepLink(a, a.getIntent()); }
            @Override public void onActivityStarted(Activity a) { topAct = new WeakReference<>(a); applyWindow(a); }
            @Override public void onActivityResumed(Activity a) { topAct = new WeakReference<>(a); applyWindow(a); YouTubeKidsWaveVHelpers.onActivityResumed(a); }
            @Override public void onActivityPaused(Activity a) { YouTubeKidsWaveVHelpers.onActivityPaused(); }
            @Override public void onActivityStopped(Activity a) {}
            @Override public void onActivitySaveInstanceState(Activity a, Bundle b) {}
            @Override public void onActivityDestroyed(Activity a) { if (topAct.get() == a) topAct = new WeakReference<>(null); }
        });
    }

    public static void onActivityNewIntent(Activity a, Intent i) { handleDeepLink(a, i); }

    private static void handleDeepLink(Activity a, Intent i) {
        if (a == null || i == null || a instanceof YouTubeKidsSettingsActivity) return;
        Uri d = i.getData();
        if (d != null && "zaxor-youtubekids".equalsIgnoreCase(d.getScheme()) && "settings".equalsIgnoreCase(d.getHost())) {
            i.setData(null);
            new Handler(Looper.getMainLooper()).post(() -> openSettingsHub(a));
        }
    }

    public static void openSettingsHub(Context ctx) {
        if (ctx == null) return;
        try {
            Intent i = new Intent(ctx, YouTubeKidsSettingsActivity.class);
            if (!(ctx instanceof Activity)) i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ctx.startActivity(i);
        } catch (Throwable ignored) {}
    }

    public static String getLanguage() {
        SharedPreferences p = prefs;
        String def = DEFAULTS.getOrDefault(KEY_LANG, "auto");
        return p == null ? def : p.getString(KEY_LANG, def);
    }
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
        Activity a = topAct.get();
        if (a != null) applyWindow(a);
    }

    public static boolean isToggledOn(Feature f) {
        if (f == null) return false;
        SharedPreferences p = prefs;
        return p == null ? f.defaultEnabled : (p.contains(f.prefKey) ? p.getBoolean(f.prefKey, f.defaultEnabled) : f.defaultEnabled);
    }
    public static boolean isActive(Feature f) {
        return f != null && isApplied(f) && !isMasterPaused() && isToggledOn(f);
    }
    public static void setEnabled(Feature f, boolean on) {
        SharedPreferences p = prefs;
        if (f != null && p != null) p.edit().putBoolean(f.prefKey, on).commit();
        Activity a = topAct.get();
        if (a != null) applyWindow(a);
    }
    public static int getActiveCount() {
        int c = 0;
        for (Feature f : Feature.values()) {
            if (!isApplied(f)) continue;
            if (f.buildTimeOnly || isActive(f)) c++;
        }
        return c;
    }

    public static int getDimmerLevel() { SharedPreferences p = prefs; return p == null ? 0 : Math.max(0, Math.min(65, p.getInt(KEY_DIMMER, 0))); }
    public static void setDimmerLevel(int lvl) { SharedPreferences p = prefs; if (p != null) p.edit().putInt(KEY_DIMMER, Math.max(0, Math.min(65, lvl))).apply(); }

    // ---- Runtime DEX Bridge Hooks ----

    public static boolean isHideVideoAdsActive() {
        boolean on = isActive(Feature.HIDE_VIDEO_ADS);
        if (on) hit(Feature.HIDE_VIDEO_ADS.featureId);
        return on;
    }

    public static boolean shouldBlockPing(Uri uri, String tag) {
        if (!isActive(Feature.BLOCK_TRACKING)) return false;
        String t = tag != null ? tag.toLowerCase(Locale.ROOT) : "";
        String u = uri != null ? uri.toString().toLowerCase(Locale.ROOT) : "";
        // Keep watchtime & playback history pings so Watch It Again works cleanly!
        if (u.contains("/api/stats/watchtime") || u.contains("/api/stats/playback")) return false;
        if (t.contains("qoe") || u.contains("/api/stats/qoe") || u.contains("/api/stats/atr")
                || u.contains("pagead") || u.contains("doubleclick") || u.contains("/ptracking")
                || u.contains("/pcs/activeview") || u.contains("error_204")) {
            hit(Feature.BLOCK_TRACKING.featureId);
            return true;
        }
        return false;
    }

    public static boolean isBlockTrackingActive() {
        boolean on = isActive(Feature.BLOCK_TRACKING);
        if (on) hit(Feature.BLOCK_TRACKING.featureId);
        return on;
    }

    public static boolean overrideAppRated(boolean stockRated) {
        if (stockRated) return true;
        if (isActive(Feature.HIDE_REVIEW_PROMPT)) {
            hit(Feature.HIDE_REVIEW_PROMPT.featureId);
            return true;
        }
        return false;
    }

    public static void skipFeatureTour(View doneButton) {
        if (doneButton == null || !isActive(Feature.SKIP_PARENT_TOUR)) return;
        hit(Feature.SKIP_PARENT_TOUR.featureId);
        doneButton.post(doneButton::performClick);
    }

    public static void markSignedIn() { LAST_SIGNED_IN.set(Boolean.TRUE); }
    public static void markSignedOut() { LAST_SIGNED_IN.set(Boolean.FALSE); }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static boolean addSignInTab(List list, Object item) {
        if (list == null) return false;
        if (Boolean.FALSE.equals(LAST_SIGNED_IN.get()) && isActive(Feature.HIDE_SIGNIN_TAB)) {
            hit(Feature.HIDE_SIGNIN_TAB.featureId);
            return false;
        }
        return list.add(item);
    }

    public static void hideVoiceSearchButton(View btn) {
        if (btn == null || !isApplied(Feature.REMOVE_PERMISSIONS)) return;
        btn.setVisibility(View.GONE);
    }

    public static void onGmsServiceRejected(Throwable err) {
        hit(Feature.CHANNEL_ALLOWLIST.featureId);
    }

    public static List<String> getAllowedChannels() {
        List<String> out = new ArrayList<>();
        SharedPreferences p = prefs;
        if (p == null) return out;
        try {
            JSONArray arr = new JSONArray(p.getString(KEY_ALLOWLIST, "[]"));
            for (int i = 0; i < arr.length(); i++) {
                String s = arr.optString(i, "").trim();
                if (!s.isEmpty()) out.add(s);
            }
        } catch (Throwable ignored) {}
        return out;
    }

    public static boolean addAllowedChannel(String name) {
        SharedPreferences p = prefs;
        if (p == null || name == null || name.trim().isEmpty()) return false;
        List<String> cur = getAllowedChannels();
        if (!cur.contains(name.trim())) cur.add(0, name.trim());
        JSONArray arr = new JSONArray();
        for (String s : cur) arr.put(s);
        return p.edit().putString(KEY_ALLOWLIST, arr.toString()).commit();
    }

    public static String exportJson() {
        try {
            JSONObject root = new JSONObject();
            root.put("schema", "zaxor-ytkids-v1");
            root.put(KEY_LANG, getLanguage());
            root.put(KEY_DIMMER, getDimmerLevel());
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
            if (!"zaxor-ytkids-v1".equals(root.optString("schema"))) return false;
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
        if (HITS.isEmpty()) return t("No runtime hooks fired yet.", "Chưa ghi nhận lượt hook nào.");
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, AtomicInteger> e : HITS.entrySet()) sb.append("• ").append(e.getKey()).append(": ").append(e.getValue().get()).append('\n');
        return sb.toString().trim();
    }

    public static void openWatchTimeSummaryDialog(final Activity host) {
        if (host == null || host.isFinishing() || host.isDestroyed()) return;
        YouTubeKidsWaveVHelpers.init(host);
        String today = YouTubeKidsWaveVHelpers.getTodayDateKey();
        String report = YouTubeKidsWaveVHelpers.formatWatchSummaryReport(today);
        final String exportedJson = YouTubeKidsWaveVHelpers.exportWatchSummaryJson();
        new AlertDialog.Builder(host)
                .setTitle(t("Local Watch Time Summary", "Thống kê thời lượng xem cục bộ"))
                .setMessage(report)
                .setPositiveButton("OK", null)
                .setNeutralButton(t("Copy JSON", "Sao chép JSON"), (d, w) -> {
                    try {
                        ClipboardManager cm = (ClipboardManager) host.getSystemService(Context.CLIPBOARD_SERVICE);
                        if (cm != null) {
                            cm.setPrimaryClip(ClipData.newPlainText("zaxor_ytkids_watchtime", exportedJson));
                            Toast.makeText(host, t("Watch time JSON copied", "Đã sao chép JSON thời lượng xem"), Toast.LENGTH_SHORT).show();
                        }
                    } catch (Throwable ignored) {}
                })
                .setNegativeButton(t("Share JSON", "Chia sẻ JSON"), (d, w) -> {
                    try {
                        Intent share = new Intent(Intent.ACTION_SEND);
                        share.setType("text/plain");
                        share.putExtra(Intent.EXTRA_SUBJECT, "YouTube Kids X0R Watch Time Summary");
                        share.putExtra(Intent.EXTRA_TEXT, exportedJson);
                        host.startActivity(Intent.createChooser(share, t("Share Watch Summary", "Chia sẻ báo cáo xem")));
                    } catch (Throwable ignored) {}
                })
                .show();
    }

    public static void applyWindow(Activity a) {
        if (a == null || a.isFinishing() || a.isDestroyed()) return;
        YouTubeKidsWaveVHelpers.applyHighContrastCaptionsToDecor(a);
        Window w = a.getWindow();
        if (w == null) return;
        ViewGroup decor = (ViewGroup) w.getDecorView();
        if (decor == null) return;
        // Night dimmer + Wave V Bedtime gentle dimmer ramp
        int manualLvl = isActive(Feature.NIGHT_DIMMER_BEDTIME) ? getDimmerLevel() : 0;
        int lvl = YouTubeKidsWaveVHelpers.resolveEffectiveDimmerLevel(manualLvl);
        View ex = decor.findViewWithTag(DIMMER_TAG);
        if (lvl <= 0) {
            if (ex != null) decor.removeView(ex);
        } else {
            int scrim = Color.argb(Math.round((lvl / 100f) * 255f), 34, 18, 4);
            if (ex == null) {
                View ov = new View(a);
                ov.setTag(DIMMER_TAG);
                ov.setClickable(false); ov.setFocusable(false);
                ov.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                ov.setBackgroundColor(scrim);
                decor.addView(ov, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            } else { ex.setBackgroundColor(scrim); ex.bringToFront(); }
        }
        // Floating X0R pill on MainActivity
        if (!(a instanceof YouTubeKidsSettingsActivity) && a.getClass().getName().endsWith("MainActivity")) {
            if (decor.findViewWithTag(PILL_TAG) == null) {
                TextView pill = new TextView(a);
                pill.setTag(PILL_TAG);
                pill.setText("X0R");
                pill.setTextColor(Color.WHITE);
                pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
                pill.setTypeface(Typeface.DEFAULT_BOLD);
                pill.setGravity(Gravity.CENTER);
                int padH = dp(a, 10), padV = dp(a, 5);
                pill.setPadding(padH, padV, padH, padV);
                GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                        new int[]{Color.parseColor("#E6FF0000"), Color.parseColor("#E6FF6D00")});
                bg.setCornerRadius(dp(a, 16));
                pill.setBackground(bg);
                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                lp.gravity = Gravity.TOP | Gravity.END;
                lp.topMargin = dp(a, 42);
                lp.rightMargin = dp(a, 12);
                pill.setOnClickListener(v -> openSettingsHub(a));
                decor.addView(pill, lp);
            }
        }
    }

    private static int dp(Context ctx, int d) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, d, ctx.getResources().getDisplayMetrics()));
    }
}
