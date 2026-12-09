// extensions/duolingo/src/main/java/app/zaxor/extension/duolingo/DuolingoCore.java
// Java / Android API 26+ / Unified Duolingo X0R Feature Enum, Study Focus Pomodoro Timer & Runtime
// GPL-3.0 credits (incl. §7(b)): hyzor/hyzor-morphe-patches (4aad84e), hxreborn/morphe-patches (e898390), MorpheApp

package app.zaxor.extension.duolingo;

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
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import app.zaxor.aurora.AuroraI18n;

@SuppressWarnings("unused")
public final class DuolingoCore {

    public enum Feature {
        DISABLE_TRACKING("disable_tracking", "duo_disable_tracking", true, false,
                "Disable Tracking & Ad SDKs", "Tắt theo dõi & SDK quảng cáo",
                "Stops Sentry, Adjust, Firebase Analytics, and third-party ad network init while keeping Facebook login working.",
                "Chặn Sentry, Adjust, Firebase Analytics và SDK quảng cáo bên thứ ba mà vẫn giữ đăng nhập Facebook."),
        AMOLED_DARK_THEME("amoled_dark_theme", "duo_amoled_dark_theme", true, false,
                "AMOLED Dark Theme", "Giao diện đen tuyền AMOLED",
                "Replaces dark slate surfaces (#131F22) with pure OLED black (#000000) and pure black navigation bars.",
                "Đổi nền tối (#131F22) sang đen tuyệt đối (#000000) cùng thanh điều hướng AMOLED tiết kiệm pin."),
        DISABLE_DYNAMIC_ICON("disable_dynamic_icon", "duo_disable_dynamic_icon", true, true,
                "Disable Dynamic App Icon", "Tắt đổi biểu tượng ứng dụng tự động",
                "Removes disabled streak-nag activity aliases so the launcher icon stays clean and consistent.",
                "Gỡ các activity-alias nhắc chuỗi để giữ biểu tượng ứng dụng gọn gàng, không tự đổi."),
        DISABLE_NOTIFICATIONS("disable_notifications", "duo_disable_notifications", false, true,
                "Disable Reminder Notifications", "Tắt thông báo nhắc học",
                "Opt-in manifest patch removing POST_NOTIFICATIONS permission to silence streak reminder prompts.",
                "Gỡ quyền POST_NOTIFICATIONS để tắt hoàn toàn thông báo nhắc học hằng ngày."),
        STUDY_FOCUS_TIMER("study_focus_timer", "duo_study_focus_timer", true, false,
                "Study Focus Pomodoro Timer", "Đồng hồ tập trung học Pomodoro",
                "Built-in 15 / 25 / 45-minute study session timer inside the Duolingo X0R Hub with live pill countdown.",
                "Đồng hồ Pomodoro 15 / 25 / 45 phút tích hợp ngay trong Hub kèm đếm ngược trên nút X0R."),
        OLED_NIGHT_DIMMER("oled_night_dimmer", "duo_oled_night_dimmer", true, false,
                "OLED Night Dimmer", "Lọc dịu mắt ban đêm (OLED)",
                "Adjustable warm amber eye-protection overlay (0–65%) for comfortable late-night lessons.",
                "Lớp phủ tông ấm bảo vệ mắt (0–65%) giúp học buổi tối cực dễ chịu."),
        HIGH_REFRESH_RATE("high_refresh_rate", "duo_high_refresh_rate", true, false,
                "High Refresh Rate (120Hz)", "Tần số quét cao (120Hz)",
                "Requests the highest supported display refresh rate mode for silky lesson animations.",
                "Chạy màn hình ở tần số quét cao nhất giúp hiệu ứng bài học cực kỳ mượt mà."),
        KEEP_SCREEN_AWAKE("keep_screen_awake", "duo_keep_screen_awake", false, false,
                "Keep Screen Awake While Studying", "Giữ màn hình luôn sáng khi học",
                "Prevents the screen from sleeping while reading grammar tips or listening exercises.",
                "Ngăn màn hình tắt giữa chừng khi đọc giải thích ngữ pháp hoặc luyện nghe."),
        CUSTOM_APP_NAME("custom_app_name", "duo_custom_app_name", false, true,
                "Custom App Name", "Đổi tên ứng dụng",
                "Build-time manifest option to rename the launcher label (e.g. Duolingo X0R).",
                "Đổi tên hiển thị ứng dụng trên màn hình chính khi vá APK."),
        CHANGE_PACKAGE_NAME("change_package_name", "duo_change_package_name", false, true,
                "Side-by-Side Clone Package", "Cài song song (Đổi Package Name)",
                "Installs Duolingo X0R alongside official Duolingo cleanly without provider conflicts.",
                "Đổi mã gói và authority để cài Duolingo X0R song song với bản gốc.");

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

    private static final String PREFS = "zaxor_duolingo_patches";
    private static final String KEY_LANG = "duo_language";
    private static final String KEY_PAUSE = "duo_master_pause";
    private static final String KEY_DIMMER = "duo_dimmer_level";
    private static final String PILL_TAG = "zaxor_duo_pill";
    private static final String DIMMER_TAG = "zaxor_duo_dimmer";

    private static final Set<String> APPLIED = Collections.newSetFromMap(new ConcurrentHashMap<>());
    private static final Map<String, String> DEFAULTS = new ConcurrentHashMap<>();
    private static final Map<String, AtomicInteger> HITS = new ConcurrentHashMap<>();
    private static final AtomicBoolean INIT = new AtomicBoolean(false);
    private static final AtomicLong FOCUS_END_MS = new AtomicLong(0L);
    private static volatile SharedPreferences prefs;
    private static volatile WeakReference<Activity> topAct = new WeakReference<>(null);
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static volatile Runnable pendingFocus;

    private DuolingoCore() {}

    public static void markApplied(String id) { if (id != null && !id.isEmpty()) APPLIED.add(id); }
    public static boolean isApplied(Feature f) { return f != null && APPLIED.contains(f.featureId); }
    public static int getAppliedCount() { return APPLIED.size(); }

    public static void init(Context ctx) {
        if (ctx == null) return;
        try {
            Context app = ctx.getApplicationContext();
            Context t = app != null ? app : ctx;
            if (prefs == null) {
                synchronized (DuolingoCore.class) {
                    if (prefs == null) prefs = t.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
                }
            }
        } catch (Throwable ignored) {}
    }

    static void clearForTests() {
        APPLIED.clear();
        DEFAULTS.clear();
        HITS.clear();
        FOCUS_END_MS.set(0L);
        try {
            Runnable r = pendingFocus;
            pendingFocus = null;
            if (r != null) MAIN.removeCallbacks(r);
        } catch (Throwable ignored) {}
        prefs = null;
    }

    public static void onApplicationCreate(Application app) {
        if (app == null) return;
        init(app);
        if (INIT.compareAndSet(false, true)) {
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

    private static void handleDeepLink(Activity a, Intent i) {
        if (a == null || i == null || a instanceof DuolingoSettingsActivity) return;
        Uri d = i.getData();
        if (d != null && "zaxor-duolingo".equalsIgnoreCase(d.getScheme()) && "settings".equalsIgnoreCase(d.getHost())) {
            i.setData(null);
            MAIN.post(() -> openSettingsHub(a));
        }
    }

    public static void openSettingsHub(Context ctx) {
        if (ctx == null) return;
        try {
            Intent i = new Intent(ctx, DuolingoSettingsActivity.class);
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

    public static boolean isDisableTrackingActive() {
        boolean on = isActive(Feature.DISABLE_TRACKING);
        if (on) hit(Feature.DISABLE_TRACKING.featureId);
        return on;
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

    public static synchronized void startFocusTimerMinutes(int minutes) {
        if (pendingFocus != null) {
            MAIN.removeCallbacks(pendingFocus);
            pendingFocus = null;
        }
        if (minutes <= 0) {
            FOCUS_END_MS.set(0L);
            return;
        }
        long end = System.currentTimeMillis() + (minutes * 60_000L);
        FOCUS_END_MS.set(end);
        hit(Feature.STUDY_FOCUS_TIMER.featureId);
        Runnable task = () -> {
            if (FOCUS_END_MS.get() == end) {
                FOCUS_END_MS.set(0L);
                Activity a = topAct.get();
                if (a != null && !a.isFinishing() && !a.isDestroyed()) {
                    try {
                        Toast.makeText(a, t("Duolingo X0R: Study Focus session complete!", "Duolingo X0R: Hoàn thành phiên học tập trung!"), Toast.LENGTH_LONG).show();
                    } catch (Throwable ignored) {}
                }
            }
        };
        pendingFocus = task;
        MAIN.postDelayed(task, minutes * 60_000L);
    }

    public static int getFocusRemainingMinutes() {
        long rem = FOCUS_END_MS.get() - System.currentTimeMillis();
        if (rem <= 0L) return 0;
        return (int) Math.ceil(rem / 60_000.0);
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
            root.put("schema", "zaxor-duolingo-v1");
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
            if (!"zaxor-duolingo-v1".equals(root.optString("schema"))) return false;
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
        if (isActive(Feature.AMOLED_DARK_THEME) && !(a instanceof DuolingoSettingsActivity)) {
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
        int lvl = isActive(Feature.OLED_NIGHT_DIMMER) ? getDimmerLevel() : 0;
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
        if (!(a instanceof DuolingoSettingsActivity)) {
            View existingPill = decor.findViewWithTag(PILL_TAG);
            int remMin = isActive(Feature.STUDY_FOCUS_TIMER) ? getFocusRemainingMinutes() : 0;
            String label = remMin > 0 ? ("X0R " + remMin + "m") : "X0R";
            if (existingPill instanceof TextView) {
                ((TextView) existingPill).setText(label);
            } else if (existingPill == null) {
                TextView pill = new TextView(a);
                pill.setTag(PILL_TAG);
                pill.setText(label);
                pill.setTextColor(Color.WHITE);
                pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
                pill.setTypeface(Typeface.DEFAULT_BOLD);
                pill.setGravity(Gravity.CENTER);
                int padH = dp(a, 10), padV = dp(a, 5);
                pill.setPadding(padH, padV, padH, padV);
                GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                        new int[]{Color.parseColor("#E658CC02"), Color.parseColor("#E63E9C00")});
                bg.setCornerRadius(dp(a, 16));
                pill.setBackground(bg);
                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                lp.gravity = Gravity.TOP | Gravity.END;
                lp.topMargin = dp(a, 44);
                lp.rightMargin = dp(a, 14);
                pill.setOnClickListener(v -> openSettingsHub(a));
                decor.addView(pill, lp);
            }
        }
    }

    private static int dp(Context ctx, int d) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, d, ctx.getResources().getDisplayMetrics()));
    }
}
