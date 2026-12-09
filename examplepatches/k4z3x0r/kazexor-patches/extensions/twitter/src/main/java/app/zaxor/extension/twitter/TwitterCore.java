// extensions/twitter/src/main/java/app/zaxor/extension/twitter/TwitterCore.java
// Java / Android API 26+ / Unified Twitter / X X0R Feature Enum, FeatureSwitch Engine, Link Cleaner & Runtime
// GPL-3.0 credits (incl. §7(b)): crimera/piko (969c49f), MorpheApp

package app.zaxor.extension.twitter;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Display;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.TextView;

import org.json.JSONObject;

import java.lang.ref.WeakReference;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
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
public final class TwitterCore {

    public enum Feature {
        REMOVE_ADS("remove_ads", "tw_remove_ads", true, false,
                "Remove Ads & Promoted Posts", "Chặn quảng cáo & bài được quảng bá",
                "Disables SSP ad client context and filters promoted timeline entries across Classic X and NewX.",
                "Tắt ngữ cảnh quảng cáo SSP và lọc bài đăng/xu hướng được tài trợ trên cả Classic X và NewX."),
        HIDE_PREMIUM_UPSELLS("hide_premium_upsells", "tw_hide_premium_upsells", true, false,
                "Hide Premium & Grok Upsells", "Ẩn quảng bá X Premium & Grok",
                "Suppresses Premium/Grok subscription upsell banners and nav nags without unlocking paid features.",
                "Ẩn các biểu ngữ mời mua X Premium và Grok gây rối mắt (không bẻ khóa tính năng trả phí)."),
        CLEAR_TRACKING_PARAMS("clear_tracking_params", "tw_clear_tracking_params", true, false,
                "Clear Tracking Params (s=, t=)", "Xóa tham số theo dõi liên kết (s=, t=)",
                "Strips sessionToken, s, t, utm_*, and share attribution query tokens from shared X links.",
                "Tự động gỡ sessionToken, s, t, utm_* khỏi mọi đường dẫn chia sẻ."),
        CUSTOM_SHARE_DOMAIN("custom_share_domain", "tw_custom_share_domain", false, false,
                "Custom Sharing Domain (fxtwitter)", "Tên miền chia sẻ tùy chỉnh (fxtwitter)",
                "Opt-in toggle rewriting shared x.com/twitter.com links to fxtwitter.com for clean embeds.",
                "Tùy chọn đổi tên miền chia sẻ sang fxtwitter.com để hiển thị xem trước mượt mà hơn."),
        DISABLE_TELEMETRY("disable_telemetry", "tw_disable_telemetry", true, false,
                "Disable Telemetry & Crashlytics", "Tắt Telemetry & Crashlytics",
                "Disables Crashlytics feature switches and strips AD_ID / AdServices manifest permissions.",
                "Tắt cờ Crashlytics và gỡ bỏ các quyền theo dõi AD_ID / AdServices trong manifest."),
        REMOVE_VIEW_COUNT("remove_view_count", "tw_remove_view_count", false, false,
                "Remove View Count Clutter", "Ẩn bộ đếm lượt xem bài đăng",
                "Opt-in feature switch hiding public post impression counters in the inline action bar.",
                "Tùy chọn ẩn số lượt xem bài đăng trên thanh thao tác để giao diện thoáng hơn."),
        DISABLE_CHIRP_FONT("disable_chirp_font", "tw_disable_chirp_font", false, false,
                "Use System Font (Disable Chirp)", "Dùng phông chữ hệ thống (Tắt Chirp)",
                "Opt-in feature switch restoring Android's crisp system typography.",
                "Tùy chọn tắt phông Chirp mặc định để dùng phông chữ hệ thống sắc nét."),
        DISABLE_IMMERSIVE_PLAYER("disable_immersive_player", "tw_disable_immersive_player", true, false,
                "Disable Immersive Video Scroll", "Tắt trình phát video cuộn dọc toàn màn hình",
                "Keeps classic non-vertical video playback without forced swipe-to-next-video scrolling.",
                "Giữ trình phát video truyền thống, không bị ép cuộn dọc sang video khác."),
        BLOCK_XLITE_REDIRECT("block_xlite_redirect", "tw_block_xlite_redirect", true, false,
                "Block X Lite Redirect", "Chặn tự động chuyển hướng sang X Lite",
                "Prevents forced redirection prompts pushing users away to X Lite.",
                "Ngăn ứng dụng tự chuyển hướng ép dùng phiên bản X Lite."),
        DISABLE_AUTO_REFRESH("disable_auto_refresh", "tw_disable_auto_refresh", true, false,
                "Disable Auto Timeline Scroll Reset", "Tắt tự động cuộn lại đầu bảng tin",
                "Preserves your timeline reading position across cold starts and tab switches.",
                "Giữ nguyên vị trí đang đọc trên bảng tin, không bị nhảy vọt lên đầu."),
        AMOLED_NIGHT_COMFORT("amoled_night_comfort", "tw_amoled_night_comfort", true, false,
                "AMOLED Lights Out & OLED Dimmer", "AMOLED đen sâu & Lọc dịu mắt ban đêm",
                "Applies true black system bars and an adjustable warm amber eye-protection overlay (0–65%).",
                "Áp dụng thanh hệ thống đen tuyệt đối và lớp lọc tông ấm bảo vệ mắt ban đêm (0–65%)."),
        HIGH_REFRESH_RATE("high_refresh_rate", "tw_high_refresh_rate", true, false,
                "High Refresh Rate (120Hz)", "Tần số quét cao (120Hz)",
                "Requests the highest supported display refresh rate mode for butter-smooth timelines.",
                "Chạy màn hình ở tần số quét cao nhất giúp cuộn dòng thời gian cực mượt."),
        CUSTOM_APP_NAME("custom_app_name", "tw_custom_app_name", false, true,
                "Custom App Name", "Đổi tên ứng dụng",
                "Build-time manifest option to rename the launcher label (e.g. X0R Twitter).",
                "Đổi tên hiển thị ứng dụng trên màn hình chính khi vá APK."),
        CHANGE_PACKAGE_NAME("change_package_name", "tw_change_package_name", false, true,
                "Side-by-Side Clone Package", "Cài song song (Đổi Package Name)",
                "Installs X0R alongside official X / Twitter by rewriting package name and authorities.",
                "Đổi mã gói và authority để cài X0R song song với ứng dụng X / Twitter gốc.");

        public final String featureId;
        public final String prefKey;
        public final boolean defaultEnabled;
        public final boolean buildTimeOnly;
        public final String titleEn, titleVi, descEn, descVi;

        Feature(String id, String key, boolean def, boolean bt, String te, String tv, String de, String dv) {
            this.featureId = id;
            this.prefKey = key;
            this.defaultEnabled = def;
            this.buildTimeOnly = bt;
            this.titleEn = te;
            this.titleVi = tv;
            this.descEn = de;
            this.descVi = dv;
        }

        public String title() { return t(titleEn, titleVi); }
        public String desc() { return t(descEn, descVi); }
    }

    private static final String PREFS = "zaxor_twitter_patches";
    private static final String KEY_LANG = "tw_language";
    private static final String KEY_PAUSE = "tw_master_pause";
    private static final String KEY_DIMMER = "tw_dimmer_level";
    private static final String KEY_SHARE_DOMAIN = "tw_share_domain";
    private static final String PILL_TAG = "zaxor_tw_pill";
    private static final String DIMMER_TAG = "zaxor_tw_dimmer";

    private static final Set<String> TRACKING_PARAMS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "s", "t", "ref_src", "ref_url", "utm_source", "utm_medium", "utm_campaign", "utm_term", "utm_content", "twclid"
    )));

    private static final Set<String> APPLIED = Collections.newSetFromMap(new ConcurrentHashMap<>());
    private static final Map<String, String> DEFAULTS = new ConcurrentHashMap<>();
    private static final Map<String, AtomicInteger> HITS = new ConcurrentHashMap<>();
    private static final AtomicBoolean INIT = new AtomicBoolean(false);
    private static volatile SharedPreferences prefs;
    private static volatile WeakReference<Activity> topAct = new WeakReference<>(null);

    private TwitterCore() {}

    public static void markApplied(String id) { if (id != null && !id.isEmpty()) APPLIED.add(id); }
    public static boolean isApplied(Feature f) { return f != null && APPLIED.contains(f.featureId); }
    public static int getAppliedCount() { return APPLIED.size(); }

    public static void init(Context ctx) {
        if (ctx == null) return;
        try {
            Context app = ctx.getApplicationContext();
            Context t = app != null ? app : ctx;
            if (prefs == null) {
                synchronized (TwitterCore.class) {
                    if (prefs == null) prefs = t.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
                }
            }
        } catch (Throwable ignored) {}
    }

    static void clearForTests() { APPLIED.clear(); DEFAULTS.clear(); HITS.clear(); prefs = null; }

    public static void onApplicationCreate(Application app) {
        if (app == null || !INIT.compareAndSet(false, true)) return;
        init(app);
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override public void onActivityCreated(Activity a, Bundle b) { init(a); handleDeepLink(a, a.getIntent()); }
            @Override public void onActivityStarted(Activity a) { topAct = new WeakReference<>(a); applyWindow(a); }
            @Override public void onActivityResumed(Activity a) { topAct = new WeakReference<>(a); applyWindow(a); }
            @Override public void onActivityPaused(Activity a) {}
            @Override public void onActivityStopped(Activity a) {}
            @Override public void onActivitySaveInstanceState(Activity a, Bundle b) {}
            @Override public void onActivityDestroyed(Activity a) { if (topAct.get() == a) topAct = new WeakReference<>(null); }
        });
    }

    public static void onActivityNewIntent(Activity a, Intent i) { handleDeepLink(a, i); }

    private static void handleDeepLink(Activity a, Intent i) {
        if (a == null || i == null || a instanceof TwitterSettingsActivity) return;
        Uri d = i.getData();
        if (d != null && "zaxor-twitter".equalsIgnoreCase(d.getScheme()) && "settings".equalsIgnoreCase(d.getHost())) {
            i.setData(null);
            new Handler(Looper.getMainLooper()).post(() -> openSettingsHub(a));
        }
    }

    public static void openSettingsHub(Context ctx) {
        if (ctx == null) return;
        try {
            Intent i = new Intent(ctx, TwitterSettingsActivity.class);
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
    public static void setMasterPaused(boolean v) { SharedPreferences p = prefs; if (p != null) p.edit().putBoolean(KEY_PAUSE, v).commit(); }

    public static boolean isToggledOn(Feature f) {
        if (f == null) return false;
        SharedPreferences p = prefs;
        return p == null ? f.defaultEnabled : (p.contains(f.prefKey) ? p.getBoolean(f.prefKey, f.defaultEnabled) : f.defaultEnabled);
    }

    public static boolean isActive(Feature f) { return f != null && isApplied(f) && !isMasterPaused() && isToggledOn(f); }
    public static void setEnabled(Feature f, boolean on) { SharedPreferences p = prefs; if (f != null && p != null) p.edit().putBoolean(f.prefKey, on).commit(); }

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

    public static String getCustomShareDomain() {
        SharedPreferences p = prefs;
        String raw = p == null ? "fxtwitter.com" : p.getString(KEY_SHARE_DOMAIN, "fxtwitter.com");
        if (raw == null) return "fxtwitter.com";
        String d = raw.trim();
        if (d.isEmpty() || d.length() > 253 || !d.matches("^[a-zA-Z0-9.-]+$") || d.startsWith(".") || d.endsWith(".") || d.contains("..")) {
            return "fxtwitter.com";
        }
        return d;
    }

    // ---- Runtime Feature Switch & Link Bridge Hooks ----

    public static boolean overrideFeatureSwitch(String key, boolean stockVal) {
        if (key == null || isMasterPaused()) return stockVal;
        if ("ssp_ads_dsp_client_context_enabled".equals(key) && isActive(Feature.REMOVE_ADS)) {
            hit(Feature.REMOVE_ADS.featureId);
            return false;
        }
        if ((key.startsWith("subscriptions_upsells_") || "subscriptions_enabled".equals(key)) && isActive(Feature.HIDE_PREMIUM_UPSELLS)) {
            hit(Feature.HIDE_PREMIUM_UPSELLS.featureId);
            return false;
        }
        if ("feature_switches_configs_crashlytics_enabled".equals(key) && isActive(Feature.DISABLE_TELEMETRY)) {
            hit(Feature.DISABLE_TELEMETRY.featureId);
            return false;
        }
        if ("view_counts_public_visibility_enabled".equals(key) && isActive(Feature.REMOVE_VIEW_COUNT)) {
            hit(Feature.REMOVE_VIEW_COUNT.featureId);
            return false;
        }
        if ("af_ui_chirp_enabled".equals(key) && isActive(Feature.DISABLE_CHIRP_FONT)) {
            hit(Feature.DISABLE_CHIRP_FONT.featureId);
            return false;
        }
        if ("explore_relaunch_enable_immersive_player_across_twitter".equals(key) && isActive(Feature.DISABLE_IMMERSIVE_PLAYER)) {
            hit(Feature.DISABLE_IMMERSIVE_PLAYER.featureId);
            return false;
        }
        if ("home_timeline_disable_home_scroll_position_restoration_on_cold_launch_enabled".equals(key) && isActive(Feature.DISABLE_AUTO_REFRESH)) {
            hit(Feature.DISABLE_AUTO_REFRESH.featureId);
            return false;
        }
        return stockVal;
    }

    public static boolean isClearTrackingParamsActive() {
        boolean on = isActive(Feature.CLEAR_TRACKING_PARAMS);
        if (on) hit(Feature.CLEAR_TRACKING_PARAMS.featureId);
        return on;
    }

    public static boolean isBlockXLiteRedirectActive() {
        boolean on = isActive(Feature.BLOCK_XLITE_REDIRECT);
        if (on) hit(Feature.BLOCK_XLITE_REDIRECT.featureId);
        return on;
    }

    public static String transformShareUrl(String url) {
        if (url == null || url.length() > 4096 || isMasterPaused()) return url;
        if (!(url.startsWith("http://") || url.startsWith("https://"))) return url;
        String out = url;
        if (isActive(Feature.CLEAR_TRACKING_PARAMS)) {
            int qIdx = out.indexOf('?');
            if (qIdx >= 0) {
                int hIdx = out.indexOf('#', qIdx);
                String base = out.substring(0, qIdx);
                String query = hIdx < 0 ? out.substring(qIdx + 1) : out.substring(qIdx + 1, hIdx);
                String frag = hIdx < 0 ? "" : out.substring(hIdx);
                StringBuilder kept = new StringBuilder();
                boolean removed = false;
                for (String part : query.split("&", -1)) {
                    if (part.isEmpty()) continue;
                    int eq = part.indexOf('=');
                    String k = (eq < 0 ? part : part.substring(0, eq)).toLowerCase(Locale.ROOT);
                    if (k.startsWith("utm_") || TRACKING_PARAMS.contains(k)) {
                        removed = true;
                        continue;
                    }
                    if (kept.length() > 0) kept.append('&');
                    kept.append(part);
                }
                if (removed) {
                    hit(Feature.CLEAR_TRACKING_PARAMS.featureId);
                    out = base + (kept.length() > 0 ? "?" + kept : "") + frag;
                }
            }
        }
        if (isActive(Feature.CUSTOM_SHARE_DOMAIN)) {
            String dom = getCustomShareDomain();
            if (out.startsWith("https://x.com/")) {
                out = "https://" + dom + "/" + out.substring("https://x.com/".length());
                hit(Feature.CUSTOM_SHARE_DOMAIN.featureId);
            } else if (out.startsWith("https://twitter.com/")) {
                out = "https://" + dom + "/" + out.substring("https://twitter.com/".length());
                hit(Feature.CUSTOM_SHARE_DOMAIN.featureId);
            }
        }
        return out;
    }

    private static void hit(String id) { HITS.computeIfAbsent(id, k -> new AtomicInteger(0)).incrementAndGet(); }
    public static int getHitCount(String id) { AtomicInteger a = HITS.get(id); return a == null ? 0 : a.get(); }

    public static String formatHits() {
        if (HITS.isEmpty()) return t("No runtime hooks fired yet.", "Chưa ghi nhận lượt hook nào.");
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, AtomicInteger> e : HITS.entrySet()) {
            sb.append("• ").append(e.getKey()).append(": ").append(e.getValue().get()).append('\n');
        }
        return sb.toString().trim();
    }

    public static String exportJson() {
        try {
            JSONObject root = new JSONObject();
            root.put("schema", "zaxor-twitter-v1");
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
            if (!"zaxor-twitter-v1".equals(root.optString("schema"))) return false;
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

    public static void applyWindow(Activity a) {
        if (a == null || a.isFinishing() || a.isDestroyed()) return;
        Window w = a.getWindow();
        if (w == null) return;
        if (isActive(Feature.AMOLED_NIGHT_COMFORT) && !(a instanceof TwitterSettingsActivity)) {
            try { if (Build.VERSION.SDK_INT < 35) w.setNavigationBarColor(Color.BLACK); } catch (Throwable ignored) {}
        }
        if (isActive(Feature.HIGH_REFRESH_RATE)) {
            try {
                Display d = Build.VERSION.SDK_INT >= 30 ? a.getDisplay() : w.getWindowManager().getDefaultDisplay();
                if (d != null) {
                    Display.Mode best = d.getMode();
                    for (Display.Mode m : d.getSupportedModes()) {
                        if (m.getPhysicalWidth() == best.getPhysicalWidth()
                                && m.getPhysicalHeight() == best.getPhysicalHeight()
                                && m.getRefreshRate() > best.getRefreshRate()) {
                            best = m;
                        }
                    }
                    WindowManager.LayoutParams lp = w.getAttributes();
                    if (lp != null && lp.preferredDisplayModeId != best.getModeId()) {
                        lp.preferredDisplayModeId = best.getModeId();
                        w.setAttributes(lp);
                    }
                }
            } catch (Throwable ignored) {}
        }
        ViewGroup decor = (ViewGroup) w.getDecorView();
        if (decor == null) return;
        int lvl = isActive(Feature.AMOLED_NIGHT_COMFORT) ? getDimmerLevel() : 0;
        View ex = decor.findViewWithTag(DIMMER_TAG);
        if (lvl <= 0) {
            if (ex != null) decor.removeView(ex);
        } else {
            int scrim = Color.argb(Math.round((lvl / 100f) * 255f), 28, 16, 4);
            if (ex == null) {
                View ov = new View(a);
                ov.setTag(DIMMER_TAG);
                ov.setClickable(false);
                ov.setFocusable(false);
                ov.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                ov.setBackgroundColor(scrim);
                decor.addView(ov, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            } else {
                ex.setBackgroundColor(scrim);
                ex.bringToFront();
            }
        }
        if (!(a instanceof TwitterSettingsActivity) && a.getClass().getName().endsWith("MainActivity")) {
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
                        new int[]{Color.parseColor("#E61DA1F2"), Color.parseColor("#E614171A")});
                bg.setCornerRadius(dp(a, 16));
                pill.setBackground(bg);
                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                lp.gravity = Gravity.TOP | Gravity.END;
                lp.topMargin = dp(a, 44);
                lp.rightMargin = dp(a, 56);
                pill.setOnClickListener(v -> openSettingsHub(a));
                decor.addView(pill, lp);
            }
        }
    }

    private static int dp(Context ctx, int d) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, d, ctx.getResources().getDisplayMetrics()));
    }
}
