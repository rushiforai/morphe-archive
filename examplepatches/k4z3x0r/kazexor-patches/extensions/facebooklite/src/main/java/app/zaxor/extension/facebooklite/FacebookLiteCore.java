// extensions/facebooklite/src/main/java/app/zaxor/extension/facebooklite/FacebookLiteCore.java
// Java / Android API 26+ / Unified Facebook Lite X0R Feature Enum, System Font Guard, Clean Links & Runtime
// GPL-3.0 credits: sonnytf/patches (7aefa49), MorpheApp

package app.zaxor.extension.facebooklite;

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

import java.io.File;
import java.lang.ref.WeakReference;
import java.util.Arrays;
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
public final class FacebookLiteCore {

    public enum Feature {
        DISABLE_INAPP_BROWSER("disable_inapp_browser", "fbl_disable_inapp_browser", true, true,
                "Disable In-App Browser", "Tắt trình duyệt tích hợp trong app",
                "Disables BrowserLiteInMainProcessActivity & BrowserLiteProxyActivity so links open in your browser.",
                "Vô hiệu hóa BrowserLite để mọi đường dẫn mở thẳng bằng trình duyệt yêu thích."),
        USE_SYSTEM_FONT("use_system_font", "fbl_use_system_font", true, false,
                "Use System Font", "Dùng phông chữ hệ thống",
                "Blocks downloaded Optimistic/InstagramSans font overrides cleanly so Android system font renders everywhere.",
                "Chặn tải đè phông chữ Optimistic/InstagramSans để hiển thị phông chữ hệ thống sắc nét."),
        META_COEXISTENCE("meta_coexistence", "fbl_meta_coexistence", true, true,
                "Install Beside Meta Apps", "Cài song song với app Meta khác",
                "Namespaces shared Meta signature permissions so patched Facebook Lite coexists with Facebook & Messenger.",
                "Tách biệt quyền chữ ký chung của Meta giúp cài song song không xung đột với Facebook & Messenger."),
        DISABLE_TRACKING("disable_tracking", "fbl_disable_tracking", true, true,
                "Disable Tracking & Telemetry", "Tắt theo dõi & Telemetry",
                "Removes AD_ID and AdServices tracking permissions and disables AppMeasurement services.",
                "Gỡ quyền AD_ID / AdServices và vô hiệu hóa dịch vụ đo lường quảng cáo."),
        AMOLED_NIGHT_COMFORT("amoled_night_comfort", "fbl_amoled_night_comfort", true, false,
                "AMOLED Bars & OLED Night Dimmer", "Thanh AMOLED & Lọc dịu mắt ban đêm",
                "Applies pure black navigation bars and an adjustable warm amber eye-protection overlay (0–65%).",
                "Áp dụng thanh hệ thống đen tuyệt đối và lớp lọc tông ấm bảo vệ mắt ban đêm (0–65%)."),
        HIGH_REFRESH_RATE("high_refresh_rate", "fbl_high_refresh_rate", true, false,
                "High Refresh Rate (120Hz)", "Tần số quét cao (120Hz)",
                "Requests the highest supported display refresh rate mode for ultra-smooth feed scrolling.",
                "Chạy màn hình ở tần số quét cao nhất giúp lướt bảng tin cực mượt."),
        CUSTOM_APP_NAME("custom_app_name", "fbl_custom_app_name", false, true,
                "Custom App Name", "Đổi tên ứng dụng",
                "Build-time manifest option to rename the launcher label (e.g. FB Lite X0R).",
                "Đổi tên hiển thị ứng dụng trên màn hình chính khi vá APK."),
        CHANGE_PACKAGE_NAME("change_package_name", "fbl_change_package_name", false, true,
                "Side-by-Side Clone Package", "Cài song song (Đổi Package Name)",
                "Installs Facebook Lite X0R alongside official Facebook Lite cleanly.",
                "Đổi mã gói và authority để cài Facebook Lite X0R song song với bản gốc.");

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

    private static final String PREFS = "zaxor_fblite_patches";
    private static final String KEY_LANG = "fbl_language";
    private static final String KEY_PAUSE = "fbl_master_pause";
    private static final String KEY_DIMMER = "fbl_dimmer_level";
    private static final String PILL_TAG = "zaxor_fbl_pill";
    private static final String DIMMER_TAG = "zaxor_fbl_dimmer";

    private static final String[] BLOCKED_FONT_FILES = {
            "Optimistic_VF_App_Lite.ttf",
            "optimistic_display_bold.ttf",
            "optimistic_display_medium.ttf",
            "optimistic_text_regular.ttf",
            "InstagramSans-Regular.ttf",
            "InstagramSans-Medium.ttf",
            "InstagramSans-Bold.ttf",
            "emoji_font.ttf",
    };

    private static final Set<String> APPLIED = Collections.newSetFromMap(new ConcurrentHashMap<>());
    private static final Map<String, String> DEFAULTS = new ConcurrentHashMap<>();
    private static final Map<String, AtomicInteger> HITS = new ConcurrentHashMap<>();
    private static final AtomicBoolean INIT = new AtomicBoolean(false);
    private static volatile SharedPreferences prefs;
    private static volatile WeakReference<Activity> topAct = new WeakReference<>(null);

    private FacebookLiteCore() {}

    public static void markApplied(String id) { if (id != null && !id.isEmpty()) APPLIED.add(id); }
    public static boolean isApplied(Feature f) { return f != null && APPLIED.contains(f.featureId); }
    public static int getAppliedCount() { return APPLIED.size(); }

    public static void init(Context ctx) {
        if (ctx == null) return;
        try {
            Context app = ctx.getApplicationContext();
            Context t = app != null ? app : ctx;
            if (prefs == null) {
                synchronized (FacebookLiteCore.class) {
                    if (prefs == null) prefs = t.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
                }
            }
        } catch (Throwable ignored) {}
    }

    static void clearForTests() { APPLIED.clear(); DEFAULTS.clear(); HITS.clear(); prefs = null; }

    public static void onAttachBaseContext(Application app, Context base) {
        if (base != null) {
            init(base);
            enforceSystemFontGuard(base, isActive(Feature.USE_SYSTEM_FONT));
        }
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
    }

    private static void enforceSystemFontGuard(Context ctx, boolean enable) {
        try {
            File dir = ctx.getFilesDir();
            if (dir == null) return;
            String baseCanonical = dir.getCanonicalPath() + File.separator;
            for (String fname : BLOCKED_FONT_FILES) {
                File f = new File(dir, fname);
                if (!f.getCanonicalPath().startsWith(baseCanonical)) continue;
                File marker = new File(f, ".blocked");
                if (enable) {
                    if (f.isFile()) {
                        f.delete();
                    }
                    if (!f.exists() && f.mkdir()) {
                        marker.createNewFile();
                        hit(Feature.USE_SYSTEM_FONT.featureId);
                    }
                } else if (f.isDirectory() && marker.isFile()) {
                    marker.delete();
                    f.delete();
                }
            }
        } catch (Throwable ignored) {}
    }

    private static void handleDeepLink(Activity a, Intent i) {
        if (a == null || i == null || a instanceof FacebookLiteSettingsActivity) return;
        Uri d = i.getData();
        if (d != null && "zaxor-fblite".equalsIgnoreCase(d.getScheme()) && "settings".equalsIgnoreCase(d.getHost())) {
            i.setData(null);
            new Handler(Looper.getMainLooper()).post(() -> openSettingsHub(a));
        }
    }

    public static void openSettingsHub(Context ctx) {
        if (ctx == null) return;
        try {
            Intent i = new Intent(ctx, FacebookLiteSettingsActivity.class);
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
            root.put("schema", "zaxor-fblite-v1");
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
            if (!"zaxor-fblite-v1".equals(root.optString("schema"))) return false;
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
        if (isActive(Feature.AMOLED_NIGHT_COMFORT) && !(a instanceof FacebookLiteSettingsActivity)) {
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
        if (!(a instanceof FacebookLiteSettingsActivity) && a.getClass().getName().endsWith("MainActivity")) {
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
                        new int[]{Color.parseColor("#E61877F2"), Color.parseColor("#E60D59BF")});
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
