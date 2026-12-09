// extensions/tinder/src/main/java/app/zaxor/extension/tinder/TinderWindowController.java
// Java / Android API 26+ / Unified Window surfaces (AMOLED, Dimmer, 120Hz, Keep Awake, Floating X0R Pill,
// Double-Back Exit (fragment-safe root guard), Legal Settings row, Banner hiding, Symlink-safe Cache Cleaner)

package app.zaxor.extension.tinder;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.os.SystemClock;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Display;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.lang.reflect.Method;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;

import app.zaxor.aurora.AuroraComponents;
import app.zaxor.aurora.AuroraI18n;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

@SuppressWarnings("unused")
public final class TinderWindowController {

    private static final String DIMMER_TAG = "zaxor_tinder_dimmer_overlay";
    private static final String PILL_TAG = "zaxor_tinder_floating_pill";
    private static final String AUTH_HELPER_TAG = "zaxor_tinder_auth_login_helper";
    private static final String LEGAL_ROW_TAG = "zaxor_tinder_legal_row";
    private static final String MAIN_ACTIVITY_NAME = "com.tinder.main.internal.MainActivity";
    private static final String AUTH_START_ACTIVITY_NAME = "com.tinder.feature.auth.internal.activity.AuthStartActivity";

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Set<Window> OWNED_KEEP_ON = Collections.newSetFromMap(new WeakHashMap<>());
    private static final Set<Window> OWNED_HIGH_REFRESH = Collections.newSetFromMap(new WeakHashMap<>());
    private static final WeakHashMap<Window, AmoledOrigin> OWNED_AMOLED = new WeakHashMap<>();
    private static final WeakHashMap<Activity, Integer> OWNED_ORIENTATION = new WeakHashMap<>();
    private static final WeakHashMap<Window, Float> OWNED_BRIGHTNESS = new WeakHashMap<>();
    private static final WeakHashMap<Activity, Float> OWNED_FONT_SCALE = new WeakHashMap<>();
    private static final Set<View> OWNED_MONOCHROME = Collections.newSetFromMap(new WeakHashMap<>());
    private static volatile Paint monochromePaint;

    private static volatile long lastBackPressMs;
    private static volatile long mainSessionStartMs;
    private static volatile boolean sessionBreakNotified;
    private static volatile boolean authHelperDismissed;

    private static final class AmoledOrigin {
        final int statusBarColor;
        final int navBarColor;
        final Drawable decorBg;

        AmoledOrigin(int statusBarColor, int navBarColor, Drawable decorBg) {
            this.statusBarColor = statusBarColor;
            this.navBarColor = navBarColor;
            this.decorBg = decorBg;
        }
    }

    private TinderWindowController() {
    }

    public static void applyToActivity(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        TinderAppLock.applyRecentsShield(activity);
        applyKeepScreenOn(activity);
        applyOrientationLock(activity);
        applyHighRefreshRate(activity);
        applyAmoledSurface(activity);
        applyNightDimmer(activity);
        applyGrayscaleMindfulMode(activity);
        applyOutdoorCardBrightness(activity);
        applyCustomFontScale(activity);
        TinderWaveVController.applyHighContrastBioScrim(activity);
        syncFloatingPill(activity);
        syncAuthLoginHelperPill(activity);
    }

    public static void applyGrayscaleMindfulMode(Activity activity) {
        if (activity == null || activity instanceof TinderSettingsActivity) return;
        Window w = activity.getWindow();
        if (w == null) return;
        View decor = w.getDecorView();
        if (decor == null) return;
        boolean want = TinderSettings.isFeatureActive(TinderPatchFeature.GRAYSCALE_MINDFUL_MODE);
        try {
            if (want) {
                Paint p = monochromePaint;
                if (p == null) {
                    p = new Paint();
                    ColorMatrix cm = new ColorMatrix();
                    cm.setSaturation(0f);
                    p.setColorFilter(new ColorMatrixColorFilter(cm));
                    monochromePaint = p;
                }
                decor.setLayerType(View.LAYER_TYPE_HARDWARE, p);
                synchronized (OWNED_MONOCHROME) {
                    OWNED_MONOCHROME.add(decor);
                }
                TinderHooks.recordHit(TinderPatchFeature.GRAYSCALE_MINDFUL_MODE.featureId);
            } else {
                boolean owned;
                synchronized (OWNED_MONOCHROME) {
                    owned = OWNED_MONOCHROME.remove(decor);
                }
                if (owned) {
                    decor.setLayerType(View.LAYER_TYPE_NONE, null);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    public static void applyOutdoorCardBrightness(Activity activity) {
        if (activity == null || activity instanceof TinderSettingsActivity) return;
        Window w = activity.getWindow();
        if (w == null) return;
        boolean want = TinderSettings.isFeatureActive(TinderPatchFeature.OUTDOOR_CARD_BRIGHTNESS);
        try {
            WindowManager.LayoutParams lp = w.getAttributes();
            if (lp == null) return;
            if (want) {
                synchronized (OWNED_BRIGHTNESS) {
                    if (!OWNED_BRIGHTNESS.containsKey(w)) {
                        OWNED_BRIGHTNESS.put(w, lp.screenBrightness);
                    }
                }
                float target = TinderSettings.getBrightnessPct() / 100f;
                if (Math.abs(lp.screenBrightness - target) > 0.01f) {
                    lp.screenBrightness = target;
                    w.setAttributes(lp);
                    TinderHooks.recordHit(TinderPatchFeature.OUTDOOR_CARD_BRIGHTNESS.featureId);
                }
            } else {
                Float orig;
                synchronized (OWNED_BRIGHTNESS) {
                    orig = OWNED_BRIGHTNESS.remove(w);
                }
                if (orig != null) {
                    lp.screenBrightness = orig;
                    w.setAttributes(lp);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    public static void applyCustomFontScale(Activity activity) {
        if (activity == null || activity instanceof TinderSettingsActivity) return;
        try {
            Resources res = activity.getResources();
            if (res == null) return;
            Configuration cfg = res.getConfiguration();
            DisplayMetrics dm = res.getDisplayMetrics();
            if (cfg == null || dm == null) return;
            boolean active = TinderSettings.isFeatureActive(TinderPatchFeature.CUSTOM_UI_FONT_SCALE);
            int pct = TinderSettings.getFontScalePct();
            if (active && pct != 100) {
                float target = pct / 100f;
                synchronized (OWNED_FONT_SCALE) {
                    if (!OWNED_FONT_SCALE.containsKey(activity)) {
                        OWNED_FONT_SCALE.put(activity, cfg.fontScale);
                    }
                }
                if (Math.abs(cfg.fontScale - target) > 0.01f) {
                    cfg.fontScale = target;
                    dm.scaledDensity = dm.density * target;
                    res.updateConfiguration(cfg, dm);
                    TinderHooks.recordHit(TinderPatchFeature.CUSTOM_UI_FONT_SCALE.featureId);
                }
            } else {
                Float orig;
                synchronized (OWNED_FONT_SCALE) {
                    orig = OWNED_FONT_SCALE.remove(activity);
                }
                if (orig != null && Math.abs(cfg.fontScale - orig) > 0.01f) {
                    cfg.fontScale = orig;
                    dm.scaledDensity = dm.density * orig;
                    res.updateConfiguration(cfg, dm);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    public static void applyOrientationLock(Activity activity) {
        if (activity == null || activity instanceof TinderSettingsActivity) return;
        try {
            if (!TinderSettings.isFeatureActive(TinderPatchFeature.ORIENTATION_LOCK)) {
                Integer orig;
                synchronized (OWNED_ORIENTATION) {
                    orig = OWNED_ORIENTATION.remove(activity);
                }
                if (orig != null && activity.getRequestedOrientation() != orig) {
                    activity.setRequestedOrientation(orig);
                }
                return;
            }
            int mode = TinderSettings.getOrientationMode();
            int targetOrient;
            if (mode == TinderSettings.ORIENT_SENSOR_PORTRAIT) {
                targetOrient = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT;
            } else if (mode == TinderSettings.ORIENT_FULL_SENSOR) {
                targetOrient = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_FULL_SENSOR;
            } else {
                targetOrient = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT;
            }
            synchronized (OWNED_ORIENTATION) {
                if (!OWNED_ORIENTATION.containsKey(activity)) {
                    OWNED_ORIENTATION.put(activity, activity.getRequestedOrientation());
                }
            }
            if (activity.getRequestedOrientation() != targetOrient) {
                activity.setRequestedOrientation(targetOrient);
                TinderHooks.recordHit(TinderPatchFeature.ORIENTATION_LOCK.featureId);
            }
        } catch (Throwable ignored) {
        }
    }

    public static void applyKeepScreenOn(Activity activity) {
        Window w = activity.getWindow();
        if (w == null) return;
        boolean wantOn = TinderSettings.isFeatureActive(TinderPatchFeature.KEEP_SCREEN_ON);
        try {
            if (wantOn) {
                int flags = w.getAttributes() != null ? w.getAttributes().flags : 0;
                if ((flags & WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) == 0) {
                    synchronized (OWNED_KEEP_ON) {
                        OWNED_KEEP_ON.add(w);
                    }
                    w.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                }
            } else {
                boolean owned;
                synchronized (OWNED_KEEP_ON) {
                    owned = OWNED_KEEP_ON.remove(w);
                }
                if (owned) {
                    w.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    @SuppressWarnings("deprecation")
    public static void applyHighRefreshRate(Activity activity) {
        Window w = activity.getWindow();
        if (w == null) return;
        try {
            boolean governorThrottle = TinderSettings.isFeatureActive(TinderPatchFeature.THERMAL_BATTERY_GOVERNOR)
                    && isThermallyOrBatteryConstrained(activity);
            if (!TinderSettings.isFeatureActive(TinderPatchFeature.HIGH_REFRESH_RATE) || governorThrottle) {
                if (governorThrottle) {
                    TinderHooks.recordHit(TinderPatchFeature.THERMAL_BATTERY_GOVERNOR.featureId);
                }
                boolean owned;
                synchronized (OWNED_HIGH_REFRESH) {
                    owned = OWNED_HIGH_REFRESH.remove(w);
                }
                if (owned) {
                    WindowManager.LayoutParams lp = w.getAttributes();
                    if (lp != null && (lp.preferredDisplayModeId != 0 || lp.preferredRefreshRate != 0f)) {
                        lp.preferredDisplayModeId = 0;
                        lp.preferredRefreshRate = 0f;
                        w.setAttributes(lp);
                    }
                }
                return;
            }
            Display display = Build.VERSION.SDK_INT >= 30
                    ? activity.getDisplay()
                    : activity.getWindowManager().getDefaultDisplay();
            if (display == null) return;
            Display.Mode[] modes = display.getSupportedModes();
            if (modes == null || modes.length == 0) return;
            Display.Mode current = display.getMode();
            Display.Mode best = current;
            for (Display.Mode m : modes) {
                if (m.getPhysicalWidth() == current.getPhysicalWidth()
                        && m.getPhysicalHeight() == current.getPhysicalHeight()
                        && m.getRefreshRate() > best.getRefreshRate()) {
                    best = m;
                }
            }
            WindowManager.LayoutParams lp = w.getAttributes();
            if (lp != null && lp.preferredDisplayModeId != best.getModeId()) {
                synchronized (OWNED_HIGH_REFRESH) {
                    OWNED_HIGH_REFRESH.add(w);
                }
                lp.preferredDisplayModeId = best.getModeId();
                lp.preferredRefreshRate = best.getRefreshRate();
                w.setAttributes(lp);
                TinderHooks.recordHit(TinderPatchFeature.HIGH_REFRESH_RATE.featureId);
            }
        } catch (Throwable ignored) {
        }
    }

    @SuppressWarnings("deprecation")
    public static void applyAmoledSurface(Activity activity) {
        if (activity instanceof TinderSettingsActivity) return;
        Window w = activity.getWindow();
        if (w == null) return;
        try {
            if (!TinderSettings.isFeatureActive(TinderPatchFeature.AMOLED_THEME)) {
                AmoledOrigin orig;
                synchronized (OWNED_AMOLED) {
                    orig = OWNED_AMOLED.remove(w);
                }
                if (orig != null) {
                    w.setStatusBarColor(orig.statusBarColor);
                    w.setNavigationBarColor(orig.navBarColor);
                    View decor = w.getDecorView();
                    if (decor != null) {
                        decor.setBackground(orig.decorBg);
                    }
                }
                return;
            }
            int uiMode = activity.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
            if (uiMode != Configuration.UI_MODE_NIGHT_YES) return;
            View decor = w.getDecorView();
            synchronized (OWNED_AMOLED) {
                if (!OWNED_AMOLED.containsKey(w)) {
                    OWNED_AMOLED.put(w, new AmoledOrigin(
                            w.getStatusBarColor(),
                            w.getNavigationBarColor(),
                            decor != null ? decor.getBackground() : null));
                }
            }
            w.setStatusBarColor(Color.BLACK);
            w.setNavigationBarColor(Color.BLACK);
            if (decor != null) {
                decor.setBackgroundColor(Color.BLACK);
            }
            TinderHooks.recordHit(TinderPatchFeature.AMOLED_THEME.featureId);
        } catch (Throwable ignored) {
        }
    }

    public static void applyNightDimmer(Activity activity) {
        if (activity == null) return;
        Window w = activity.getWindow();
        if (w == null) return;
        ViewGroup decor = (ViewGroup) w.getDecorView();
        if (decor == null) return;
        applyNightDimmerToDecor(activity, decor);
    }

    public static void applyNightDimmerToDialog(Context ctx, android.app.Dialog dialog) {
        if (ctx == null || dialog == null || dialog.getWindow() == null) return;
        ViewGroup decor = (ViewGroup) dialog.getWindow().getDecorView();
        if (decor != null) {
            applyNightDimmerToDecor(ctx, decor);
        }
    }

    private static void applyNightDimmerToDecor(Context ctx, ViewGroup decor) {
        try {
            boolean enabled = TinderSettings.isFeatureActive(TinderPatchFeature.SCREEN_COMFORT_DIMMER);
            int level = enabled ? TinderSettings.getDimmerLevel() : 0;
            View existing = decor.findViewWithTag(DIMMER_TAG);
            if (level <= 0) {
                if (existing != null) decor.removeView(existing);
                return;
            }
            int alpha = Math.round((level / 100f) * 255f);
            boolean warm = TinderSettings.isDimmerWarm();
            int scrimColor = warm
                    ? Color.argb(alpha, 34, 18, 4)
                    : Color.argb(alpha, 0, 0, 0);
            if (existing == null) {
                View overlay = new View(ctx);
                overlay.setTag(DIMMER_TAG);
                overlay.setClickable(false);
                overlay.setFocusable(false);
                overlay.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                overlay.setElevation(dp(ctx, 64));
                overlay.setBackgroundColor(scrimColor);
                decor.addView(overlay, new ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            } else {
                existing.setBackgroundColor(scrimColor);
                existing.bringToFront();
            }
            TinderHooks.recordHit(TinderPatchFeature.SCREEN_COMFORT_DIMMER.featureId);
        } catch (Throwable ignored) {
        }
    }

    // ---- Draggable Obsidian-Flame Floating X0R Quick-Access Pill (In-Window, Zero Overlay Permission) ----

    public static void syncFloatingPill(Activity activity) {
        if (activity == null) return;
        String clsName = activity.getClass().getName();
        if (!MAIN_ACTIVITY_NAME.equals(clsName) && !AUTH_START_ACTIVITY_NAME.equals(clsName)) return;
        Window w = activity.getWindow();
        if (w == null) return;
        ViewGroup decor = (ViewGroup) w.getDecorView();
        if (decor == null) return;

        View existing = decor.findViewWithTag(PILL_TAG);
        if (!TinderSettings.isFeatureActive(TinderPatchFeature.FLOATING_SETTINGS_PILL)) {
            if (existing != null) decor.removeView(existing);
            return;
        }
        if (existing != null) {
            float sx = TinderSettings.getPillX(Float.NaN);
            float sy = TinderSettings.getPillY(Float.NaN);
            existing.setTranslationX(Float.isNaN(sx) ? 0f : sx);
            existing.setTranslationY(Float.isNaN(sy) ? 0f : sy);
            existing.bringToFront();
            return;
        }
        try {
            TextView pill = new TextView(activity);
            pill.setTag(PILL_TAG);
            pill.setText("X0R");
            pill.setTextColor(Color.WHITE);
            pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            pill.setTypeface(Typeface.DEFAULT_BOLD);
            pill.setGravity(Gravity.CENTER);
            pill.setMinWidth(dp(activity, 48));
            pill.setMinHeight(dp(activity, 48));
            pill.setClickable(true);
            pill.setFocusable(true);
            pill.setContentDescription(TinderI18n.t("Open Tinder X0R Settings", "Mở cài đặt Tinder X0R"));
            AuroraComponents.setButtonRole(pill);
            pill.setElevation(dp(activity, 24));
            int hPad = dp(activity, 12);
            int vPad = dp(activity, 8);
            pill.setPadding(hPad, vPad, hPad, vPad);

            GradientDrawable bg = new GradientDrawable(
                    GradientDrawable.Orientation.TL_BR,
                    new int[]{Color.parseColor("#E6C2185B"), Color.parseColor("#E69E1448")});
            bg.setCornerRadius(dp(activity, 24));
            bg.setStroke(dp(activity, 1), Color.parseColor("#99FFD700"));
            pill.setBackground(bg);

            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.gravity = Gravity.TOP | Gravity.END;
            lp.topMargin = dp(activity, 88);
            lp.setMarginEnd(dp(activity, 12));

            float savedX = TinderSettings.getPillX(Float.NaN);
            float savedY = TinderSettings.getPillY(Float.NaN);
            if (!Float.isNaN(savedX) && !Float.isNaN(savedY)) {
                pill.setTranslationX(savedX);
                pill.setTranslationY(savedY);
            }

            pill.setOnClickListener(v -> TinderRuntime.openSettingsHub(activity));

            final float[] downRaw = new float[2];
            final float[] startTrans = new float[2];
            final boolean[] dragged = new boolean[1];
            final int slop = dp(activity, 8);

            pill.setOnTouchListener((v, ev) -> {
                switch (ev.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        downRaw[0] = ev.getRawX();
                        downRaw[1] = ev.getRawY();
                        startTrans[0] = v.getTranslationX();
                        startTrans[1] = v.getTranslationY();
                        dragged[0] = false;
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        float dx = ev.getRawX() - downRaw[0];
                        float dy = ev.getRawY() - downRaw[1];
                        if (Math.abs(dx) > slop || Math.abs(dy) > slop) {
                            dragged[0] = true;
                        }
                        if (dragged[0]) {
                            float nextX = startTrans[0] + dx;
                            float nextY = startTrans[1] + dy;
                            int dw = decor.getWidth();
                            int dh = decor.getHeight();
                            if (dw > 0 && dh > 0) {
                                boolean rtl = decor.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
                                float spanX = Math.max(0f, dw - v.getWidth() - dp(activity, 24));
                                float minX = rtl ? -dp(activity, 8) : -spanX;
                                float maxX = rtl ? spanX : dp(activity, 8);
                                float minY = -dp(activity, 64);
                                float maxY = dh - v.getHeight() - dp(activity, 128);
                                nextX = Math.max(minX, Math.min(maxX, nextX));
                                nextY = Math.max(minY, Math.min(maxY, nextY));
                            }
                            v.setTranslationX(nextX);
                            v.setTranslationY(nextY);
                        }
                        return true;
                    case MotionEvent.ACTION_UP:
                        if (dragged[0]) {
                            TinderSettings.savePillPosition(v.getTranslationX(), v.getTranslationY());
                        } else {
                            v.performClick();
                        }
                        return true;
                    default:
                        return false;
                }
            });

            decor.addView(pill, lp);
            TinderHooks.recordHit(TinderPatchFeature.FLOATING_SETTINGS_PILL.featureId);
        } catch (Throwable e) {
            TinderLogger.warn("Failed to attach Floating X0R pill", e);
        }
    }

    // ---- Wave P: Thermal/Battery Governor, Login Compatibility Helper, Session Break Timer & Bio Copy ----

    public static boolean isThermallyOrBatteryConstrained(Context ctx) {
        if (ctx == null) return false;
        if (Build.VERSION.SDK_INT >= 29 && Api29ThermalHelper.isModerateOrHigher(ctx)) {
            return true;
        }
        try {
            Intent bat = ctx.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
            if (bat != null) {
                int level = bat.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
                int scale = bat.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
                int status = bat.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
                boolean charging = status == BatteryManager.BATTERY_STATUS_CHARGING
                        || status == BatteryManager.BATTERY_STATUS_FULL;
                if (!charging && level >= 0 && scale > 0) {
                    int pct = Math.round((level * 100f) / scale);
                    if (pct <= 15) return true;
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    private static final class Api29ThermalHelper {
        static boolean isModerateOrHigher(Context ctx) {
            try {
                PowerManager pm = (PowerManager) ctx.getSystemService(Context.POWER_SERVICE);
                return pm != null && pm.getCurrentThermalStatus() >= PowerManager.THERMAL_STATUS_MODERATE;
            } catch (Throwable ignored) {
                return false;
            }
        }
    }

    public static boolean shouldTriggerSessionBreak(long elapsedMs, int thresholdMinutes) {
        int clampedMin = Math.max(10, Math.min(120, thresholdMinutes));
        return elapsedMs >= clampedMin * 60_000L;
    }

    public static void onMainActivityResumed(Activity activity) {
        if (activity == null || !MAIN_ACTIVITY_NAME.equals(activity.getClass().getName())) return;
        long now = SystemClock.elapsedRealtime();
        if (mainSessionStartMs == 0L) {
            mainSessionStartMs = now;
            sessionBreakNotified = false;
            return;
        }
        if (!sessionBreakNotified && TinderSettings.isFeatureActive(TinderPatchFeature.SWIPE_SESSION_BREAK_TIMER)) {
            int mins = TinderSettings.getSessionTimerMinutes();
            if (shouldTriggerSessionBreak(now - mainSessionStartMs, mins)) {
                sessionBreakNotified = true;
                TinderHooks.recordHit(TinderPatchFeature.SWIPE_SESSION_BREAK_TIMER.featureId);
                Toast.makeText(activity,
                        TinderI18n.t(
                                "You have been browsing for " + mins + " min — take a short eye break!",
                                "Bạn đã lướt Tinder " + mins + " phút — nghỉ mắt một chút nhé!"),
                        Toast.LENGTH_LONG).show();
            }
        }
    }

    public static void syncAuthLoginHelperPill(Activity activity) {
        if (activity == null || !AUTH_START_ACTIVITY_NAME.equals(activity.getClass().getName())) return;
        Window w = activity.getWindow();
        if (w == null) return;
        ViewGroup decor = (ViewGroup) w.getDecorView();
        if (decor == null) return;

        View existing = decor.findViewWithTag(AUTH_HELPER_TAG);
        boolean want = !authHelperDismissed
                && TinderSettings.isFeatureActive(TinderPatchFeature.LOGIN_COMPATIBILITY_HELPER);
        if (!want) {
            if (existing != null) decor.removeView(existing);
            return;
        }
        if (existing != null) {
            existing.bringToFront();
            return;
        }
        try {
            TextView badge = new TextView(activity);
            badge.setTag(AUTH_HELPER_TAG);
            badge.setText(TinderI18n.t("Login Guide · Phone / Email OTP", "Hướng dẫn đăng nhập · SĐT / Email"));
            badge.setTextColor(Color.WHITE);
            badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            badge.setTypeface(Typeface.DEFAULT_BOLD);
            badge.setGravity(Gravity.CENTER);
            badge.setMinHeight(dp(activity, 48));
            badge.setClickable(true);
            badge.setFocusable(true);
            AuroraComponents.setButtonRole(badge);
            badge.setElevation(dp(activity, 20));
            badge.setPadding(dp(activity, 16), dp(activity, 10), dp(activity, 16), dp(activity, 10));

            GradientDrawable bg = new GradientDrawable();
            bg.setColor(Color.parseColor("#E6161822"));
            bg.setCornerRadius(dp(activity, 24));
            bg.setStroke(dp(activity, 1), Color.parseColor("#CCFE3C72"));
            badge.setBackground(bg);

            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
            lp.bottomMargin = dp(activity, 56);

            badge.setOnClickListener(v -> openLoginCompatibilityDialog(activity));
            badge.setOnLongClickListener(v -> {
                authHelperDismissed = true;
                decor.removeView(badge);
                return true;
            });
            decor.addView(badge, lp);
            TinderHooks.recordHit(TinderPatchFeature.LOGIN_COMPATIBILITY_HELPER.featureId);
        } catch (Throwable e) {
            TinderLogger.warn("Failed to attach Auth Login Helper pill", e);
        }
    }

    public static void openLoginCompatibilityDialog(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        String pkg = activity.getPackageName();
        boolean isClone = !"com.tinder".equals(pkg);
        boolean sigSpoof = TinderSettings.isFeatureActive(TinderPatchFeature.SPOOF_SIGNATURE);
        boolean webFix = TinderSettings.isFeatureActive(TinderPatchFeature.FIX_WEBVIEW_PRECONNECT);
        boolean gmsCore = TinderSignature.isGmscoreBundled();
        String msg = TinderI18n.t(
                "Sign-in status on non-root patched Tinder:\n"
                        + "• Option 1 (Google Sign-In): Patch with 'GmsCore support (Google Login & Push)' and install MicroG-RE / ReVanced GmsCore (" + TinderSignature.getGmscoreVendor() + ".android.gms).\n"
                        + "• Option 2 (No MicroG needed): Sign in with Phone Number (SMS OTP) or Account Recovery Email — works on both stock and clone builds and accesses Google-linked accounts using the same verified phone.\n\n"
                        + "Live Diagnostics:\n"
                        + "• Package: " + pkg + (isClone ? " (Side-by-side Clone)" : " (Standard)") + "\n"
                        + "• GmsCore / MicroG-RE Routing: " + (gmsCore ? "BUNDLED (" + TinderSignature.getGmscoreVendor() + ")" : "NOT BUNDLED (opt-in patch)") + "\n"
                        + "• Own-package FCM Signature Spoof: " + (sigSpoof ? "ACTIVE" : "OFF") + "\n"
                        + "• WebView Preconnect Crash Fix: " + (webFix ? "ACTIVE" : "OFF"),
                "Trạng thái đăng nhập trên Tinder vá không root:\n"
                        + "• Cách 1 (Đăng nhập Google): Chọn vá kèm 'Hỗ trợ GmsCore / MicroG-RE' và cài MicroG-RE / ReVanced GmsCore (" + TinderSignature.getGmscoreVendor() + ".android.gms).\n"
                        + "• Cách 2 (Không cần MicroG): Đăng nhập bằng Số điện thoại (SMS OTP) hoặc Email khôi phục — hoạt động ngay trên bản gốc/nhân bản (vẫn vào được tài khoản Google nếu chung SĐT).\n\n"
                        + "Chẩn đoán trực tiếp:\n"
                        + "• Gói ứng dụng: " + pkg + (isClone ? " (Bản cài song song)" : " (Tiêu chuẩn)") + "\n"
                        + "• Định tuyến GmsCore / MicroG-RE: " + (gmsCore ? "ĐÃ TÍCH HỢP (" + TinderSignature.getGmscoreVendor() + ")" : "CHƯA CHỌN KHI VÁ (opt-in)") + "\n"
                        + "• Chữ ký FCM nội bộ: " + (sigSpoof ? "ĐANG BẬT" : "ĐANG TẮT") + "\n"
                        + "• Vá lỗi văng WebView Preconnect: " + (webFix ? "ĐANG BẬT" : "ĐANG TẮT"));
        try {
            AlertDialog d = new AlertDialog.Builder(activity)
                    .setTitle(TinderI18n.t("Tinder Login Compatibility Guide", "Hướng dẫn tương thích đăng nhập"))
                    .setMessage(msg)
                    .setNeutralButton(TinderI18n.t("Open Tinder X0R", "Mở Tinder X0R"),
                            (dlg, w) -> TinderRuntime.openSettingsHub(activity))
                    .setPositiveButton(TinderI18n.t("Got it", "Đã hiểu"), null)
                    .create();
            TinderAppLock.secureDialog(d);
            TinderAppLock.trackOwnedDialog(d);
            if (d.getWindow() != null) {
                AuroraI18n.applyLayoutDirection(d.getWindow().getDecorView(),
                        AuroraI18n.resolveEffective(TinderSettings.getLanguage()));
            }
            d.show();
            TinderHooks.recordHit(TinderPatchFeature.LOGIN_COMPATIBILITY_HELPER.featureId);
        } catch (Throwable e) {
            TinderLogger.warn("Failed to open Login Compatibility Guide", e);
        }
    }

    public static String extractVisibleProfileBio(Activity hostActivity) {
        if (hostActivity == null || hostActivity.getWindow() == null) return "";
        View decor = hostActivity.getWindow().getDecorView();
        if (decor == null) return "";
        java.util.LinkedHashSet<String> lines = new java.util.LinkedHashSet<>();
        int[] budget = new int[]{360};
        collectVisibleTexts(decor, 0, budget, lines);
        StringBuilder sb = new StringBuilder();
        for (String line : lines) {
            if (sb.length() > 0) sb.append('\n');
            sb.append(line);
            if (sb.length() >= 1500) break;
        }
        return sb.toString().trim();
    }

    private static void collectVisibleTexts(View v, int depth, int[] budget, java.util.Set<String> out) {
        if (v == null || depth > 16 || budget[0]-- <= 0 || v.getVisibility() != View.VISIBLE) return;
        Object tag = v.getTag();
        if (PILL_TAG.equals(tag) || AUTH_HELPER_TAG.equals(tag) || DIMMER_TAG.equals(tag)) return;
        if (v instanceof TextView && !(v instanceof android.widget.Button)) {
            CharSequence cs = ((TextView) v).getText();
            if (cs != null) {
                String s = cs.toString().trim();
                if (s.length() >= 12 && s.length() <= 600 && !"X0R".equals(s)) {
                    out.add(s);
                }
            }
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                collectVisibleTexts(vg.getChildAt(i), depth + 1, budget, out);
            }
        }
    }

    public static boolean copyVisibleProfileBio(Activity fallbackHost) {
        Activity target = TinderRuntime.getTopHostActivity();
        if (target == null) target = fallbackHost;
        String bio = extractVisibleProfileBio(target);
        if (bio.isEmpty()) return false;
        boolean ok = TinderRuntime.copySensitiveToClipboard(target, "Tinder Profile Bio", bio);
        if (ok) {
            TinderHooks.recordHit(TinderPatchFeature.PROFILE_BIO_COPY_SHORTCUT.featureId);
        }
        return ok;
    }

    // ---- Double-Back Exit (Root Back-Stack Safe — Never Hijacks Child Fragments or Dispatchers!) ----

    public static boolean shouldInterceptMainBackPress(Activity activity) {
        if (activity == null || !TinderSettings.isFeatureActive(TinderPatchFeature.DOUBLE_BACK_EXIT)) {
            return false;
        }
        if (!isAtRootBackStack(activity)) {
            return false;
        }
        long now = System.currentTimeMillis();
        if (now - lastBackPressMs <= 2000L) {
            lastBackPressMs = 0L;
            return false;
        }
        lastBackPressMs = now;
        TinderHooks.recordHit(TinderPatchFeature.DOUBLE_BACK_EXIT.featureId);
        Toast.makeText(activity,
                TinderI18n.t("Press Back again to exit Tinder", "Bấm Back lần nữa để thoát Tinder"),
                Toast.LENGTH_SHORT).show();
        return true;
    }

    /**
     * Ensures Double-Back to Exit only intercepts when MainActivity is genuinely at its root destination:
     * zero Fragment back-stack entries and no enabled AndroidX OnBackPressedDispatcher callbacks.
     */
    private static boolean isAtRootBackStack(Activity activity) {
        try {
            Method getFm = activity.getClass().getMethod("getSupportFragmentManager");
            Object fm = getFm.invoke(activity);
            if (fm != null) {
                Method getCount = fm.getClass().getMethod("getBackStackEntryCount");
                Object c = getCount.invoke(fm);
                if (c instanceof Integer && (Integer) c > 0) {
                    return false;
                }
            }
        } catch (Throwable ignored) {
        }
        try {
            Method getDisp = activity.getClass().getMethod("getOnBackPressedDispatcher");
            Object disp = getDisp.invoke(activity);
            if (disp != null) {
                Method hasEnabled = disp.getClass().getMethod("hasEnabledCallbacks");
                Object en = hasEnabled.invoke(disp);
                if (en instanceof Boolean && (Boolean) en) {
                    return false;
                }
            }
        } catch (Throwable ignored) {
        }
        return true;
    }

    // ---- Native Tinder UI Injection & Plan-Banner Hiding (Zero Hardcoded Hex Resource IDs!) ----

    /**
     * Injects a clean 'Tinder X0R' row into LegalSettingsFragment (res/layout/legal_settings_fragment).
     * Posts onto the view queue so index-0 injection runs cleanly after onViewCreated binds views.
     */
    public static void injectLegalSettingsRow(View fragmentRoot) {
        if (fragmentRoot == null) return;
        fragmentRoot.post(() -> injectLegalSettingsRowNow(fragmentRoot));
    }

    private static void injectLegalSettingsRowNow(View fragmentRoot) {
        if (fragmentRoot == null) return;
        Context ctx = fragmentRoot.getContext();
        if (ctx == null) return;
        try {
            if (fragmentRoot.findViewWithTag(LEGAL_ROW_TAG) != null) return;
            int containerId = ctx.getResources().getIdentifier("linearLayoutLegal", "id", ctx.getPackageName());
            View container = containerId != 0 ? fragmentRoot.findViewById(containerId) : fragmentRoot;
            if (!(container instanceof ViewGroup)) return;
            ViewGroup parent = (ViewGroup) container;

            LinearLayout row = new LinearLayout(ctx);
            row.setTag(LEGAL_ROW_TAG);
            row.setOrientation(LinearLayout.VERTICAL);
            int hPad = dp(ctx, 16);
            int vPad = dp(ctx, 14);
            row.setPadding(hPad, vPad, hPad, vPad);
            row.setClickable(true);
            row.setFocusable(true);

            GradientDrawable cardBg = new GradientDrawable();
            cardBg.setColor(Color.parseColor("#1A1A22"));
            cardBg.setCornerRadius(dp(ctx, 12));
            cardBg.setStroke(dp(ctx, 1), Color.parseColor("#66FE3C72"));
            row.setBackground(cardBg);

            TextView title = new TextView(ctx);
            title.setText("Tinder X0R · " + TinderI18n.t("Control Hub", "Trung tâm điều khiển"));
            title.setTextColor(Color.parseColor("#FE3C72"));
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            title.setTypeface(Typeface.DEFAULT_BOLD);
            row.addView(title);

            TextView sub = new TextView(ctx);
            sub.setText(TinderI18n.t(
                    "Configure swipe tools, ad blockers, privacy & OLED display",
                    "Tùy chỉnh Rewind, chặn QC, bảo mật & giao diện OLED"));
            sub.setTextColor(Color.parseColor("#B0B0BC"));
            sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            sub.setPadding(0, dp(ctx, 3), 0, 0);
            row.addView(sub);

            row.setOnClickListener(v -> TinderRuntime.openSettingsHub(ctx));

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMargins(dp(ctx, 12), dp(ctx, 8), dp(ctx, 12), dp(ctx, 8));
            parent.addView(row, 0, lp);
        } catch (Throwable e) {
            TinderLogger.warn("injectLegalSettingsRow failed", e);
        }
    }

    /**
     * Hides Gold/Platinum/Plus promo cards inside RevenueSettingsPurchaseView while keeping Super Likes & Boosts intact.
     */
    public static void hideSettingsTierCards(View revenueView) {
        if (revenueView == null || !TinderHooks.isPlanBannerRemovalActive()) return;
        revenueView.post(() -> hideSettingsTierCardsNow(revenueView));
    }

    private static void hideSettingsTierCardsNow(View revenueView) {
        if (revenueView == null || !TinderHooks.isPlanBannerRemovalActive()) return;
        Context ctx = revenueView.getContext();
        if (ctx == null) return;
        String pkg = ctx.getPackageName();
        String[] promoIds = {"get_tinder_gold", "get_tinder_platinum", "get_tinder_plus"};
        boolean anyHidden = false;
        for (String name : promoIds) {
            try {
                int id = ctx.getResources().getIdentifier(name, "id", pkg);
                if (id != 0) {
                    View card = revenueView.findViewById(id);
                    if (card != null && card.getVisibility() != View.GONE) {
                        card.setVisibility(View.GONE);
                        anyHidden = true;
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        if (anyHidden) {
            TinderHooks.recordPlanBannerBlocked();
        }
    }

    /**
     * Hides compose_preferences_banner inside PremiumDiscoveryPreferencesFragment.
     */
    public static void hideDiscoveryPrefsBanner(Object fragment) {
        if (fragment == null || !TinderHooks.isPlanBannerRemovalActive()) return;
        MAIN.post(() -> hideDiscoveryPrefsBannerNow(fragment));
    }

    private static void hideDiscoveryPrefsBannerNow(Object fragment) {
        if (fragment == null || !TinderHooks.isPlanBannerRemovalActive()) return;
        try {
            Method getView = fragment.getClass().getMethod("getView");
            Object vObj = getView.invoke(fragment);
            if (!(vObj instanceof View)) return;
            View root = (View) vObj;
            Context ctx = root.getContext();
            if (ctx == null) return;
            int id = ctx.getResources().getIdentifier("compose_preferences_banner", "id", ctx.getPackageName());
            if (id != 0) {
                View banner = root.findViewById(id);
                if (banner != null && banner.getVisibility() != View.GONE) {
                    banner.setVisibility(View.GONE);
                    TinderHooks.recordPlanBannerBlocked();
                }
            }
        } catch (Throwable ignored) {
        }
    }

    // ---- Symlink-Safe NIO Cache Cleaner with Canonical Root Containment (Preserves login & SharedPreferences!) ----

    public static long[] clearAppCachesSafely(Context ctx) {
        long freedBytes = 0L;
        long removedFiles = 0L;
        if (ctx == null) return new long[]{0L, 0L};
        File[] roots = new File[]{ctx.getCacheDir(), ctx.getCodeCacheDir(), ctx.getExternalCacheDir()};
        for (File root : roots) {
            if (root == null) continue;
            try {
                Path rootPath = root.toPath();
                if (!Files.exists(rootPath, LinkOption.NOFOLLOW_LINKS) || Files.isSymbolicLink(rootPath)) continue;
                Path canonicalRoot = rootPath.toRealPath();
                long[] res = deleteChildrenNoFollow(canonicalRoot, canonicalRoot, 0);
                freedBytes += res[0];
                removedFiles += res[1];
            } catch (Throwable ignored) {
            }
        }
        return new long[]{freedBytes, removedFiles};
    }

    private static long[] deleteChildrenNoFollow(Path canonicalRoot, Path dir, int depth) {
        long bytes = 0L;
        long count = 0L;
        if (dir == null || depth > 8) return new long[]{0L, 0L};
        try {
            if (Files.isSymbolicLink(dir) || !dir.toRealPath().startsWith(canonicalRoot)) {
                return new long[]{0L, 0L};
            }
            try (DirectoryStream<Path> stream = Files.newDirectoryStream(dir)) {
                for (Path child : stream) {
                    try {
                        BasicFileAttributes attrs = Files.readAttributes(
                                child, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
                        if (attrs.isSymbolicLink()) continue;
                        if (!child.toRealPath(LinkOption.NOFOLLOW_LINKS).startsWith(canonicalRoot)) continue;
                        if (attrs.isDirectory()) {
                            long[] sub = deleteChildrenNoFollow(canonicalRoot, child, depth + 1);
                            bytes += sub[0];
                            count += sub[1];
                            Files.deleteIfExists(child);
                        } else if (attrs.isRegularFile()) {
                            long len = attrs.size();
                            if (Files.deleteIfExists(child)) {
                                bytes += len;
                                count++;
                            }
                        }
                    } catch (Throwable ignored) {
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return new long[]{bytes, count};
    }

    private static int dp(Context ctx, int dp) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, dp, ctx.getResources().getDisplayMetrics()));
    }
}
