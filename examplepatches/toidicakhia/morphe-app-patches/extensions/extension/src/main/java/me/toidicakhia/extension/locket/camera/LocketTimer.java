/*
 * Copyright (C) 2026 toidicakhia, RyuuseiAkira
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
// Camera self-timer: accessible 48dp control in the preview's bottom-end corner.
// Tap duration pill to cycle 3s -> 5s -> 10s; tap Start (or long-press to cycle)
// to begin a cancellable countdown. Tap Cancel or anywhere on the countdown overlay
// to cancel; when the countdown finishes a tap is dispatched at the shutter button.
package me.toidicakhia.extension.locket.camera;

import android.app.Activity;
import android.app.Application;
import android.content.res.ColorStateList;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.view.InputDevice;
import android.os.Looper;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.util.ArrayDeque;

import me.toidicakhia.extension.locket.LocketFonts;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.ui.LocketUiKit;

@SuppressWarnings("unused")
public final class LocketTimer {

    private static final String TAG = "LocketTimer";
    private static final Object BUTTON_TAG = new Object();
    private static final Object DURATION_TAG = new Object();
    private static final Object ACTION_TAG = new Object();
    private static final Object COUNTDOWN_TAG = new Object();

    private static final class MainHandlerHolder {
        static final Handler INSTANCE = new Handler(Looper.getMainLooper());
    }

    static final class CountdownSession {
        private boolean running;
        private boolean cancelled;
        private int lastDisplayedSeconds = -1;

        synchronized boolean start() {
            if (running) {
                return false;
            }
            running = true;
            cancelled = false;
            lastDisplayedSeconds = -1;
            return true;
        }

        synchronized boolean cancel() {
            if (!running) {
                return false;
            }
            running = false;
            cancelled = true;
            lastDisplayedSeconds = -1;
            return true;
        }

        synchronized void complete() {
            running = false;
            cancelled = false;
            lastDisplayedSeconds = -1;
        }

        synchronized boolean isRunning() {
            return running;
        }

        synchronized boolean isCancelled() {
            return cancelled;
        }

        synchronized boolean shouldUpdateDisplayedSeconds(int seconds) {
            if (!running || seconds == lastDisplayedSeconds) {
                return false;
            }
            lastDisplayedSeconds = seconds;
            return true;
        }
    }

    private static final CountdownSession SESSION = new CountdownSession();
    private static final int[] SCRATCH_LOCATION = new int[2];
    private static boolean lifecycleRegistered;
    private static WeakReference<Activity> activeCountdownActivity = new WeakReference<>(null);
    private static WeakReference<View> activeCountdownOverlay = new WeakReference<>(null);
    private static WeakReference<View> lastSyncedControl = new WeakReference<>(null);
    private static int lastSyncedSeconds = -1;
    private static Boolean lastSyncedRunning;
    private static Runnable activeTickRunnable;

    private LocketTimer() {
    }

    static int nextDurationSeconds(int currentSeconds) {
        if (currentSeconds == 3) {
            return 5;
        }
        if (currentSeconds == 5) {
            return 10;
        }
        return 3;
    }

    public static void apply(Activity activity) {
        if (!LocketUiKit.isActivityAlive(activity)
                || activity.getWindow() == null
                || !LocketSettings.CAMERA_TIMER_ENABLED.isApplied()) {
            return;
        }
        registerLifecycleCallbacks(activity);
        View decorView = activity.getWindow().getDecorView();
        if (!(decorView instanceof FrameLayout)) {
            return;
        }
        FrameLayout decor = (FrameLayout) decorView;
        decor.post(() -> {
            if (!LocketUiKit.isActivityAlive(activity)) {
                return;
            }
            if (decor.findViewWithTag(BUTTON_TAG) == null) {
                LinearLayout control = createTimerControl(activity);
                if (!LocketSettings.CAMERA_TIMER_ENABLED.isActive()) {
                    control.setVisibility(View.GONE);
                }
                float density = activity.getResources().getDisplayMetrics().density;
                int touchPx = LocketUiKit.dp(density, LocketUiKit.TOUCH_TARGET_DP);
                FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        touchPx,
                        Gravity.END | Gravity.TOP);
                params.topMargin = 0;
                params.setMarginEnd(LocketUiKit.dp(density, 12));
                params.bottomMargin = LocketUiKit.dp(density, 200);
                ViewTreeObserver.OnGlobalLayoutListener layoutListener = () -> syncVisibility(decor);
                control.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                    private ViewTreeObserver observedTree;

                    @Override
                    public void onViewAttachedToWindow(View v) {
                        ViewTreeObserver vto = decor.getViewTreeObserver();
                        if (vto != null && vto.isAlive()) {
                            vto.addOnGlobalLayoutListener(layoutListener);
                            observedTree = vto;
                        }
                    }

                    @Override
                    public void onViewDetachedFromWindow(View v) {
                        ViewTreeObserver vto = observedTree != null && observedTree.isAlive()
                                ? observedTree : decor.getViewTreeObserver();
                        if (vto != null && vto.isAlive()) {
                            vto.removeOnGlobalLayoutListener(layoutListener);
                        }
                        observedTree = null;
                        cancelCountdown(activity, false);
                    }
                });
                decor.addView(control, params);
            }
            syncVisibility(decor);
        });
    }

    private static void registerLifecycleCallbacks(Activity activity) {
        Application app = activity.getApplication();
        if (app == null) {
            return;
        }
        synchronized (LocketTimer.class) {
            if (lifecycleRegistered) {
                return;
            }
            lifecycleRegistered = true;
        }
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityPaused(Activity a) {
                if (a != null && a == activeCountdownActivity.get()) {
                    cancelCountdown(a, false);
                }
            }

            @Override
            public void onActivityStopped(Activity a) {
                if (a != null && a == activeCountdownActivity.get()) {
                    cancelCountdown(a, false);
                }
            }

            @Override
            public void onActivityDestroyed(Activity a) {
                if (a != null && a == activeCountdownActivity.get()) {
                    cancelCountdown(a, false);
                }
            }

            @Override
            public void onActivityCreated(Activity a, Bundle b) {
            }

            @Override
            public void onActivityStarted(Activity a) {
            }

            @Override
            public void onActivityResumed(Activity a) {
            }

            @Override
            public void onActivitySaveInstanceState(Activity a, Bundle b) {
            }
        });
    }

    /** Re-syncs button visibility/position; called from the Extra dialog. */
    public static void refresh(Activity activity) {
        if (!LocketUiKit.isActivityAlive(activity) || activity.getWindow() == null) {
            return;
        }
        View decor = activity.getWindow().getDecorView();
        if (decor == null) {
            return;
        }
        decor.post(() -> {
            if (!LocketUiKit.isActivityAlive(activity)) {
                return;
            }
            if (decor instanceof ViewGroup) {
                syncVisibility((ViewGroup) decor);
            }
        });
    }

    private static void syncVisibility(ViewGroup decor) {
        View control = decor.findViewWithTag(BUTTON_TAG);
        if (control == null) {
            return;
        }
        boolean timerActive = LocketSettings.CAMERA_TIMER_ENABLED.isActive();
        Rect preview = timerActive ? LocketCameraControls.findPreviewRect(decor, control) : null;
        int want = desiredButtonVisibility(timerActive, preview != null);
        if (control.getVisibility() != want) {
            control.setVisibility(want);
        }
        if (want != View.VISIBLE || preview == null) {
            return;
        }
        if (control.getLayoutParams() instanceof FrameLayout.LayoutParams) {
            float density = control.getResources().getDisplayMetrics().density;
            int margin = LocketUiKit.dp(density, 12);
            int heightPx = LocketUiKit.dp(density, LocketUiKit.TOUCH_TARGET_DP);
            FrameLayout.LayoutParams params =
                    (FrameLayout.LayoutParams) control.getLayoutParams();
            decor.getLocationInWindow(SCRATCH_LOCATION);
            boolean rtl = decor.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
            int endMargin = computeEndMargin(
                    decor.getWidth(), SCRATCH_LOCATION[0], preview.left, preview.right, margin, rtl);
            int top = preview.top - SCRATCH_LOCATION[1] + preview.height() - margin - heightPx;
            int expectedGravity = Gravity.END | Gravity.TOP;
            if (shouldUpdateButtonLayoutParams(
                    want, params.gravity, expectedGravity,
                    params.getMarginEnd(), params.topMargin, endMargin, top)) {
                params.gravity = expectedGravity;
                params.setMarginStart(0);
                params.topMargin = top;
                params.setMarginEnd(endMargin);
                params.bottomMargin = 0;
                control.setLayoutParams(params);
            }
        }
        syncControlLabels(control, want);
    }

    static int desiredButtonVisibility(boolean timerActive, boolean hasPreview) {
        return timerActive && hasPreview ? View.VISIBLE : View.GONE;
    }

    static boolean shouldUpdateButtonLayoutParams(
            int desiredVisibility,
            int currentGravity,
            int expectedGravity,
            int currentEndMargin,
            int currentTopMargin,
            int targetEndMargin,
            int targetTopMargin) {
        if (desiredVisibility != View.VISIBLE) {
            return false;
        }
        return currentGravity != expectedGravity
                || currentEndMargin != targetEndMargin
                || currentTopMargin != targetTopMargin;
    }

    static boolean shouldUpdateLabel(
            int desiredVisibility, CharSequence currentText, String targetLabel) {
        if (desiredVisibility != View.VISIBLE || targetLabel == null) {
            return false;
        }
        return currentText == null || !targetLabel.contentEquals(currentText);
    }

    static int computeRightMargin(int decorWidth, int decorLocX, int previewRight, int margin) {
        return Math.max(0, decorWidth - (previewRight - decorLocX) + margin);
    }

    static int computeEndMargin(
            int decorWidth, int decorLocX, int previewLeft, int previewRight, int margin, boolean rtl) {
        if (rtl) {
            return Math.max(0, (previewLeft - decorLocX) + margin);
        }
        return computeRightMargin(decorWidth, decorLocX, previewRight, margin);
    }

    private static LinearLayout createTimerControl(Activity activity) {
        float density = activity.getResources().getDisplayMetrics().density;
        int touchPx = LocketUiKit.dp(density, LocketUiKit.TOUCH_TARGET_DP);

        LinearLayout container = new LinearLayout(activity);
        container.setTag(BUTTON_TAG);
        container.setOrientation(LinearLayout.HORIZONTAL);
        container.setGravity(Gravity.CENTER_VERTICAL);

        TextView durationBtn = createPillButton(activity, density, touchPx, 0xB3000000, 0x66FFFFFF);
        durationBtn.setTag(DURATION_TAG);
        durationBtn.setOnClickListener(view -> cycleDuration(activity, container));
        LinearLayout.LayoutParams durLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, touchPx);
        durLp.setMarginEnd(LocketUiKit.dp(density, 4));
        container.addView(durationBtn, durLp);

        TextView actionBtn = createPillButton(
                activity, density, touchPx, 0xCC000000, LocketUiKit.COLOR_TEXT_PRIMARY);
        actionBtn.setTag(ACTION_TAG);
        actionBtn.setOnClickListener(view -> {
            if (SESSION.isRunning()) {
                cancelCountdown(activity, true);
            } else {
                startCountdown(activity);
            }
        });
        actionBtn.setOnLongClickListener(view -> {
            if (!SESSION.isRunning()) {
                cycleDuration(activity, container);
            }
            return true;
        });
        container.addView(actionBtn, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, touchPx));

        syncControlLabels(container);
        return container;
    }

    private static TextView createPillButton(
            Activity activity, float density, int touchPx, int fillColor, int strokeColor) {
        TextView btn = new TextView(activity);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        btn.setTypeface(LocketFonts.brandBold(activity));
        btn.setTextColor(LocketUiKit.COLOR_TEXT_PRIMARY);
        btn.setGravity(Gravity.CENTER);
        btn.setSingleLine(true);
        btn.setMinimumWidth(touchPx);
        btn.setMinimumHeight(touchPx);
        btn.setClickable(true);
        btn.setFocusable(true);
        LocketUiKit.setButtonRole(btn);
        applyPillVisual(btn, density, fillColor, strokeColor);
        return btn;
    }

    private static void applyPillVisual(TextView btn, float density, int fillColor, int strokeColor) {
        int vInset = LocketUiKit.dp(density, 6);
        int radius = LocketUiKit.dp(density, 18);
        int strokePx = Math.max(1, LocketUiKit.dp(density, 1.5f));
        GradientDrawable shape = LocketUiKit.roundedRect(fillColor, radius, strokePx, strokeColor);
        Drawable insetShape = new InsetDrawable(shape, 0, vInset, 0, vInset);
        Drawable mask = new InsetDrawable(
                LocketUiKit.roundedRect(0xFFFFFFFF, radius), 0, vInset, 0, vInset);
        btn.setBackground(new RippleDrawable(
                ColorStateList.valueOf(LocketUiKit.COLOR_RIPPLE), insetShape, mask));
        btn.setPaddingRelative(
                LocketUiKit.dp(density, 12), vInset, LocketUiKit.dp(density, 12), vInset);
    }

    private static void cycleDuration(Activity activity, View control) {
        int current = LocketSettings.TIMER_SECONDS.get();
        int next = nextDurationSeconds(current);
        LocketSettings.TIMER_SECONDS.set(activity, next);
        syncControlLabels(control);
        LocketLogger.d(TAG, "Timer duration set to " + next + "s");
        if (LocketUiKit.isActivityAlive(activity)) {
            Toast.makeText(activity, "Self-timer set to " + next + "s", Toast.LENGTH_SHORT).show();
        }
    }

    private static void syncControlLabels(View control) {
        if (control == null) {
            return;
        }
        syncControlLabels(control, control.getVisibility());
    }

    private static void syncControlLabels(View control, int visibility) {
        if (control == null || visibility != View.VISIBLE) {
            return;
        }
        int seconds = LocketSettings.TIMER_SECONDS.get();
        boolean running = SESSION.isRunning();
        if (lastSyncedControl.get() == control
                && lastSyncedSeconds == seconds
                && lastSyncedRunning != null
                && lastSyncedRunning == running) {
            return;
        }
        lastSyncedControl = new WeakReference<>(control);
        lastSyncedSeconds = seconds;
        lastSyncedRunning = running;
        float density = control.getResources().getDisplayMetrics().density;

        View durView = control.findViewWithTag(DURATION_TAG);
        if (durView instanceof TextView) {
            TextView durBtn = (TextView) durView;
            String durLabel = seconds + "s";
            if (shouldUpdateLabel(visibility, durBtn.getText(), durLabel)) {
                durBtn.setText(durLabel);
                durBtn.setContentDescription(
                        "Timer duration " + seconds + " seconds. Tap to cycle 3, 5, or 10 seconds");
            }
            int wantDurVis = running ? View.GONE : View.VISIBLE;
            if (durBtn.getVisibility() != wantDurVis) {
                durBtn.setVisibility(wantDurVis);
            }
        }

        View actView = control.findViewWithTag(ACTION_TAG);
        if (actView instanceof TextView) {
            TextView actBtn = (TextView) actView;
            String targetActLabel = running ? "Cancel" : "Timer";
            String targetDesc = running
                    ? "Cancel self-timer countdown"
                    : "Start " + seconds + " second self-timer";
            if (shouldUpdateLabel(visibility, actBtn.getText(), targetActLabel)) {
                actBtn.setText(targetActLabel);
                if (running) {
                    actBtn.setTextColor(LocketUiKit.COLOR_DANGER);
                    applyPillVisual(actBtn, density, 0xD91C1C1E, LocketUiKit.COLOR_DANGER);
                } else {
                    actBtn.setTextColor(LocketUiKit.COLOR_TEXT_PRIMARY);
                    applyPillVisual(actBtn, density, 0xCC000000, LocketUiKit.COLOR_TEXT_PRIMARY);
                }
            }
            if (shouldUpdateLabel(visibility, actBtn.getContentDescription(), targetDesc)) {
                actBtn.setContentDescription(targetDesc);
            }
        }
    }

    private static void syncControlForActivity(Activity activity) {
        if (!LocketUiKit.isActivityAlive(activity) || activity.getWindow() == null) {
            return;
        }
        View decor = activity.getWindow().getDecorView();
        if (decor instanceof ViewGroup) {
            syncControlLabels(decor.findViewWithTag(BUTTON_TAG));
        }
    }

    private static void startCountdown(Activity activity) {
        if (!LocketUiKit.isActivityAlive(activity) || activity.getWindow() == null) {
            return;
        }
        View decorView = activity.getWindow().getDecorView();
        if (!(decorView instanceof FrameLayout)) {
            return;
        }
        if (!SESSION.start()) {
            return;
        }
        final int seconds = LocketSettings.TIMER_SECONDS.get();
        FrameLayout decor = (FrameLayout) decorView;
        float density = activity.getResources().getDisplayMetrics().density;

        LinearLayout overlay = new LinearLayout(activity);
        overlay.setTag(COUNTDOWN_TAG);
        overlay.setOrientation(LinearLayout.VERTICAL);
        overlay.setGravity(Gravity.CENTER);
        overlay.setBackgroundColor(0x66000000);
        overlay.setClickable(true);
        overlay.setFocusable(true);
        overlay.setContentDescription("Self-timer countdown active. Tap anywhere to cancel");
        overlay.setOnClickListener(v -> cancelCountdown(activity, true));

        TextView display = new TextView(activity);
        display.setTextSize(TypedValue.COMPLEX_UNIT_SP, 72f);
        display.setTypeface(LocketFonts.brandBold(activity));
        display.setTextColor(LocketUiKit.COLOR_TEXT_PRIMARY);
        display.setGravity(Gravity.CENTER);
        display.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        overlay.addView(display, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView cancelHint = new TextView(activity);
        cancelHint.setText("Tap anywhere to cancel");
        cancelHint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        cancelHint.setTypeface(LocketFonts.brandSemiBold(activity));
        cancelHint.setTextColor(LocketUiKit.COLOR_TEXT_PRIMARY);
        cancelHint.setGravity(Gravity.CENTER);
        cancelHint.setPaddingRelative(
                LocketUiKit.dp(density, 16), LocketUiKit.dp(density, 8),
                LocketUiKit.dp(density, 16), LocketUiKit.dp(density, 8));
        cancelHint.setBackground(LocketUiKit.roundedRect(
                0xB3000000, LocketUiKit.dp(density, 18),
                LocketUiKit.dp(density, 1), LocketUiKit.COLOR_STROKE));
        cancelHint.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams hintLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hintLp.topMargin = LocketUiKit.dp(density, 12);
        overlay.addView(cancelHint, hintLp);

        overlay.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) {
            }

            @Override
            public void onViewDetachedFromWindow(View v) {
                if (SESSION.isRunning() && activeCountdownOverlay.get() == v) {
                    cancelCountdown(activity, false);
                }
            }
        });

        activeCountdownActivity = new WeakReference<>(activity);
        activeCountdownOverlay = new WeakReference<>(overlay);
        decor.addView(overlay, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        syncControlForActivity(activity);

        long deadline = SystemClock.uptimeMillis() + seconds * 1000L;
        Runnable tick = new Runnable() {
            @Override
            public void run() {
                if (!SESSION.isRunning() || activeTickRunnable != this) {
                    return;
                }
                if (!LocketUiKit.isActivityAlive(activity) || !overlay.isAttachedToWindow()) {
                    cancelCountdown(activity, false);
                    return;
                }
                long remaining = deadline - SystemClock.uptimeMillis();
                if (remaining <= 0) {
                    activeTickRunnable = null;
                    SESSION.complete();
                    removeOverlay(overlay);
                    activeCountdownActivity.clear();
                    activeCountdownOverlay.clear();
                    syncControlForActivity(activity);
                    dispatchShutterTap(activity);
                    return;
                }
                int secsLeft = (int) ((remaining + 999) / 1000);
                if (SESSION.shouldUpdateDisplayedSeconds(secsLeft)) {
                    display.setText(String.valueOf(secsLeft));
                    display.setContentDescription(secsLeft + (secsLeft == 1 ? " second" : " seconds"));
                }
                MainHandlerHolder.INSTANCE.postDelayed(this, 120);
            }
        };
        activeTickRunnable = tick;
        tick.run();
    }

    static void cancelCountdown(Activity activity, boolean announce) {
        Runnable pending = activeTickRunnable;
        activeTickRunnable = null;
        if (pending != null) {
            MainHandlerHolder.INSTANCE.removeCallbacks(pending);
        }
        boolean wasRunning = SESSION.cancel();
        View overlay = activeCountdownOverlay.get();
        activeCountdownOverlay.clear();
        activeCountdownActivity.clear();
        removeOverlay(overlay);
        if (activity != null && activity.getWindow() != null) {
            View decor = activity.getWindow().getDecorView();
            if (decor instanceof ViewGroup) {
                View stray = decor.findViewWithTag(COUNTDOWN_TAG);
                removeOverlay(stray);
            }
        }
        syncControlForActivity(activity);
        if (wasRunning) {
            LocketLogger.d(TAG, "Countdown cancelled");
            if (announce && LocketUiKit.isActivityAlive(activity)) {
                Toast.makeText(activity, "Timer cancelled", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private static void removeOverlay(View overlay) {
        if (overlay != null && overlay.getParent() instanceof ViewGroup) {
            ((ViewGroup) overlay.getParent()).removeView(overlay);
        }
    }

    private static void dispatchShutterTap(Activity activity) {
        try {
            if (activity == null || activity.getWindow() == null) {
                return;
            }
            View decor = activity.getWindow().getDecorView();
            if (decor == null) {
                return;
            }
            View shutter = findShutterCandidate(decor);
            float x;
            float y;
            if (shutter != null) {
                int[] location = new int[2];
                shutter.getLocationInWindow(location);
                x = location[0] + shutter.getWidth() / 2f;
                y = location[1] + shutter.getHeight() / 2f;
            } else {
                // Fallback: centre of the shutter row below the preview.
                Rect preview = LocketCameraControls.findPreviewRect(decor, null);
                x = decor.getWidth() / 2f;
                if (preview != null && preview.bottom < decor.getHeight() * 0.9f) {
                    y = preview.bottom + (decor.getHeight() - preview.bottom) * 0.30f;
                } else {
                    y = decor.getHeight() * 0.722f;
                }
            }
            long now = SystemClock.uptimeMillis();
            MotionEvent down = null;
            MotionEvent up = null;
            try {
                down = MotionEvent.obtain(now, now, MotionEvent.ACTION_DOWN, x, y, 0);
                up = MotionEvent.obtain(now, now + 60, MotionEvent.ACTION_UP, x, y, 0);
                down.setSource(InputDevice.SOURCE_TOUCHSCREEN);
                up.setSource(InputDevice.SOURCE_TOUCHSCREEN);
                decor.dispatchTouchEvent(down);
                decor.dispatchTouchEvent(up);
            } finally {
                if (down != null) {
                    down.recycle();
                }
                if (up != null) {
                    up.recycle();
                }
            }
            LocketLogger.d(TAG, "Timer tap dispatched at " + (int) x + "," + (int) y);
        } catch (Throwable error) {
            LocketLogger.w(TAG, "Timer shutter tap failed", error);
        }
    }

    private static View findShutterCandidate(View root) {
        View best = null;
        long bestArea = 0;
        ArrayDeque<View> stack = new ArrayDeque<>();
        stack.push(root);
        Rect visible = new Rect();
        while (!stack.isEmpty()) {
            View view = stack.pop();
            if (view instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) view;
                for (int i = group.getChildCount() - 1; i >= 0; i--) {
                    stack.push(group.getChildAt(i));
                }
            }
            if (!view.isClickable() || !view.isShown()
                    || !view.getGlobalVisibleRect(visible) || visible.isEmpty()) {
                continue;
            }
            int size = Math.min(visible.width(), visible.height());
            long area = (long) visible.width() * visible.height();
            // Shutter is a squarish button in the lower centre of the screen.
            float centerX = visible.centerX() / (float) Math.max(1, root.getWidth());
            if (size >= 80 && size <= 400 && area > bestArea
                    && centerX > 0.35f && centerX < 0.65f
                    && visible.centerY() > root.getHeight() * 0.55f) {
                bestArea = area;
                best = view;
            }
        }
        return best;
    }
}
