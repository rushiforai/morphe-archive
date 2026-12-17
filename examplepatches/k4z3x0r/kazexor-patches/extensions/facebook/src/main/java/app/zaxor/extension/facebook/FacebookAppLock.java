/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/facebook/src/main/java/app/zaxor/extension/facebook/FacebookAppLock.java
// Java / Android API 26+ / Fail-closed BiometricPrompt & Device PIN lock for Facebook X0R

package app.zaxor.extension.facebook;

import app.zaxor.aurora.AuroraDeviceAuth;
import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Build;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

public final class FacebookAppLock {

    private static final String TAG_CURTAIN = "zaxor_fb_lock_curtain";
    private static final long RE_LOCK_TIMEOUT_MS = 60_000L;
    private static volatile boolean locked = true;
    private static volatile long backgroundSinceMs = 0L;
    private static final AuroraDeviceAuth AUTH = new AuroraDeviceAuth();
    private static int startedCount = 0;

    private FacebookAppLock() {}

    public static boolean isEnabled() {
        return Build.VERSION.SDK_INT >= 29
                && FacebookSettings.isApplied(FacebookPatchFeature.BIOMETRIC_APP_LOCK)
                && FacebookSettings.getFeatureEnabled(FacebookPatchFeature.BIOMETRIC_APP_LOCK);
    }

    public static boolean isLocked() {
        return isEnabled() && locked;
    }

    public static boolean shouldRelock(boolean enabled, boolean wasLocked, long bgMs, long nowMs, long timeoutMs) {
        if (!enabled) return false;
        if (wasLocked) return true;
        if (bgMs <= 0L) return false;
        long delta = nowMs - bgMs;
        return delta < 0L || delta >= Math.max(0L, timeoutMs);
    }

    public static synchronized void onActivityStarted(Activity activity) {
        if (startedCount == 0 && backgroundSinceMs > 0L) {
            if (shouldRelock(isEnabled(), locked, backgroundSinceMs, SystemClock.elapsedRealtime(), RE_LOCK_TIMEOUT_MS)) {
                locked = true;
            }
            backgroundSinceMs = 0L;
        }
        startedCount++;
    }

    public static synchronized void onActivityStopped(Activity activity) {
        startedCount = Math.max(0, startedCount - 1);
        if (startedCount == 0 && (activity == null || !activity.isChangingConfigurations())) {
            backgroundSinceMs = SystemClock.elapsedRealtime();
            AUTH.cancel();
        }
    }

    public static void onActivityResumed(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (!isEnabled()) {
            removeCurtain(activity);
            return;
        }
        if (locked) {
            attachCurtain(activity);
            triggerAuth(activity);
        } else {
            removeCurtain(activity);
        }
    }

    private static void attachCurtain(final Activity activity) {
        try {
            Window w = activity.getWindow();
            if (w == null) return;
            app.zaxor.aurora.AuroraWindowPrivacy.lock(w, true);
            View decor = w.getDecorView();
            if (!(decor instanceof ViewGroup)) return;
            ViewGroup root = (ViewGroup) decor;
            if (root.findViewWithTag(TAG_CURTAIN) != null) return;

            boolean vi = FacebookSettings.isVietnamese();
            FrameLayout veil = new FrameLayout(activity);
            veil.setTag(TAG_CURTAIN);
            veil.setBackgroundColor(0xFF070B14);
            veil.setClickable(true);
            veil.setFocusable(true);

            LinearLayout box = new LinearLayout(activity);
            box.setOrientation(LinearLayout.VERTICAL);
            box.setGravity(Gravity.CENTER);

            TextView title = new TextView(activity);
            title.setText(vi ? "🔒 Facebook X0R đã khóa" : "🔒 Facebook X0R Locked");
            title.setTextColor(Color.WHITE);
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f);
            title.setTypeface(Typeface.DEFAULT_BOLD);
            title.setGravity(Gravity.CENTER);
            box.addView(title);

            Button unlock = new Button(activity);
            unlock.setText(vi ? "Mở khóa ngay" : "Unlock Now");
            unlock.setOnClickListener(v -> triggerAuth(activity));
            box.addView(unlock);

            veil.addView(box, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
            root.addView(veil, new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        } catch (Throwable ignored) {}
    }

    private static void removeCurtain(Activity activity) {
        try {
            Window w = activity.getWindow();
            if (w == null) return;
            app.zaxor.aurora.AuroraWindowPrivacy.lock(w, false);
            View decor = w.getDecorView();
            if (decor instanceof ViewGroup) {
                View v = decor.findViewWithTag(TAG_CURTAIN);
                if (v != null) ((ViewGroup) decor).removeView(v);
            }
        } catch (Throwable ignored) {}
    }

    private static void triggerAuth(final Activity activity) {
        boolean vi = FacebookSettings.isVietnamese();
        AUTH.request(activity, vi ? "Mở khóa Facebook X0R" : "Unlock Facebook X0R", vi, () -> {
            locked = false;
            removeCurtain(activity);
        });
    }
}
