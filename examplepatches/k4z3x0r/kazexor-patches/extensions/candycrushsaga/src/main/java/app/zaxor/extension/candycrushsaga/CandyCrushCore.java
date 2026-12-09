// extensions/candycrushsaga/src/main/java/app/zaxor/extension/candycrushsaga/CandyCrushCore.java
// Java / Android API 26+ / Unified Candy Crush Saga X0R Feature Enum, Settings, Ad/Privacy/RPC Hooks & Runtime
// GPL-3.0 credits: hxreborn/morphe-patches (e898390, §7(b) credit preserved), MorpheApp

package app.zaxor.extension.candycrushsaga;

import android.app.Activity;
import android.app.Application;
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
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.TextView;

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
public final class CandyCrushCore {

    public enum Feature {
        HIDE_ADS("hide_ads", "cc_hide_ads", true, false,
                "Hide Ads", "Chặn quảng cáo",
                "Stops King ABM ad SDKs from initializing and cleanly fails interstitial & rewarded ad loads with no-fill.",
                "Ngăn các SDK quảng cáo khởi chạy và chặn quảng cáo xen kẽ / video mượt mà không gây treo game."),
        DISABLE_TRACKING("disable_tracking", "cc_disable_tracking", true, false,
                "Disable Tracking & Telemetry", "Tắt theo dõi & Telemetry",
                "Stops AppsFlyer, Braze, Firebase Analytics, Advertising ID, and Install Referrer tracking.",
                "Chặn AppsFlyer, Braze, Firebase Analytics, mã quảng cáo và trình thu thập nguồn cài đặt."),
        REMOVE_AD_OFFERS("remove_ad_offers", "cc_remove_ad_offers", true, false,
                "Remove Ad Offers", "Gỡ lời mời xem quảng cáo",
                "Disables watch-an-ad offer placements in King ClientApi feature status responses.",
                "Ẩn các lời mời xem quảng cáo nhận thưởng bằng cách lọc phản hồi cấu hình máy chủ."),
        REMOVE_OFFER_POPUPS("remove_offer_popups", "cc_remove_offer_popups", true, false,
                "Remove Offer Pop-Ups", "Ẩn hộp thoại chào bán gói",
                "Blocks promotional bundle, pass, piggy-bank, and limited-time offer pop-up categories.",
                "Chặn các hộp thoại chào bán gói nạp, vé mùa và khuyến mãi giới hạn thời gian."),
        DISABLE_EVENTS("disable_events", "cc_disable_events", false, false,
                "Disable Limited-Time Events", "Ẩn sự kiện đua top & nhiệm vụ",
                "Opt-in toggle turning off episode races, chocolate box, club clash, and leaderboard event clutter.",
                "Tùy chọn ẩn các sự kiện phụ như đua tập, hộp sô-cô-la và bảng xếp hạng gây rối mắt."),
        REMOVE_RATING_PROMPTS("remove_rating_prompts", "cc_remove_rating_prompts", true, false,
                "Remove Rating Prompts", "Ẩn lời nhắc đánh giá game",
                "Removes after-level store rating pop-ups via server config filtering.",
                "Tắt bảng nhắc đánh giá ứng dụng xuất hiện sau khi hoàn thành màn chơi."),
        DISABLE_NOTIFICATIONS("disable_notifications", "cc_disable_notifications", true, false,
                "Disable Notifications", "Tắt thông báo nhắc chơi",
                "Stops local reminder notifications and strips the POST_NOTIFICATIONS prompt.",
                "Tắt lời nhắc quay lại chơi và gỡ lời xin quyền thông báo trên Android."),
        PARKED_ANDROID_AUTO("parked_android_auto", "cc_parked_android_auto", false, true,
                "Parked App for Android Auto", "Hỗ trợ Android Auto khi đỗ xe",
                "Declares game category and CAR_LAUNCHER intent for Android 15+ Android Auto parked mode.",
                "Đăng ký danh mục trò chơi và CAR_LAUNCHER để chơi trên Android Auto khi đỗ xe (Android 15+)."),
        OLED_NIGHT_DIMMER("oled_night_dimmer", "cc_oled_night_dimmer", true, false,
                "OLED Night Dimmer", "Lọc dịu mắt ban đêm (OLED)",
                "Adds an adjustable warm amber eye-protection overlay (0–65%) inside the X0R Hub.",
                "Thêm lớp lọc tông ấm dịu mắt (0–65%) giúp chơi game buổi tối không mỏi mắt."),
        CUSTOM_APP_NAME("custom_app_name", "cc_custom_app_name", false, true,
                "Custom App Name", "Đổi tên ứng dụng",
                "Build-time manifest option to rename the launcher label (e.g. Candy Crush X0R).",
                "Đổi tên hiển thị ứng dụng trên màn hình chính khi vá APK."),
        CHANGE_PACKAGE_NAME("change_package_name", "cc_change_package_name", false, true,
                "Side-by-Side Clone Package", "Cài song song (Đổi Package Name)",
                "Installs Candy Crush X0R alongside official Candy Crush Saga cleanly.",
                "Đổi mã gói và authority để cài Candy Crush X0R song song với bản gốc.");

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

    private static final String PREFS = "zaxor_candycrush_patches";
    private static final String KEY_LANG = "cc_language";
    private static final String KEY_PAUSE = "cc_master_pause";
    private static final String KEY_DIMMER = "cc_dimmer_level";
    private static final String PILL_TAG = "zaxor_cc_pill";
    private static final String DIMMER_TAG = "zaxor_cc_dimmer";

    private static final Set<String> APPLIED = Collections.newSetFromMap(new ConcurrentHashMap<>());
    private static final Map<String, String> DEFAULTS = new ConcurrentHashMap<>();
    private static final Map<String, AtomicInteger> HITS = new ConcurrentHashMap<>();
    private static final AtomicBoolean INIT = new AtomicBoolean(false);
    private static volatile SharedPreferences prefs;
    private static volatile WeakReference<Activity> topAct = new WeakReference<>(null);

    private CandyCrushCore() {}

    public static void markApplied(String id) {
        if (id != null && !id.isEmpty()) APPLIED.add(id);
    }

    public static boolean isApplied(Feature f) { return f != null && APPLIED.contains(f.featureId); }
    public static int getAppliedCount() { return APPLIED.size(); }

    public static void init(Context ctx) {
        if (ctx == null) return;
        try {
            Context app = ctx.getApplicationContext();
            Context t = app != null ? app : ctx;
            if (prefs == null) {
                synchronized (CandyCrushCore.class) {
                    if (prefs == null) prefs = t.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
                }
            }
        } catch (Throwable ignored) {}
    }

    static void clearForTests() { APPLIED.clear(); DEFAULTS.clear(); HITS.clear(); prefs = null; }

    public static void onHostActivityCreate(Activity activity) {
        if (activity == null) return;
        init(activity);
        Application app = activity.getApplication();
        if (app != null && INIT.compareAndSet(false, true)) {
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
        topAct = new WeakReference<>(activity);
        handleDeepLink(activity, activity.getIntent());
    }

    public static void onActivityNewIntent(Activity a, Intent i) { handleDeepLink(a, i); }

    private static void handleDeepLink(Activity a, Intent i) {
        if (a == null || i == null || a instanceof CandyCrushSettingsActivity) return;
        Uri d = i.getData();
        if (d != null && "zaxor-candycrush".equalsIgnoreCase(d.getScheme()) && "settings".equalsIgnoreCase(d.getHost())) {
            i.setData(null);
            new Handler(Looper.getMainLooper()).post(() -> openSettingsHub(a));
        }
    }

    public static void openSettingsHub(Context ctx) {
        if (ctx == null) return;
        try {
            Intent i = new Intent(ctx, CandyCrushSettingsActivity.class);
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

    public static boolean isActive(Feature f) {
        return f != null && isApplied(f) && !isMasterPaused() && isToggledOn(f);
    }

    public static void setEnabled(Feature f, boolean on) {
        SharedPreferences p = prefs;
        if (f != null && p != null) p.edit().putBoolean(f.prefKey, on).commit();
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

    public static boolean isHideAdsActive() {
        boolean on = isActive(Feature.HIDE_ADS);
        if (on) hit(Feature.HIDE_ADS.featureId);
        return on;
    }

    public static boolean isDisableTrackingActive() {
        boolean on = isActive(Feature.DISABLE_TRACKING);
        if (on) hit(Feature.DISABLE_TRACKING.featureId);
        return on;
    }

    public static boolean isDisableNotificationsActive() {
        boolean on = isActive(Feature.DISABLE_NOTIFICATIONS);
        if (on) hit(Feature.DISABLE_NOTIFICATIONS.featureId);
        return on;
    }

    static void recordServerHit(String featureId) {
        hit(featureId);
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
            root.put("schema", "zaxor-candycrush-v1");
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
            if (!"zaxor-candycrush-v1".equals(root.optString("schema"))) return false;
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
        ViewGroup decor = (ViewGroup) w.getDecorView();
        if (decor == null) return;
        int lvl = isActive(Feature.OLED_NIGHT_DIMMER) ? getDimmerLevel() : 0;
        View ex = decor.findViewWithTag(DIMMER_TAG);
        if (lvl <= 0) {
            if (ex != null) decor.removeView(ex);
        } else {
            int scrim = Color.argb(Math.round((lvl / 100f) * 255f), 34, 18, 4);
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
        if (!(a instanceof CandyCrushSettingsActivity) && a.getClass().getName().endsWith("CandyCrushSagaActivity")) {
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
                        new int[]{Color.parseColor("#E6FF4081"), Color.parseColor("#E6FF9100")});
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
