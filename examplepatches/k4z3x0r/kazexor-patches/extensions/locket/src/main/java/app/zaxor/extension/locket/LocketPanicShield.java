/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketPanicShield.java
// Java / Android API 26+ / Instant Panic Privacy Curtain, Decoy Calculator & Foreground Rapid Double-Shake Trigger

package app.zaxor.extension.locket;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * 100% Non-Root Panic Privacy Shield &amp; Foreground Rapid-Shake Lock.
 *
 * <p>Attaches an instant full-window privacy veil (Obsidian Frosted Lock, interactive Decoy
 * Calculator, or Minimalist Dark Lock) on top of Locket's {@code DecorView} with
 * {@code FLAG_SECURE} enabled so shoulder-surfers see zero photos or chats. Accelerometer
 * monitoring is strictly foreground-only ({@code onResume -> onPause}, 0% background battery drain)
 * and requires a deliberate double-shake peak inside a 900 ms window to avoid false triggers.
 */
@SuppressWarnings("unused")
public final class LocketPanicShield {

    public static final String STYLE_FROSTED_BLACK = "frosted_black";
    public static final String STYLE_DECOY_CALCULATOR = "decoy_calculator";
    public static final String STYLE_MINIMAL_LOCK = "minimal_lock";

    public static final String SENS_LIGHT = "light";
    public static final String SENS_MEDIUM = "medium";
    public static final String SENS_STRONG = "strong";

    public static final long MIN_DOUBLE_SHAKE_GAP_MS = 180L;
    public static final long MAX_DOUBLE_SHAKE_WINDOW_MS = 900L;
    private static final long TRIGGER_COOLDOWN_MS = 1800L;
    private static final int SHIELD_VIEW_ID = 0x4C505043; // "LPPC"

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final Object LOCK = new Object();

    private static SensorManager sensorManager;
    private static SensorEventListener activeListener;
    private static WeakReference<Activity> resumedActivityRef = new WeakReference<>(null);
    private static WeakReference<Activity> shieldedActivityRef = new WeakReference<>(null);
    private static WeakReference<View> shieldViewRef = new WeakReference<>(null);
    private static final java.util.Map<Activity, Object> BACK_INVOKED_CALLBACKS =
            java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());

    private static volatile boolean shieldActive;
    private static volatile boolean addedFlagSecure;
    private static volatile long firstPeakMs;
    private static volatile long lastTriggerMs;

    private LocketPanicShield() {
    }

    public static boolean isFeatureActive() {
        return LocketPatchesSettings.isApplied(LocketPatchFeature.PANIC_PRIVACY_SHIELD)
                && LocketPatchesSettings.isEnabled(LocketPatchFeature.PANIC_PRIVACY_SHIELD);
    }

    public static boolean isShieldActive() {
        return shieldActive;
    }

    public static String normalizeStyle(String raw) {
        if (raw == null) {
            return STYLE_FROSTED_BLACK;
        }
        String norm = raw.trim().toLowerCase(Locale.US);
        if (STYLE_DECOY_CALCULATOR.equals(norm)
                || STYLE_MINIMAL_LOCK.equals(norm)
                || STYLE_FROSTED_BLACK.equals(norm)) {
            return norm;
        }
        return STYLE_FROSTED_BLACK;
    }

    /** Pure-JVM sensitivity threshold in G-force units. */
    public static float resolveThresholdG(String sensitivity) {
        if (SENS_LIGHT.equals(sensitivity)) {
            return 2.20f;
        }
        if (SENS_STRONG.equals(sensitivity)) {
            return 3.35f;
        }
        return 2.75f;
    }

    /**
     * Pure-JVM double-shake evaluation helper: returns {@code true} only when the current sample
     * exceeds {@code thresholdG} AND follows a prior peak by [{@link #MIN_DOUBLE_SHAKE_GAP_MS},
     * {@code maxWindowMs}].
     */
    public static boolean shouldTriggerDoubleShake(
            float ax,
            float ay,
            float az,
            long nowMs,
            long priorPeakMs,
            float thresholdG,
            long maxWindowMs
    ) {
        double gForce = Math.sqrt((double) ax * ax + (double) ay * ay + (double) az * az)
                / SensorManager.GRAVITY_EARTH;
        if (gForce < thresholdG) {
            return false;
        }
        if (priorPeakMs <= 0L) {
            return false;
        }
        long gap = nowMs - priorPeakMs;
        return gap >= MIN_DOUBLE_SHAKE_GAP_MS && gap <= maxWindowMs;
    }

    public static boolean isPeakSample(float ax, float ay, float az, float thresholdG) {
        double gForce = Math.sqrt((double) ax * ax + (double) ay * ay + (double) az * az)
                / SensorManager.GRAVITY_EARTH;
        return gForce >= thresholdG;
    }

    public static void onActivityResumed(Activity activity) {
        if (activity == null) {
            return;
        }
        resumedActivityRef = new WeakReference<>(activity);
        syncSensorRegistration(activity);
    }

    public static void onActivityPaused() {
        resumedActivityRef = new WeakReference<>(null);
        unregisterSensor();
    }

    public static void onActivityDestroyed(Activity activity) {
        unregisterPredictiveBackGuard(activity);
        unregisterSensor();
        Activity shielded = shieldedActivityRef.get();
        if (shielded != null && shielded == activity) {
            dismissPanicShield(activity);
        }
    }

    public static void refreshRegistration() {
        Activity act = resumedActivityRef.get();
        if (act != null && !act.isFinishing() && !act.isDestroyed()) {
            syncSensorRegistration(act);
        } else {
            unregisterSensor();
        }
    }

    private static void syncSensorRegistration(Activity activity) {
        boolean shouldListen = isFeatureActive()
                && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.PANIC_SHAKE_TRIGGER);
        if (!shouldListen) {
            unregisterSensor();
            return;
        }
        synchronized (LOCK) {
            if (activeListener != null) {
                return;
            }
            try {
                SensorManager sm = (SensorManager) activity.getSystemService(Context.SENSOR_SERVICE);
                Sensor accel = sm != null ? sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) : null;
                if (accel == null) {
                    return;
                }
                SensorEventListener listener = new SensorEventListener() {
                    @Override
                    public void onSensorChanged(SensorEvent event) {
                        if (event == null || event.values == null || event.values.length < 3) {
                            return;
                        }
                        if (!isFeatureActive() || shieldActive) {
                            return;
                        }
                        String sens = LocketPatchesSettings.getOptionString(LocketPatchOption.SHAKE_SENSITIVITY);
                        float thresh = resolveThresholdG(sens);
                        float ax = event.values[0];
                        float ay = event.values[1];
                        float az = event.values[2];
                        if (!isPeakSample(ax, ay, az, thresh)) {
                            return;
                        }
                        long now = SystemClock.elapsedRealtime();
                        if (now - lastTriggerMs < TRIGGER_COOLDOWN_MS) {
                            return;
                        }
                        if (shouldTriggerDoubleShake(ax, ay, az, now, firstPeakMs, thresh, MAX_DOUBLE_SHAKE_WINDOW_MS)) {
                            firstPeakMs = 0L;
                            lastTriggerMs = now;
                            Activity host = resumedActivityRef.get();
                            if (host != null && !host.isFinishing() && !host.isDestroyed()) {
                                LocketPatchesLogger.info("PanicShield", "Double-shake detected -> engaging Panic Shield");
                                triggerPanicShield(host);
                            }
                        } else if (firstPeakMs == 0L || (now - firstPeakMs) > MAX_DOUBLE_SHAKE_WINDOW_MS) {
                            firstPeakMs = now;
                        }
                    }

                    @Override
                    public void onAccuracyChanged(Sensor sensor, int accuracy) {
                    }
                };
                sm.registerListener(listener, accel, SensorManager.SENSOR_DELAY_UI);
                sensorManager = sm;
                activeListener = listener;
                LocketPatchesLogger.debug("PanicShield", "Foreground double-shake Panic Shield listener active");
            } catch (Throwable t) {
                LocketPatchesLogger.warn("PanicShield", "Accelerometer registration skipped: " + t.getMessage());
            }
        }
    }

    private static void unregisterSensor() {
        synchronized (LOCK) {
            if (sensorManager != null && activeListener != null) {
                try {
                    sensorManager.unregisterListener(activeListener);
                } catch (Throwable ignored) {
                }
            }
            activeListener = null;
            sensorManager = null;
            firstPeakMs = 0L;
        }
    }

    /** Engages the full-screen Panic Privacy curtain immediately on the UI thread. */
    public static void triggerPanicShield(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        String style = normalizeStyle(
                LocketPatchesSettings.getOptionString(LocketPatchOption.PANIC_SHIELD_STYLE));
        triggerPanicShieldWithStyle(activity, style);
    }

    public static void triggerPanicShieldWithStyle(Activity activity, String style) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        String normStyle = normalizeStyle(style);
        MAIN_HANDLER.post(() -> showShieldOnUi(activity, normStyle));
    }

    /** Dismisses the Panic Privacy curtain cleanly and restores window flags. */
    public static void dismissPanicShield(Activity activity) {
        MAIN_HANDLER.post(() -> removeShieldOnUi(activity != null ? activity : shieldedActivityRef.get()));
    }

    private static void showShieldOnUi(Activity activity, String style) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        Window window = activity.getWindow();
        if (window == null) {
            return;
        }
        View decor = window.getDecorView();
        if (!(decor instanceof ViewGroup)) {
            return;
        }
        ViewGroup root = (ViewGroup) decor;

        // Dismiss any open Settings or Studio dialogs so nothing floats above the Panic Shield.
        LocketPatchesEntry.dismissIfShowing();

        // Remove any prior instance first.
        View existing = root.findViewById(SHIELD_VIEW_ID);
        if (existing != null && existing.getParent() instanceof ViewGroup) {
            ((ViewGroup) existing.getParent()).removeView(existing);
        }

        // Enforce FLAG_SECURE while panic veil is engaged.
        if ((window.getAttributes().flags & WindowManager.LayoutParams.FLAG_SECURE) == 0) {
            window.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
            addedFlagSecure = true;
        }

        View shieldView = STYLE_DECOY_CALCULATOR.equals(style)
                ? buildDecoyCalculatorView(activity)
                : buildPrivacyVeilView(activity, STYLE_MINIMAL_LOCK.equals(style));
        shieldView.setId(SHIELD_VIEW_ID);
        shieldView.setClickable(true);
        shieldView.setFocusable(true);
        shieldView.setFocusableInTouchMode(true);
        shieldView.setOnKeyListener((v, keyCode, event) ->
                keyCode == KeyEvent.KEYCODE_BACK);

        root.addView(shieldView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        shieldView.requestFocus();
        registerPredictiveBackGuard(activity);

        shieldedActivityRef = new WeakReference<>(activity);
        shieldViewRef = new WeakReference<>(shieldView);
        shieldActive = true;
        LocketPatchesLogger.info("PanicShield", "Engaged Panic Privacy Shield (style=" + style + ")");
    }

    private static void removeShieldOnUi(Activity activity) {
        shieldActive = false;
        Activity target = activity != null ? activity : shieldedActivityRef.get();
        unregisterPredictiveBackGuard(target);
        View shield = shieldViewRef.get();
        if (shield != null && shield.getParent() instanceof ViewGroup) {
            ((ViewGroup) shield.getParent()).removeView(shield);
        }
        if (activity != null) {
            Window window = activity.getWindow();
            if (window != null) {
                View decor = window.getDecorView();
                if (decor instanceof ViewGroup) {
                    View found = decor.findViewById(SHIELD_VIEW_ID);
                    if (found != null && found.getParent() instanceof ViewGroup) {
                        ((ViewGroup) found.getParent()).removeView(found);
                    }
                }
                if (addedFlagSecure) {
                    addedFlagSecure = false;
                    if (!LocketAppLock.isLocked()) {
                        window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
                        LocketDisplayRefresh.applyRecentsPrivacy(activity);
                    }
                }
            }
        }
        shieldViewRef = new WeakReference<>(null);
        shieldedActivityRef = new WeakReference<>(null);
        LocketPatchesLogger.info("PanicShield", "Dismissed Panic Privacy Shield");
    }

    private static void registerPredictiveBackGuard(Activity activity) {
        if (Build.VERSION.SDK_INT < 33 || activity == null) {
            return;
        }
        if (BACK_INVOKED_CALLBACKS.containsKey(activity)) {
            return;
        }
        try {
            Class<?> cbClass = Class.forName("android.window.OnBackInvokedCallback");
            Object dispatcher = Activity.class.getMethod("getOnBackInvokedDispatcher").invoke(activity);
            if (dispatcher == null) {
                return;
            }
            Object callback = Proxy.newProxyInstance(
                    cbClass.getClassLoader(),
                    new Class<?>[]{cbClass},
                    (proxy, method, args) -> {
                        String name = method.getName();
                        if ("hashCode".equals(name)) return System.identityHashCode(proxy);
                        if ("equals".equals(name)) return args != null && args.length == 1 && proxy == args[0];
                        if ("toString".equals(name)) return "LocketPanicBackGuard";
                        return null;
                    }
            );
            Method reg = dispatcher.getClass().getMethod("registerOnBackInvokedCallback", int.class, cbClass);
            // PRIORITY_OVERLAY (1000000) keeps predictive back from dismissing the veil on API 33-35.
            reg.invoke(dispatcher, 1000000, callback);
            BACK_INVOKED_CALLBACKS.put(activity, callback);
        } catch (Throwable ignored) {
            // Fall back to OnKeyListener on older/custom ROMs.
        }
    }

    private static void unregisterPredictiveBackGuard(Activity activity) {
        if (activity == null || Build.VERSION.SDK_INT < 33) {
            return;
        }
        Object cb = BACK_INVOKED_CALLBACKS.remove(activity);
        if (cb == null) {
            return;
        }
        try {
            Class<?> cbClass = Class.forName("android.window.OnBackInvokedCallback");
            Object dispatcher = Activity.class.getMethod("getOnBackInvokedDispatcher").invoke(activity);
            if (dispatcher != null) {
                Method unreg = dispatcher.getClass().getMethod("unregisterOnBackInvokedCallback", cbClass);
                unreg.invoke(dispatcher, cb);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void requestUnlock(Activity activity) {
        boolean needBio = LocketPatchesSettings.getOptionBoolean(LocketPatchOption.PANIC_REQUIRE_BIOMETRIC);
        if (needBio) {
            LocketAppLock.authenticateUser(
                    activity,
                    LocketI18n.tr("Mở khóa Khiên Ẩn Nhanh", "Unlock Panic Shield"),
                    LocketI18n.tr("Xác thực để quay lại Locket", "Verify identity to return to Locket"),
                    () -> removeShieldOnUi(activity),
                    null
            );
        } else {
            removeShieldOnUi(activity);
        }
    }

    private static View buildPrivacyVeilView(Activity activity, boolean minimal) {
        LocketTheme theme = new LocketTheme(activity);
        int accent = LocketAccentColorEngine.getActiveAccentArgb();

        FrameLayout root = new FrameLayout(activity);
        root.setBackgroundColor(minimal ? 0xFF0A0A0C : 0xFA111115);

        LinearLayout center = new LinearLayout(activity);
        center.setOrientation(LinearLayout.VERTICAL);
        center.setGravity(Gravity.CENTER);
        center.setPadding(theme.dp(32), theme.dp(32), theme.dp(32), theme.dp(32));

        TextView clock = new TextView(activity);
        clock.setText(new SimpleDateFormat("HH:mm", Locale.US).format(new Date()));
        clock.setTextColor(minimal ? 0x99FFFFFF : 0xFFFFFFFF);
        clock.setTextSize(TypedValue.COMPLEX_UNIT_SP, minimal ? 48 : 54);
        clock.setTypeface(Typeface.create("sans-serif-light", Typeface.NORMAL));
        clock.setGravity(Gravity.CENTER);
        center.addView(clock);

        if (!minimal) {
            TextView shieldTitle = new TextView(activity);
            shieldTitle.setText(LocketI18n.tr("🛡️ Chế độ Ẩn Nhanh đang bật", "🛡️ Panic Privacy Shield Active"));
            shieldTitle.setTextColor(accent);
            shieldTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            shieldTitle.setTypeface(Typeface.DEFAULT_BOLD);
            shieldTitle.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            tlp.topMargin = theme.dp(14);
            center.addView(shieldTitle, tlp);

            TextView hint = new TextView(activity);
            hint.setText(LocketI18n.tr(
                    "Nội dung ảnh & tin nhắn Locket đã được che kín an toàn.",
                    "Locket photos & chats are shielded from view."));
            hint.setTextColor(LocketTheme.COLOR_WHITE_60);
            hint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            hint.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            hlp.topMargin = theme.dp(6);
            center.addView(hint, hlp);
        }

        TextView unlockBtn = new TextView(activity);
        unlockBtn.setText(LocketI18n.tr("🔓 Mở khóa Locket", "🔓 Unlock Locket"));
        unlockBtn.setTextColor(Color.BLACK);
        unlockBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        unlockBtn.setTypeface(Typeface.DEFAULT_BOLD);
        unlockBtn.setGravity(Gravity.CENTER);
        unlockBtn.setPadding(theme.dp(26), theme.dp(12), theme.dp(26), theme.dp(12));
        GradientDrawable btnBg = new GradientDrawable();
        btnBg.setColor(accent);
        btnBg.setCornerRadius(theme.dp(24));
        unlockBtn.setBackground(btnBg);
        unlockBtn.setOnClickListener(v -> requestUnlock(activity));
        LinearLayout.LayoutParams ulp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ulp.topMargin = theme.dp(28);
        center.addView(unlockBtn, ulp);

        root.addView(center, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        return root;
    }

    /** Interactive Decoy Calculator veil: behaves like a real calculator; silently unlocks via long-press '=' or triple-tap 'AC'. */
    private static View buildDecoyCalculatorView(Activity activity) {
        LocketTheme theme = new LocketTheme(activity);
        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFF000000);
        final int padH = theme.dp(16);
        final int baseTop = theme.dp(24);
        final int baseBottom = theme.dp(24);
        root.setPadding(padH, baseTop, padH, baseBottom);
        root.setOnApplyWindowInsetsListener((v, insets) -> {
            int top = baseTop;
            int bottom = baseBottom;
            if (Build.VERSION.SDK_INT >= 30) {
                top += insets.getInsets(WindowInsets.Type.systemBars()).top;
                bottom += insets.getInsets(WindowInsets.Type.systemBars()).bottom;
            } else {
                top += insets.getSystemWindowInsetTop();
                bottom += insets.getSystemWindowInsetBottom();
            }
            v.setPadding(padH, top, padH, bottom);
            return insets;
        });

        final StringBuilder expr = new StringBuilder("0");
        final double[] accumulator = {0d};
        final String[] pendingOp = {null};
        final boolean[] resetOnDigit = {false};
        final int[] acTapCount = {0};
        final long[] lastAcTapMs = {0L};

        View spacer = new View(activity);
        root.addView(spacer, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        TextView display = new TextView(activity);
        display.setText("0");
        display.setTextColor(Color.WHITE);
        display.setTextSize(TypedValue.COMPLEX_UNIT_SP, 58);
        display.setTypeface(Typeface.create("sans-serif-light", Typeface.NORMAL));
        display.setGravity(Gravity.END | Gravity.BOTTOM);
        display.setMaxLines(1);
        display.setPadding(theme.dp(12), theme.dp(8), theme.dp(12), theme.dp(22));
        root.addView(display, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        String[][] rows = {
                {"AC", "±", "%", "÷"},
                {"7", "8", "9", "×"},
                {"4", "5", "6", "−"},
                {"1", "2", "3", "+"},
                {"0", ".", "⌫", "="}
        };

        for (String[] row : rows) {
            LinearLayout rowLayout = new LinearLayout(activity);
            rowLayout.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, theme.dp(74));
            rlp.bottomMargin = theme.dp(10);
            for (int c = 0; c < row.length; c++) {
                final String key = row[c];
                TextView btn = new TextView(activity);
                btn.setText(key);
                btn.setGravity(Gravity.CENTER);
                btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 24);
                btn.setTypeface(Typeface.DEFAULT_BOLD);
                boolean isOp = c == 3;
                boolean isTop = "AC".equals(key) || "±".equals(key) || "%".equals(key);
                int bgColor = isOp ? 0xFFFF9F0A : (isTop ? 0xFFA5A5A5 : 0xFF333333);
                btn.setTextColor(isTop ? Color.BLACK : Color.WHITE);
                GradientDrawable bg = new GradientDrawable();
                bg.setColor(bgColor);
                bg.setCornerRadius(theme.dp(37));
                btn.setBackground(bg);

                btn.setOnClickListener(v -> {
                    if ("AC".equals(key)) {
                        long now = SystemClock.uptimeMillis();
                        if (now - lastAcTapMs[0] < 900L) {
                            acTapCount[0]++;
                        } else {
                            acTapCount[0] = 1;
                        }
                        lastAcTapMs[0] = now;
                        expr.setLength(0);
                        expr.append("0");
                        accumulator[0] = 0d;
                        pendingOp[0] = null;
                        resetOnDigit[0] = false;
                        display.setText("0");
                        if (acTapCount[0] >= 3) {
                            acTapCount[0] = 0;
                            requestUnlock(activity);
                        }
                    } else if ("⌫".equals(key)) {
                        if (resetOnDigit[0]) {
                            expr.setLength(0);
                            expr.append("0");
                            resetOnDigit[0] = false;
                        } else if (expr.length() > 1) {
                            expr.setLength(expr.length() - 1);
                            if ("-".contentEquals(expr)) {
                                expr.setLength(0);
                                expr.append("0");
                            }
                        } else {
                            expr.setLength(0);
                            expr.append("0");
                        }
                        display.setText(expr.toString());
                    } else if ("±".equals(key)) {
                        double val = parseDecoyNumber(expr.toString());
                        String formatted = formatDecoyNumber(-val);
                        expr.setLength(0);
                        expr.append(formatted);
                        display.setText(formatted);
                    } else if ("%".equals(key)) {
                        double val = parseDecoyNumber(expr.toString());
                        String formatted = formatDecoyNumber(val / 100.0d);
                        expr.setLength(0);
                        expr.append(formatted);
                        display.setText(formatted);
                    } else if ("+".equals(key) || "−".equals(key) || "×".equals(key) || "÷".equals(key)) {
                        double cur = parseDecoyNumber(expr.toString());
                        if (pendingOp[0] != null && !resetOnDigit[0]) {
                            accumulator[0] = evalDecoyOp(accumulator[0], cur, pendingOp[0]);
                            String formatted = formatDecoyNumber(accumulator[0]);
                            expr.setLength(0);
                            expr.append(formatted);
                            display.setText(formatted);
                        } else {
                            accumulator[0] = cur;
                        }
                        pendingOp[0] = key;
                        resetOnDigit[0] = true;
                    } else if ("=".equals(key)) {
                        if (pendingOp[0] != null) {
                            double cur = parseDecoyNumber(expr.toString());
                            double res = evalDecoyOp(accumulator[0], cur, pendingOp[0]);
                            String formatted = formatDecoyNumber(res);
                            expr.setLength(0);
                            expr.append(formatted);
                            display.setText(formatted);
                            accumulator[0] = res;
                            pendingOp[0] = null;
                            resetOnDigit[0] = true;
                        }
                    } else if (Character.isDigit(key.charAt(0)) || ".".equals(key)) {
                        if (resetOnDigit[0]) {
                            expr.setLength(0);
                            expr.append(".".equals(key) ? "0." : key);
                            resetOnDigit[0] = false;
                            display.setText(expr.toString());
                        } else if (".".equals(key) && expr.indexOf(".") >= 0) {
                            return;
                        } else {
                            if ("0".equals(expr.toString()) && !".".equals(key)) {
                                expr.setLength(0);
                            }
                            if (expr.length() < 12) {
                                expr.append(key);
                                display.setText(expr.toString());
                            }
                        }
                    }
                });
                if ("=".equals(key)) {
                    btn.setOnLongClickListener(v -> {
                        requestUnlock(activity);
                        return true;
                    });
                }
                LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
                blp.leftMargin = theme.dp(5);
                blp.rightMargin = theme.dp(5);
                rowLayout.addView(btn, blp);
            }
            root.addView(rowLayout, rlp);
        }
        return root;
    }

    private static double parseDecoyNumber(String s) {
        try {
            return Double.parseDouble(s);
        } catch (RuntimeException ignored) {
            return 0d;
        }
    }

    private static double evalDecoyOp(double a, double b, String op) {
        if ("+".equals(op)) return a + b;
        if ("−".equals(op)) return a - b;
        if ("×".equals(op)) return a * b;
        if ("÷".equals(op)) return Math.abs(b) < 1e-12d ? 0d : (a / b);
        return b;
    }

    private static String formatDecoyNumber(double v) {
        if (Double.isNaN(v) || Double.isInfinite(v) || Math.abs(v) < 1e-12d) {
            return "0";
        }
        long asLong = Math.round(v);
        if (Math.abs(v - asLong) < 1e-9d) {
            return Long.toString(asLong);
        }
        String s = String.format(Locale.US, "%.6f", v);
        while (s.contains(".") && (s.endsWith("0") || s.endsWith("."))) {
            s = s.substring(0, s.length() - 1);
        }
        return s.isEmpty() ? "0" : s;
    }
}
