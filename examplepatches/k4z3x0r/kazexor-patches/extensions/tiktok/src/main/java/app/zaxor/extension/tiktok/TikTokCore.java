// extensions/tiktok/src/main/java/app/zaxor/extension/tiktok/TikTokCore.java
// Java / Android API 26+ / Unified TikTok X0R Feature Enum, Feed/Ad/Telemetry/URL Filter & Runtime
// GPL-3.0 credits: SysAdminDoc/hushfeed (89a84da), icysymmetra/tiktok-patches-for-morphe (8759b34), MorpheApp

package app.zaxor.extension.tiktok;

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
import android.widget.Toast;

import org.json.JSONObject;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import app.zaxor.aurora.AuroraI18n;

@SuppressWarnings("unused")
public final class TikTokCore {

    public enum Feature {
        BLOCK_FEED_ADS("block_feed_ads", "tt_block_feed_ads", true, false,
                "Block Feed Ads & Sponsored Cards", "Chặn quảng cáo & bài tài trợ trên Feed",
                "Filters sponsored Aweme feed items, paid promotions, and ad cards out of the For You and Following feeds.",
                "Lọc bỏ video quảng cáo, nội dung tài trợ và thẻ quảng bá khỏi bảng tin Dành cho bạn & Đang theo dõi."),
        SKIP_SPLASH_ADS("skip_splash_ads", "tt_skip_splash_ads", true, false,
                "Skip Splash & TopView Ads", "Bỏ qua quảng cáo mở app (Splash/TopView)",
                "Stops Splash and TopView ad preload tasks from hijacking app startup.",
                "Ngăn tác vụ tải trước quảng cáo Splash và TopView khi vừa mở ứng dụng."),
        DISABLE_TELEMETRY("disable_telemetry", "tt_disable_telemetry", true, false,
                "Disable Telemetry & AppLog", "Tắt Telemetry & AppLog",
                "Drops ByteDance AppLog tracking events, AppsFlyer init, and AD_ID/AdServices permissions.",
                "Chặn sự kiện theo dõi ByteDance AppLog, AppsFlyer và gỡ quyền mã quảng cáo AD_ID."),
        SANITIZE_LINKS("sanitize_links", "tt_sanitize_links", true, false,
                "Sanitize Sharing Links", "Làm sạch liên kết chia sẻ",
                "Strips utm_*, _t, _r, checksum, share_link_id, and sec_uid tracking tokens from shared TikTok links.",
                "Gỡ bỏ các tham số theo dõi utm_*, _t, _r, share_link_id, sec_uid khỏi link chia sẻ."),
        DISABLE_PITAYA_AI("disable_pitaya_ai", "tt_disable_pitaya_ai", true, false,
                "Disable On-Device Pitaya AI", "Tắt AI chạy ngầm Pitaya",
                "Prevents background Pitaya on-device ML plugin initialization to save battery and RAM.",
                "Ngăn nạp nền bộ máy AI cục bộ Pitaya giúp giảm hao pin và tiết kiệm RAM."),
        FORCE_SDR("force_sdr", "tt_force_sdr", false, false,
                "Play SDR Instead of HDR", "Phát SDR thay cho HDR",
                "Opt-in toggle disabling sudden blinding HDR brightness spikes on OLED screens.",
                "Tùy chọn tắt HDR tự động để tránh màn hình OLED bị chói sáng đột ngột khi lướt video."),
        STOP_LOOPING("stop_looping", "tt_stop_looping", false, false,
                "Stop Video Looping", "Tắt tự động lặp lại video",
                "Opt-in toggle preventing TTVideoEngine from looping finished videos endlessly.",
                "Tùy chọn dừng lặp lại vô tận sau khi video phát xong."),
        ORIGINAL_AUDIO("original_audio", "tt_original_audio", true, false,
                "Play Original Audio (No Auto-Dub)", "Phát âm thanh gốc (Tắt lồng tiếng AI)",
                "Disables automatic AI TTS dubbing and translated audio tracks so creators keep their natural voice.",
                "Tắt tự động lồng tiếng AI để luôn nghe giọng gốc tự nhiên của tác giả."),
        BLOCK_POPUPS("block_popups", "tt_block_popups", true, false,
                "Block Popups & Floating Pendants", "Chặn Popup & biểu tượng nổi khuyến mãi",
                "Suppresses PopSuite promo dialogs and floating coin/reward pendant overlays.",
                "Ẩn các hộp thoại khuyến mãi PopSuite và biểu tượng nổi gây rối tầm nhìn."),
        HIDE_POI_OVERLAYS("hide_poi_overlays", "tt_hide_poi_overlays", true, false,
                "Hide POI & Promo Overlays", "Ẩn thẻ địa điểm & nhãn quảng bá",
                "Declutters location POI anchor chips and promotional sticker badges over videos.",
                "Làm gọn màn hình video bằng cách ẩn thẻ địa điểm POI và nhãn quảng bá."),
        HIDE_SHOP_LIVE("hide_shop_live", "tt_hide_shop_live", true, false,
                "Hide Shop & LIVE Feed Cards", "Ẩn thẻ Shop & LIVE trên bảng tin",
                "Filters TikTok Shop product cards and unfollowed LIVE broadcasts from the main feed.",
                "Lọc bỏ thẻ bán hàng TikTok Shop và phòng LIVE ngẫu nhiên khỏi bảng tin chính."),
        HIDE_AI_CONTENT("hide_ai_content", "tt_hide_ai_content", false, false,
                "Hide AI-Generated Content", "Ẩn video do AI tạo",
                "Opt-in filter hiding feed videos flagged with AIGC / AI-generated disclosure metadata.",
                "Tùy chọn lọc ẩn các video được gắn nhãn nội dung tạo bởi AI (AIGC)."),
        EXACT_COUNTS("exact_counts", "tt_exact_counts", true, false,
                "Show Exact Counts", "Hiển thị số liệu chính xác",
                "Displays exact unrounded like, comment, and view counts instead of abbreviated K/M values.",
                "Hiển thị chính xác số lượt thích, bình luận và xem thay vì làm tròn K/M."),
        PIP_SUPPORT("pip_support", "tt_pip_support", true, true,
                "Picture-in-Picture Support", "Hỗ trợ Hình trong hình (PiP)",
                "Enables Android Picture-in-Picture manifest flags on TikTok's MainActivity.",
                "Bật cờ Picture-in-Picture của Android cho màn hình chính TikTok."),
        HIGH_REFRESH_RATE("high_refresh_rate", "tt_high_refresh_rate", true, false,
                "High Refresh Rate (120Hz)", "Tần số quét cao (120Hz)",
                "Requests the highest supported display refresh rate mode for silky feed scrolling.",
                "Giữ màn hình ở tần số quét cao nhất giúp cuộn bảng tin siêu mượt."),
        AMOLED_NIGHT_COMFORT("amoled_night_comfort", "tt_amoled_night_comfort", true, false,
                "AMOLED Bars & OLED Night Dimmer", "Thanh AMOLED & Lọc dịu mắt ban đêm",
                "Applies true black system bars and an adjustable warm amber eye-protection overlay (0–65%).",
                "Áp dụng thanh hệ thống đen tuyệt đối và lớp lọc tông ấm bảo vệ mắt ban đêm (0–65%)."),
        KEEP_SCREEN_AWAKE("keep_screen_awake", "tt_keep_screen_awake", false, false,
                "Keep Screen Awake", "Giữ màn hình luôn sáng",
                "Opt-in toggle keeping the display awake while watching videos.",
                "Tùy chọn giữ màn hình luôn sáng khi xem video."),
        CUSTOM_APP_NAME("custom_app_name", "tt_custom_app_name", false, true,
                "Custom App Name", "Đổi tên ứng dụng",
                "Build-time manifest option to rename the launcher label (e.g. TikTok X0R).",
                "Đổi tên hiển thị ứng dụng trên màn hình chính khi vá APK."),
        CHANGE_PACKAGE_NAME("change_package_name", "tt_change_package_name", false, true,
                "Side-by-Side Clone Package", "Cài song song (Đổi Package Name)",
                "Installs TikTok X0R alongside official TikTok cleanly by rewriting package and authorities.",
                "Đổi mã gói và authority để cài TikTok X0R song song với bản TikTok gốc.");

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

    private static final String PREFS = "zaxor_tiktok_patches";
    private static final String KEY_LANG = "tt_language";
    private static final String KEY_PAUSE = "tt_master_pause";
    private static final String KEY_DIMMER = "tt_dimmer_level";
    private static final String PILL_TAG = "zaxor_tt_pill";
    private static final String DIMMER_TAG = "zaxor_tt_dimmer";

    private static final Set<String> TRACKING_PARAMS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "utm_source", "utm_medium", "utm_campaign", "utm_term", "utm_content",
            "_t", "_r", "checksum", "share_link_id", "share_item_id", "share_app_id",
            "sec_uid", "sec_user_id", "user_id", "social_sharing", "ug_btm",
            "is_from_webapp", "sender_device", "sender_web_id", "tt_from", "u_code", "timestamp"
    )));

    private static final Set<String> APPLIED = Collections.newSetFromMap(new ConcurrentHashMap<>());
    private static final Map<String, String> DEFAULTS = new ConcurrentHashMap<>();
    private static final Map<String, AtomicInteger> HITS = new ConcurrentHashMap<>();
    private static final AtomicBoolean INIT = new AtomicBoolean(false);
    private static volatile SharedPreferences prefs;
    private static volatile WeakReference<Activity> topAct = new WeakReference<>(null);

    private TikTokCore() {}

    public static void markApplied(String id) { if (id != null && !id.isEmpty()) APPLIED.add(id); }
    public static boolean isApplied(Feature f) { return f != null && APPLIED.contains(f.featureId); }
    public static int getAppliedCount() { return APPLIED.size(); }

    public static void init(Context ctx) {
        if (ctx == null) return;
        try {
            Context app = ctx.getApplicationContext();
            Context t = app != null ? app : ctx;
            if (prefs == null) {
                synchronized (TikTokCore.class) {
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
        if (a == null || i == null || a instanceof TikTokSettingsActivity) return;
        Uri d = i.getData();
        if (d != null && "zaxor-tiktok".equalsIgnoreCase(d.getScheme()) && "settings".equalsIgnoreCase(d.getHost())) {
            i.setData(null);
            new Handler(Looper.getMainLooper()).post(() -> openSettingsHub(a));
        }
    }

    public static void openSettingsHub(Context ctx) {
        if (ctx == null) return;
        try {
            Intent i = new Intent(ctx, TikTokSettingsActivity.class);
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

    // ---- Runtime DEX Bridge Hooks ----

    public static boolean isSkipSplashAdsActive() {
        boolean on = isActive(Feature.SKIP_SPLASH_ADS);
        if (on) hit(Feature.SKIP_SPLASH_ADS.featureId);
        return on;
    }

    public static boolean isDisableTelemetryActive() {
        boolean on = isActive(Feature.DISABLE_TELEMETRY);
        if (on) hit(Feature.DISABLE_TELEMETRY.featureId);
        return on;
    }

    public static boolean isDisablePitayaActive() {
        boolean on = isActive(Feature.DISABLE_PITAYA_AI);
        if (on) hit(Feature.DISABLE_PITAYA_AI.featureId);
        return on;
    }

    public static boolean isForceSdrActive() {
        boolean on = isActive(Feature.FORCE_SDR);
        if (on) hit(Feature.FORCE_SDR.featureId);
        return on;
    }

    public static boolean overrideLooping(boolean stockLooping) {
        if (stockLooping && isActive(Feature.STOP_LOOPING)) {
            hit(Feature.STOP_LOOPING.featureId);
            return false;
        }
        return stockLooping;
    }

    public static boolean isOriginalAudioActive() {
        boolean on = isActive(Feature.ORIGINAL_AUDIO);
        if (on) hit(Feature.ORIGINAL_AUDIO.featureId);
        return on;
    }

    public static boolean isBlockPopupsActive() {
        boolean on = isActive(Feature.BLOCK_POPUPS);
        if (on) hit(Feature.BLOCK_POPUPS.featureId);
        return on;
    }

    public static boolean isHidePoiOverlaysActive() {
        boolean on = isActive(Feature.HIDE_POI_OVERLAYS);
        if (on) hit(Feature.HIDE_POI_OVERLAYS.featureId);
        return on;
    }

    public static boolean isExactCountsActive() {
        boolean on = isActive(Feature.EXACT_COUNTS);
        if (on) hit(Feature.EXACT_COUNTS.featureId);
        return on;
    }

    public static String formatExactCount(long count) {
        hit(Feature.EXACT_COUNTS.featureId);
        return String.format(Locale.US, "%,d", count);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static List filterFeedItems(List items) {
        if (items == null || items.isEmpty() || isMasterPaused()) return items;
        boolean filterAds = isActive(Feature.BLOCK_FEED_ADS);
        boolean filterShopLive = isActive(Feature.HIDE_SHOP_LIVE);
        boolean filterAi = isActive(Feature.HIDE_AI_CONTENT);
        if (!filterAds && !filterShopLive && !filterAi) return items;
        try {
            List out = new ArrayList(items.size());
            for (Object item : items) {
                if (item == null) continue;
                if (filterAds && isBoolMethodTrue(item, "isAd")) {
                    hit(Feature.BLOCK_FEED_ADS.featureId);
                    continue;
                }
                if (filterShopLive && (isBoolMethodTrue(item, "isLive") || isBoolMethodTrue(item, "isEcommerce"))) {
                    hit(Feature.HIDE_SHOP_LIVE.featureId);
                    continue;
                }
                if (filterAi && isBoolMethodTrue(item, "isAigc")) {
                    hit(Feature.HIDE_AI_CONTENT.featureId);
                    continue;
                }
                out.add(item);
            }
            return out.isEmpty() ? items : out;
        } catch (Throwable ignored) {
            return items;
        }
    }

    private static boolean isBoolMethodTrue(Object target, String name) {
        try {
            Method m = target.getClass().getMethod(name);
            Object r = m.invoke(target);
            return Boolean.TRUE.equals(r);
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static String cleanShareUrl(String url) {
        if (url == null || url.length() > 4096 || !isActive(Feature.SANITIZE_LINKS)) return url;
        if (!(url.startsWith("http://") || url.startsWith("https://"))) return url;
        int qIdx = url.indexOf('?');
        if (qIdx < 0) return url;
        int hIdx = url.indexOf('#', qIdx);
        String base = url.substring(0, qIdx);
        String query = hIdx < 0 ? url.substring(qIdx + 1) : url.substring(qIdx + 1, hIdx);
        String frag = hIdx < 0 ? "" : url.substring(hIdx);
        if (query.isEmpty()) return url;
        StringBuilder kept = new StringBuilder();
        boolean removed = false;
        for (String part : query.split("&", -1)) {
            if (part.isEmpty()) continue;
            int eq = part.indexOf('=');
            String key = (eq < 0 ? part : part.substring(0, eq)).toLowerCase(Locale.ROOT);
            if (key.startsWith("utm_") || TRACKING_PARAMS.contains(key)) {
                removed = true;
                continue;
            }
            if (kept.length() > 0) kept.append('&');
            kept.append(part);
        }
        if (!removed) return url;
        hit(Feature.SANITIZE_LINKS.featureId);
        return base + (kept.length() > 0 ? "?" + kept : "") + frag;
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
            root.put("schema", "zaxor-tiktok-v1");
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
            if (!"zaxor-tiktok-v1".equals(root.optString("schema"))) return false;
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

    private static final Set<Window> OWNED_WAKE_WINDOWS =
            Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));

    public static void applyWindow(Activity a) {
        if (a == null || a.isFinishing() || a.isDestroyed()) return;
        Window w = a.getWindow();
        if (w == null) return;
        if (isActive(Feature.KEEP_SCREEN_AWAKE)) {
            if ((w.getAttributes().flags & WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) == 0) {
                OWNED_WAKE_WINDOWS.add(w);
            }
            w.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        } else if (OWNED_WAKE_WINDOWS.remove(w)) {
            w.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        }
        if (isActive(Feature.AMOLED_NIGHT_COMFORT) && !(a instanceof TikTokSettingsActivity)) {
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
        if (!(a instanceof TikTokSettingsActivity) && a.getClass().getName().endsWith("MainActivity")) {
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
                        new int[]{Color.parseColor("#E6FE2C55"), Color.parseColor("#E625F4EE")});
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
