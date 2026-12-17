/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/warp1111/src/main/java/app/zaxor/extension/warp1111/Warp1111Runtime.java

package app.zaxor.extension.warp1111;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.Icon;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.Display;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.CompoundButton;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import app.zaxor.aurora.AuroraBackExitGuard;
import app.zaxor.aurora.AuroraExclusiveSettingsEntry;
import app.zaxor.aurora.AuroraI18n;

public final class Warp1111Runtime {

    private static final String SETTINGS_URI = "zaxor-warp1111://settings";
    private static final String SHORTCUT_ID = "zaxor_warp1111_settings";
    private static final String TAG_PILL = "zaxor_wp_floating_pill";
    private static final String TAG_DIMMER = "zaxor_wp_bedtime_dimmer";
    private static final String TAG_PANIC = "zaxor_wp_panic_veil";
    private static final String TAG_NATIVE_ROW = "zaxor_wp_native_settings_row";
    private static final String TAG_DISCONNECT_GUARD = "zaxor_wp_disconnect_guard_wired";

    private static final List<String> DECLUTTER_MARKERS = Arrays.asList(
            "warp+", "upgrade to unlimited", "refer friends", "get warp+ unlimited");

    private static volatile boolean initialized = false;
    private static volatile WeakReference<Activity> currentActivity = new WeakReference<>(null);
    private static volatile long lastBackPressMs = 0L;
    private static volatile boolean allowNextDisconnectBypass = false;
    private static volatile SensorEventListener flipListener;
    private static volatile long faceDownSinceMs = 0L;

    private static final class Api30Display {
        static Display getDisplay(Activity activity) {
            return activity.getDisplay();
        }
    }

    private Warp1111Runtime() {}

    public static void init(Application app) {
        if (app == null || initialized) return;
        initialized = true;
        Warp1111Settings.init(app);
        installShortcut(app);
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
                currentActivity = new WeakReference<>(activity);
                applyPolicies(activity);
            }

            @Override
            public void onActivityStarted(Activity activity) {
                currentActivity = new WeakReference<>(activity);
                Warp1111AppLock.onActivityStarted(activity);
            }

            @Override
            public void onActivityResumed(Activity activity) {
                currentActivity = new WeakReference<>(activity);
                applyPolicies(activity);
                Warp1111AppLock.onActivityResumed(activity);
                registerFlipGuard(activity);
                String cls = activity.getClass().getName();
                if (cls.contains("SettingsActivity") && !cls.contains("Warp1111SettingsActivity")) {
                    attachExclusiveSettingsEntry(activity);
                }
                if (cls.contains("MainActivity")) {
                    AuroraBackExitGuard.sync(activity, Warp1111Hooks::shouldInterceptBackPress, "1.1.1.1 WARP");
                    syncFloatingPill(activity);
                    scheduleDeclutter(activity);
                    scheduleDisconnectGuardAttach(activity);
                }
            }

            @Override
            public void onActivityPaused(Activity activity) {
                unregisterFlipGuard(activity);
            }

            @Override
            public void onActivityStopped(Activity activity) {
                Warp1111AppLock.onActivityStopped(activity);
            }

            @Override public void onActivitySaveInstanceState(Activity activity, Bundle outState) {}
            @Override public void onActivityDestroyed(Activity activity) {}
        });
    }

    public static boolean shouldInterceptBackPress(Activity activity) {
        if (activity == null || !Warp1111Settings.isActive(Warp1111PatchFeature.DOUBLE_BACK_EXIT)) return false;
        long now = SystemClock.elapsedRealtime();
        if (now - lastBackPressMs < 2000L) return false;
        lastBackPressMs = now;
        String langMode = Warp1111Settings.isVietnamese() ? AuroraI18n.LANG_VI : AuroraI18n.getActiveLanguageMode();
        Toast.makeText(activity,
                AuroraI18n.localize(langMode,
                        "Press Back again to exit 1.1.1.1 WARP",
                        "Bấm Quay lại lần nữa để thoát 1.1.1.1 WARP"),
                Toast.LENGTH_SHORT).show();
        return true;
    }

    public static void applyPolicies(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (activity instanceof Warp1111SettingsActivity) return;
        Window window = activity.getWindow();
        if (window == null) return;
        try {
            app.zaxor.aurora.AuroraWindowPrivacy.privacy(window, Warp1111Settings.isActive(Warp1111PatchFeature.RECENTS_PRIVACY_VEIL));
            app.zaxor.aurora.AuroraWindowPrivacy.lock(window, Warp1111AppLock.isLocked());
            if (Warp1111Settings.isActive(Warp1111PatchFeature.KEEP_SCREEN_AWAKE)) {
                window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            } else {
                window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            }
            boolean isDark = (activity.getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
            if (Warp1111Settings.isActive(Warp1111PatchFeature.OLED_BLACK) && isDark) {
                window.setBackgroundDrawable(new ColorDrawable(Color.BLACK));
                window.setStatusBarColor(Color.BLACK);
                window.setNavigationBarColor(Color.BLACK);
            }
            if (Warp1111Settings.isActive(Warp1111PatchFeature.REFRESH_120HZ)) {
                requestHighestRefreshRate(activity, window);
            }
            if (activity.getClass().getName().contains("MainActivity")) {
                AuroraBackExitGuard.sync(activity, Warp1111Hooks::shouldInterceptBackPress, "1.1.1.1 WARP");
            }
            syncBedtimeDimmer(activity);
            syncFloatingPill(activity);
        } catch (Throwable ignored) {}
    }

    @SuppressWarnings("deprecation")
    private static void requestHighestRefreshRate(Activity activity, Window window) {
        try {
            Display display = Build.VERSION.SDK_INT >= 30
                    ? Api30Display.getDisplay(activity)
                    : activity.getWindowManager().getDefaultDisplay();
            if (display == null) return;
            Display.Mode best = null;
            for (Display.Mode m : display.getSupportedModes()) {
                if (best == null || m.getRefreshRate() > best.getRefreshRate()) best = m;
            }
            if (best != null) {
                WindowManager.LayoutParams lp = window.getAttributes();
                lp.preferredDisplayModeId = best.getModeId();
                window.setAttributes(lp);
            }
        } catch (Throwable ignored) {}
    }

    public static boolean isVpnTransportActive(Context context) {
        if (context == null) return false;
        try {
            ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) return false;
            Network active = cm.getActiveNetwork();
            if (active != null) {
                NetworkCapabilities caps = cm.getNetworkCapabilities(active);
                if (caps != null && caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN)) {
                    return true;
                }
            }
            for (Network net : cm.getAllNetworks()) {
                NetworkCapabilities caps = cm.getNetworkCapabilities(net);
                if (caps != null && caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN)) {
                    return true;
                }
            }
        } catch (Throwable ignored) {}
        return false;
    }

    private static void scheduleDisconnectGuardAttach(final Activity activity) {
        if (activity == null || activity.getWindow() == null) return;
        final View decor = activity.getWindow().getDecorView();
        decor.postDelayed(() -> attachDisconnectGuardToRoot(decor), 450L);
    }

    public static void attachDisconnectGuardToRoot(final View root) {
        if (root == null) return;
        try {
            CompoundButton primaryToggle = findPrimaryTunnelToggle(root);
            if (primaryToggle == null) return;
            if (TAG_DISCONNECT_GUARD.equals(primaryToggle.getTag())) return;
            primaryToggle.setTag(TAG_DISCONNECT_GUARD);
            primaryToggle.setOnTouchListener((v, event) -> {
                if (!Warp1111Settings.isActive(Warp1111PatchFeature.DISCONNECT_CONFIRM_GUARD)) {
                    return false;
                }
                if (allowNextDisconnectBypass) {
                    if (event.getActionMasked() == MotionEvent.ACTION_UP
                            || event.getActionMasked() == MotionEvent.ACTION_CANCEL) {
                        allowNextDisconnectBypass = false;
                    }
                    return false;
                }
                if (!(v instanceof CompoundButton)) return false;
                CompoundButton toggle = (CompoundButton) v;
                boolean tunnelActive = toggle.isChecked() || isVpnTransportActive(v.getContext());
                if (!tunnelActive) return false;
                int action = event.getActionMasked();
                if (action == MotionEvent.ACTION_DOWN) {
                    return true;
                }
                if (action == MotionEvent.ACTION_UP) {
                    showDisconnectConfirmationDialog(v.getContext(), toggle);
                    return true;
                }
                return action == MotionEvent.ACTION_MOVE;
            });
        } catch (Throwable ignored) {}
    }

    private static CompoundButton findPrimaryTunnelToggle(View v) {
        if (v == null || v.getVisibility() != View.VISIBLE) return null;
        if (v instanceof CompoundButton) {
            return (CompoundButton) v;
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                CompoundButton found = findPrimaryTunnelToggle(vg.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    private static void showDisconnectConfirmationDialog(final Context rawCtx, final CompoundButton toggle) {
        Activity host = currentActivity != null ? currentActivity.get() : null;
        if (host == null && rawCtx instanceof Activity) {
            host = (Activity) rawCtx;
        }
        if (host == null || host.isFinishing() || host.isDestroyed()) return;
        final Activity act = host;
        final boolean vi = Warp1111Settings.isVietnamese();
        final String langMode = vi ? AuroraI18n.LANG_VI : AuroraI18n.getActiveLanguageMode();
        new AlertDialog.Builder(act)
                .setTitle(AuroraI18n.localize(langMode,
                        "Disconnect Active WARP Tunnel?",
                        "Ngắt kết nối đường hầm WARP đang bật?"))
                .setMessage(AuroraI18n.localize(langMode,
                        "Your device traffic is currently protected by 1.1.1.1 WARP. Disconnect now?",
                        "Lưu lượng mạng đang được bảo vệ bởi 1.1.1.1 WARP. Bạn có chắc muốn ngắt kết nối ngay?"))
                .setPositiveButton(AuroraI18n.localize(langMode, "Disconnect", "Ngắt kết nối"), (d, w) -> {
                    allowNextDisconnectBypass = true;
                    try {
                        toggle.performClick();
                    } finally {
                        allowNextDisconnectBypass = false;
                    }
                })
                .setNeutralButton(AuroraI18n.localize(langMode, "Edge Trace Studio", "Chẩn Đoán Edge"), (d, w) ->
                        Warp1111TraceStudio.show(act))
                .setNegativeButton(AuroraI18n.localize(langMode, "Keep Connected", "Giữ kết nối"), null)
                .show();
    }

    private static void syncBedtimeDimmer(Activity activity) {
        View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        if (!(decor instanceof ViewGroup)) return;
        ViewGroup root = (ViewGroup) decor;
        View existing = root.findViewWithTag(TAG_DIMMER);
        if (!Warp1111Settings.isActive(Warp1111PatchFeature.BEDTIME_DIMMER)) {
            if (existing != null) root.removeView(existing);
            return;
        }
        int alpha = (Warp1111Settings.getDimmerAlpha() * 255) / 100;
        int tint = Color.argb(alpha, 255, 145, 55);
        if (existing == null) {
            View overlay = new View(activity);
            overlay.setTag(TAG_DIMMER);
            overlay.setClickable(false);
            overlay.setFocusable(false);
            overlay.setBackgroundColor(tint);
            root.addView(overlay, new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        } else {
            existing.setBackgroundColor(tint);
        }
    }

    public static void syncFloatingPill(final Activity activity) {
        if (activity == null || activity.getWindow() == null) return;
        View decor = activity.getWindow().getDecorView();
        if (!(decor instanceof ViewGroup)) return;
        ViewGroup root = (ViewGroup) decor;
        View existing = root.findViewWithTag(TAG_PILL);
        if (!Warp1111Settings.isFloatingPillEnabled() || !Warp1111Settings.isApplied(Warp1111PatchFeature.SETTINGS_HUB)) {
            if (existing != null) root.removeView(existing);
            return;
        }
        if (existing != null) return;
        TextView pill = new TextView(activity);
        pill.setTag(TAG_PILL);
        pill.setText("X0R");
        pill.setTextColor(Color.WHITE);
        pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        int padH = Math.round(10 * activity.getResources().getDisplayMetrics().density);
        int padV = Math.round(5 * activity.getResources().getDisplayMetrics().density);
        pill.setPadding(padH, padV, padH, padV);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFFF38020);
        bg.setCornerRadius(999f);
        pill.setBackground(bg);
        pill.setOnClickListener(v -> Warp1111SettingsDialog.show(activity));
        pill.setOnLongClickListener(v -> {
            if (Warp1111Settings.isApplied(Warp1111PatchFeature.EDGE_TRACE_DIAGNOSTICS)) {
                Warp1111TraceStudio.show(activity);
                return true;
            }
            return false;
        });
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.END);
        lp.topMargin = Math.round(88 * activity.getResources().getDisplayMetrics().density);
        lp.rightMargin = Math.round(12 * activity.getResources().getDisplayMetrics().density);
        root.addView(pill, lp);
    }

    private static void attachExclusiveSettingsEntry(final Activity activity) {
        if (!Warp1111Settings.isApplied(Warp1111PatchFeature.SETTINGS_HUB)) return;
        try {
            if (attachNativeSettingsRow(activity)) return;
            boolean vi = Warp1111Settings.isVietnamese();
            int active = 0;
            for (Warp1111PatchFeature f : Warp1111PatchFeature.values()) {
                if (Warp1111Settings.isActive(f)) active++;
            }
            AuroraExclusiveSettingsEntry.attachToSettingsActivity(
                    activity,
                    new AuroraExclusiveSettingsEntry.EntrySpec(
                            "1.1.1.1 X0R",
                            AuroraExclusiveSettingsEntry.formatLiveSubtitle(vi, active, Warp1111Settings.isSafeMode()),
                            "X0R",
                            0xFFF38020,
                            0xFFFAAD3F,
                            Warp1111Settings.isSafeMode(),
                            () -> Warp1111SettingsDialog.show(activity)
                    )
            );
        } catch (Throwable ignored) {}
    }

    private static boolean attachNativeSettingsRow(final Activity activity) {
        String pkg = activity.getPackageName();
        int containerId = activity.getResources().getIdentifier("warpSettingsContainer", "id", pkg);
        int anchorId = activity.getResources().getIdentifier("moreSettingsBtn", "id", pkg);
        if (anchorId == 0) {
            anchorId = activity.getResources().getIdentifier("manageAccountBtn", "id", pkg);
        }
        if (containerId == 0 || anchorId == 0) return false;
        View containerView = activity.findViewById(containerId);
        View anchorView = activity.findViewById(anchorId);
        if (!(containerView instanceof LinearLayout) || !(anchorView instanceof TextView)) return false;

        LinearLayout container = (LinearLayout) containerView;
        if (container.findViewWithTag(TAG_NATIVE_ROW) != null) return true;

        TextView anchor = (TextView) anchorView;
        TextView row = new TextView(activity);
        row.setTag(TAG_NATIVE_ROW);
        row.setText(AuroraExclusiveSettingsEntry.CANONICAL_LABEL);
        row.setTextSize(TypedValue.COMPLEX_UNIT_PX, anchor.getTextSize());
        if (anchor.getTextColors() != null) row.setTextColor(anchor.getTextColors());
        row.setTypeface(anchor.getTypeface());
        row.setGravity(anchor.getGravity());
        row.setPaddingRelative(
                anchor.getPaddingStart(),
                anchor.getPaddingTop(),
                anchor.getPaddingEnd(),
                anchor.getPaddingBottom()
        );
        row.setMinHeight(anchor.getMinimumHeight());
        row.setCompoundDrawablePadding(anchor.getCompoundDrawablePadding());

        Drawable[] relDrawables = anchor.getCompoundDrawablesRelative();
        Drawable[] cloned = new Drawable[4];
        for (int i = 0; i < 4; i++) {
            Drawable d = relDrawables[i];
            if (d != null && d.getConstantState() != null) {
                cloned[i] = d.getConstantState().newDrawable(activity.getResources()).mutate();
            } else {
                cloned[i] = d;
            }
        }
        row.setCompoundDrawablesRelativeWithIntrinsicBounds(cloned[0], cloned[1], cloned[2], cloned[3]);

        Drawable bg = anchor.getBackground();
        if (bg != null && bg.getConstantState() != null) {
            row.setBackground(bg.getConstantState().newDrawable(activity.getResources()).mutate());
        } else {
            TypedValue outVal = new TypedValue();
            if (activity.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, outVal, true)) {
                row.setBackgroundResource(outVal.resourceId);
            }
        }
        row.setClickable(true);
        row.setFocusable(true);
        row.setOnClickListener(v -> Warp1111SettingsDialog.show(activity));

        int anchorIdx = container.indexOfChild(anchor);
        if (anchorIdx < 0) return false;
        int insertIdx = anchorIdx + 1;
        View refSeparator = null;
        if (insertIdx < container.getChildCount()) {
            View next = container.getChildAt(insertIdx);
            if (next != null && !(next instanceof ViewGroup) && !(next instanceof TextView)) {
                refSeparator = next;
                insertIdx++;
            }
        }

        ViewGroup.LayoutParams srcLp = anchor.getLayoutParams();
        LinearLayout.LayoutParams rowLp = srcLp instanceof LinearLayout.LayoutParams
                ? new LinearLayout.LayoutParams((LinearLayout.LayoutParams) srcLp)
                : new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        srcLp != null ? srcLp.height : ViewGroup.LayoutParams.WRAP_CONTENT);
        container.addView(row, insertIdx, rowLp);

        if (refSeparator != null) {
            View sep = new View(activity);
            Drawable sepBg = refSeparator.getBackground();
            if (sepBg != null && sepBg.getConstantState() != null) {
                sep.setBackground(sepBg.getConstantState().newDrawable(activity.getResources()).mutate());
            } else {
                sep.setBackgroundColor(0x22888888);
            }
            ViewGroup.LayoutParams sepSrcLp = refSeparator.getLayoutParams();
            LinearLayout.LayoutParams sepLp = sepSrcLp instanceof LinearLayout.LayoutParams
                    ? new LinearLayout.LayoutParams((LinearLayout.LayoutParams) sepSrcLp)
                    : new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                            Math.max(1, Math.round(activity.getResources().getDisplayMetrics().density)));
            container.addView(sep, insertIdx + 1, sepLp);
        }
        return true;
    }

    private static void scheduleDeclutter(final Activity activity) {
        if (!(Warp1111Settings.isActive(Warp1111PatchFeature.REFERRAL_UPSELL_HIDER)) || activity.getWindow() == null) return;
        View decor = activity.getWindow().getDecorView();
        decor.postDelayed(() -> scanAndHideCards(decor), 900L);
    }

    private static void scanAndHideCards(View v) {
        if (v == null || v.getVisibility() != View.VISIBLE) return;
        if (v instanceof TextView) {
            CharSequence cs = ((TextView) v).getText();
            if (cs != null && shouldFilterText(cs.toString())) {
                View target = v.getParent() instanceof View ? (View) v.getParent() : v;
                target.setVisibility(View.GONE);
                return;
            }
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) scanAndHideCards(vg.getChildAt(i));
        }
    }

    public static boolean shouldFilterText(String raw) {
        if (raw == null || raw.isEmpty()) return false;
        String lower = raw.toLowerCase(Locale.ROOT);
        for (String m : DECLUTTER_MARKERS) {
            if (lower.equals(m) || lower.contains(m)) return true;
        }
        return false;
    }

    private static void registerFlipGuard(final Activity activity) {
        if (!Warp1111Settings.isActive(Warp1111PatchFeature.FLIP_TO_HIDE_PANIC)) return;
        try {
            SensorManager sm = (SensorManager) activity.getSystemService(Context.SENSOR_SERVICE);
            if (sm == null) return;
            Sensor accel = sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
            if (accel == null) return;
            unregisterFlipGuard(activity);
            flipListener = new SensorEventListener() {
                @Override
                public void onSensorChanged(SensorEvent event) {
                    float z = event.values[2];
                    long now = SystemClock.elapsedRealtime();
                    if (z <= -7.5f) {
                        if (faceDownSinceMs == 0L) faceDownSinceMs = now;
                        if (now - faceDownSinceMs >= 250L) showPanicVeil(activity);
                    } else {
                        faceDownSinceMs = 0L;
                    }
                }
                @Override public void onAccuracyChanged(Sensor sensor, int accuracy) {}
            };
            sm.registerListener(flipListener, accel, SensorManager.SENSOR_DELAY_UI);
        } catch (Throwable ignored) {}
    }

    private static void unregisterFlipGuard(Activity activity) {
        if (flipListener == null || activity == null) return;
        try {
            SensorManager sm = (SensorManager) activity.getSystemService(Context.SENSOR_SERVICE);
            if (sm != null) sm.unregisterListener(flipListener);
        } catch (Throwable ignored) {}
        flipListener = null;
        faceDownSinceMs = 0L;
    }

    private static void showPanicVeil(final Activity activity) {
        View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        if (!(decor instanceof ViewGroup)) return;
        ViewGroup root = (ViewGroup) decor;
        if (root.findViewWithTag(TAG_PANIC) != null) return;
        View veil = new View(activity);
        veil.setTag(TAG_PANIC);
        veil.setBackgroundColor(Color.BLACK);
        veil.setClickable(true);
        veil.setOnClickListener(v -> root.removeView(v));
        root.addView(veil, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    private static void installShortcut(Context ctx) {
        if (Build.VERSION.SDK_INT < 25) return;
        try {
            ShortcutManager sm = ctx.getSystemService(ShortcutManager.class);
            if (sm == null) return;
            Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(SETTINGS_URI));
            i.setPackage(ctx.getPackageName());
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ShortcutInfo info = new ShortcutInfo.Builder(ctx, SHORTCUT_ID)
                    .setShortLabel("1.1.1.1 X0R")
                    .setLongLabel(Warp1111Settings.isVietnamese() ? "Cài đặt 1.1.1.1 X0R" : "1.1.1.1 X0R Settings")
                    .setIcon(Icon.createWithResource(ctx, android.R.drawable.ic_menu_preferences))
                    .setIntent(i)
                    .build();
            sm.addDynamicShortcuts(Collections.singletonList(info));
        } catch (Throwable ignored) {}
    }
}
