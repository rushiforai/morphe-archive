/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.aurora;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ArgbEvaluator;
import android.animation.TimeInterpolator;
import android.animation.ValueAnimator;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.os.Build;
import android.provider.Settings;
import android.view.Choreographer;
import android.view.Display;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;

import java.lang.reflect.Method;
import java.util.WeakHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Interruptible physics-based spring motion engine, high-refresh-rate window optimizer (60–144 Hz),
 * edge-to-edge system bar controller, and contextual haptic feedback system for Aurora X0R.
 *
 * <p>100% pure Android SDK API 24–38 (outlined API 28+ cutout & reflective API 29/30+ window/display
 * enhancements), zero external libraries, and strictly honors Android's system reduced-motion setting.
 */
public final class AuroraMotion {
    private AuroraMotion() { }

    private static final WeakHashMap<View, ValueAnimator> ACTIVE_VIEW_ANIMS = new WeakHashMap<>();
    private static volatile float lastMeasuredFps = 0f;
    private static volatile float lastP95FrameMs = 0f;
    private static volatile FrameTimingSample lastFrameTimingSample = null;

    /** Real frame-timing summary computed from Choreographer frame intervals. */
    public static final class FrameTimingSample {
        public final int sampleCount;
        public final float avgFps;
        public final float p95FrameMs;
        public final int jankFrames;

        public FrameTimingSample(int sampleCount, float avgFps, float p95FrameMs, int jankFrames) {
            this.sampleCount = sampleCount;
            this.avgFps = avgFps;
            this.p95FrameMs = p95FrameMs;
            this.jankFrames = jankFrames;
        }
    }

    public interface FrameTimingCallback {
        void onMeasured(FrameTimingSample sample);
    }

    /** Pure-JVM deterministic frame-timing aggregator (100% unit-testable). */
    public static FrameTimingSample computeFrameTimingStats(long[] frameDeltasNs, float targetHz) {
        if (frameDeltasNs == null || frameDeltasNs.length == 0) {
            return new FrameTimingSample(0, 0f, 0f, 0);
        }
        float hz = targetHz > 1f ? targetHz : 60f;
        double budgetMs = 1000.0 / hz;
        double jankThresholdMs = budgetMs * 1.5;
        double[] ms = new double[frameDeltasNs.length];
        int valid = 0;
        double sumMs = 0.0;
        int jank = 0;
        for (long d : frameDeltasNs) {
            if (d <= 0L || d > 500_000_000L) continue;
            double m = d / 1_000_000.0;
            ms[valid++] = m;
            sumMs += m;
            if (m > jankThresholdMs) jank++;
        }
        if (valid == 0) {
            return new FrameTimingSample(0, 0f, 0f, 0);
        }
        java.util.Arrays.sort(ms, 0, valid);
        int p95Idx = Math.min(valid - 1, Math.max(0, (int) Math.ceil(valid * 0.95) - 1));
        float avgMs = (float) (sumMs / valid);
        float avgFps = avgMs > 0.1f ? Math.min(hz * 1.05f, 1000f / avgMs) : 0f;
        float p95Ms = (float) ms[p95Idx];
        return new FrameTimingSample(valid, avgFps, p95Ms, jank);
    }

    /**
     * Runs a short, self-terminating {@link Choreographer} frame-timing probe (capped at 30 frames,
     * zero ongoing background loop) and returns a cancel handle so callers can stop it on dismiss.
     */
    public static Runnable measureFrameTiming(Context context, int maxFrames, FrameTimingCallback callback) {
        final int count = Math.max(4, Math.min(30, maxFrames));
        final float targetHz = detectRefreshRate(context);
        final AtomicBoolean cancelled = new AtomicBoolean(false);
        final Choreographer[] chRef = new Choreographer[1];
        final Choreographer.FrameCallback[] cbRef = new Choreographer.FrameCallback[1];
        final Runnable cancelHandle = () -> {
            if (cancelled.compareAndSet(false, true)) {
                try {
                    if (chRef[0] != null && cbRef[0] != null) {
                        chRef[0].removeFrameCallback(cbRef[0]);
                    }
                } catch (Throwable ignored) { }
            }
        };
        try {
            final Choreographer choreographer = Choreographer.getInstance();
            chRef[0] = choreographer;
            final long[] deltas = new long[count];
            final long[] lastNs = { 0L };
            final int[] idx = { 0 };
            cbRef[0] = frameTimeNanos -> {
                if (cancelled.get()) return;
                if (lastNs[0] != 0L) {
                    long delta = frameTimeNanos - lastNs[0];
                    if (idx[0] < deltas.length) {
                        deltas[idx[0]++] = delta;
                    }
                }
                lastNs[0] = frameTimeNanos;
                if (idx[0] < deltas.length) {
                    if (!cancelled.get()) {
                        choreographer.postFrameCallback(cbRef[0]);
                    }
                } else {
                    FrameTimingSample sample = computeFrameTimingStats(deltas, targetHz);
                    if (sample.avgFps > 0f) {
                        lastMeasuredFps = sample.avgFps;
                        lastP95FrameMs = sample.p95FrameMs;
                        lastFrameTimingSample = sample;
                    }
                    if (!cancelled.get() && callback != null) {
                        callback.onMeasured(sample);
                    }
                }
            };
            choreographer.postFrameCallback(cbRef[0]);
        } catch (Throwable ignored) { }
        return cancelHandle;
    }

    /** View-scoped variant that automatically cancels the frame probe when {@code view} detaches. */
    public static Runnable measureFrameTiming(View view, int maxFrames, FrameTimingCallback callback) {
        if (view == null) return () -> { };
        final Runnable cancel = measureFrameTiming(view.getContext(), maxFrames, callback);
        view.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View v) { }
            @Override public void onViewDetachedFromWindow(View v) {
                v.removeOnAttachStateChangeListener(this);
                cancel.run();
            }
        });
        return cancel;
    }

    public static float getLastMeasuredFps() {
        return lastMeasuredFps;
    }

    public static float getLastP95FrameMs() {
        return lastP95FrameMs;
    }

    public static FrameTimingSample getLastFrameTimingSample() {
        return lastFrameTimingSample;
    }

    public static void clearFrameTimingForTests() {
        lastMeasuredFps = 0f;
        lastP95FrameMs = 0f;
        lastFrameTimingSample = null;
    }

    /** Pure analytical damped harmonic oscillator spring interpolator (M3 Expressive physics). */
    public static final class SpringInterpolator implements TimeInterpolator {
        private final float dampingRatio;
        private final float omega;

        public SpringInterpolator(float stiffness, float dampingRatio) {
            this.dampingRatio = Math.max(0.25f, Math.min(1.5f, dampingRatio));
            this.omega = (float) Math.sqrt(Math.max(50f, stiffness));
        }

        @Override
        public float getInterpolation(float t) {
            if (t <= 0f) return 0f;
            if (t >= 1f) return 1f;
            float scaledT = t * 0.55f;
            double decay = Math.exp(-dampingRatio * omega * scaledT);
            double value;
            if (dampingRatio < 1f) {
                double wd = omega * Math.sqrt(1.0 - dampingRatio * dampingRatio);
                value = 1.0 - decay * (Math.cos(wd * scaledT) + (dampingRatio * omega / wd) * Math.sin(wd * scaledT));
            } else {
                value = 1.0 - decay * (1.0 + omega * scaledT);
            }
            return (float) value;
        }
    }

    public static final TimeInterpolator SPRING_FAST = new SpringInterpolator(900f, 0.78f);
    public static final TimeInterpolator SPRING_EXPRESSIVE = new SpringInterpolator(480f, 0.66f);
    public static final TimeInterpolator SPRING_GENTLE = new SpringInterpolator(320f, 0.86f);

    /** Returns true when system Animator Duration Scale is 0 or Aurora motion is disabled. */
    public static boolean isReducedMotion(Context context, AuroraTokens.AuroraPalette palette) {
        if (palette != null && (palette.motionSpeedPct <= 0 || palette.motionIntensity == AuroraConfig.MOTION_OFF)) {
            return true;
        }
        if (context == null) return false;
        try {
            float scale = Settings.Global.getFloat(
                context.getContentResolver(), Settings.Global.ANIMATOR_DURATION_SCALE, 1.0f);
            return scale <= 0.01f;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Scales base duration by Aurora motion speed (150% = snappier/shorter, 50% = relaxed/longer). */
    public static long durationMs(Context context, AuroraTokens.AuroraPalette palette, long baseMs) {
        if (baseMs <= 0L || isReducedMotion(context, palette)) return 0L;
        int speed = palette == null ? 100 : palette.motionSpeedPct;
        if (speed <= 0) return 0L;
        return Math.max(60L, Math.round(baseMs * (100.0 / speed)));
    }

    /**
     * Attaches interruptible spring press micro-interaction (0.965x tactile press + bounce release)
     * without consuming the click event. Safe under rapid repeated taps.
     */
    public static void attachSpringPress(View view, AuroraTokens.AuroraPalette palette) {
        if (view == null) return;
        view.setOnTouchListener((v, event) -> {
            if (!v.isEnabled()) return false;
            int action = event.getActionMasked();
            if (isReducedMotion(v.getContext(), palette)) {
                if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    v.setScaleX(1f);
                    v.setScaleY(1f);
                }
                return false;
            }
            float pressScale = palette != null && palette.motionIntensity == AuroraConfig.MOTION_SUBTLE ? 0.985f : 0.965f;
            if (action == MotionEvent.ACTION_DOWN) {
                v.animate().cancel();
                v.animate()
                    .scaleX(pressScale)
                    .scaleY(pressScale)
                    .setDuration(durationMs(v.getContext(), palette, 95L))
                    .setInterpolator(SPRING_FAST)
                    .start();
            } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                v.animate().cancel();
                v.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(durationMs(v.getContext(), palette, 220L))
                    .setInterpolator(palette != null && palette.motionIntensity == AuroraConfig.MOTION_EXPRESSIVE
                        ? SPRING_EXPRESSIVE : SPRING_GENTLE)
                    .start();
            }
            return false;
        });
    }

    /** Crisp staggered upward + fade entrance for dashboard cards (capped stagger so lists stay instant). */
    public static void animateEntrance(View view, int index, AuroraTokens.AuroraPalette palette) {
        if (view == null) return;
        long dur = durationMs(view.getContext(), palette, 260L);
        if (dur <= 0L) {
            view.setAlpha(1f);
            view.setTranslationY(0f);
            return;
        }
        float offset = dp(view.getContext(), palette != null && palette.motionIntensity == AuroraConfig.MOTION_EXPRESSIVE ? 16 : 8);
        long delay = Math.min(index, 7) * Math.max(16L, durationMs(view.getContext(), palette, 28L));
        view.animate().cancel();
        view.setAlpha(0f);
        view.setTranslationY(offset);
        view.animate()
            .alpha(1f)
            .translationY(0f)
            .setStartDelay(delay)
            .setDuration(dur)
            .setInterpolator(SPRING_GENTLE)
            .start();
    }

    /**
     * Kinetic futuristic bottom-sheet spring slide-up entrance (translationY + subtle depth scale + alpha).
     * Honors reduced-motion immediately with zero delay.
     */
    public static void animateBottomSheetEnter(View sheet, AuroraTokens.AuroraPalette palette) {
        if (sheet == null) return;
        Context ctx = sheet.getContext();
        long dur = durationMs(ctx, palette, 320L);
        if (dur <= 0L) {
            sheet.setAlpha(1f);
            sheet.setTranslationY(0f);
            sheet.setScaleX(1f);
            sheet.setScaleY(1f);
            return;
        }
        sheet.animate().cancel();
        sheet.setAlpha(0f);
        sheet.setTranslationY(dp(ctx, 88));
        sheet.setScaleX(0.968f);
        sheet.setScaleY(0.968f);
        sheet.animate()
            .alpha(1f)
            .translationY(0f)
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(dur)
            .setInterpolator(palette != null && palette.motionIntensity == AuroraConfig.MOTION_SUBTLE
                ? SPRING_GENTLE : SPRING_EXPRESSIVE)
            .start();
    }

    /**
     * Smooth kinetic slide-down dismissal for Aurora Glass Bottom-Sheets. Safe against double taps.
     */
    public static void animateBottomSheetDismiss(Dialog dialog, View sheet, AuroraTokens.AuroraPalette palette) {
        if (dialog == null) return;
        if (sheet == null || !sheet.isAttachedToWindow()) {
            try { dialog.dismiss(); } catch (Throwable ignored) { }
            return;
        }
        long dur = durationMs(sheet.getContext(), palette, 165L);
        if (dur <= 0L) {
            try { dialog.dismiss(); } catch (Throwable ignored) { }
            return;
        }
        if (Boolean.TRUE.equals(sheet.getTag(0x58305201))) return;
        sheet.setTag(0x58305201, Boolean.TRUE);
        sheet.animate().cancel();
        sheet.animate()
            .alpha(0f)
            .translationY(dp(sheet.getContext(), 56))
            .scaleX(0.98f)
            .scaleY(0.98f)
            .setDuration(dur)
            .setInterpolator(SPRING_FAST)
            .withEndAction(() -> {
                try {
                    if (dialog.isShowing()) dialog.dismiss();
                } catch (Throwable ignored) { }
            })
            .start();
    }

    /**
     * Cascades up to {@code maxAnimated} child cards with a silky 22ms kinetic stagger on open or tab switch.
     */
    public static void animateStaggeredChildren(ViewGroup container, AuroraTokens.AuroraPalette palette, int maxAnimated) {
        if (container == null) return;
        int count = Math.min(container.getChildCount(), Math.max(0, maxAnimated));
        if (count == 0) return;
        Context ctx = container.getContext();
        long dur = durationMs(ctx, palette, 240L);
        if (dur <= 0L) return;
        float offset = dp(ctx, palette != null && palette.motionIntensity == AuroraConfig.MOTION_EXPRESSIVE ? 16 : 10);
        long stepMs = Math.max(14L, durationMs(ctx, palette, 22L));
        for (int i = 0; i < count; i++) {
            View child = container.getChildAt(i);
            if (child == null || child.getVisibility() != View.VISIBLE) continue;
            child.animate().cancel();
            child.setAlpha(0f);
            child.setTranslationY(offset);
            child.animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay(i * stepMs)
                .setDuration(dur)
                .setInterpolator(SPRING_GENTLE)
                .start();
        }
    }

    /**
     * Enables real hardware backdrop blur behind floating Aurora Bottom-Sheets on Android 12+ (API 31+)
     * via pure reflection (AnimalSniffer API 26 clean) guarded by {@link AuroraGraphics#isGpuBlurOperational()}.
     */
    public static void applyWindowBlurIfSupported(Window window, AuroraTokens.AuroraPalette palette, int radiusPx) {
        if (window == null || palette == null || Build.VERSION.SDK_INT < 31) return;
        if (radiusPx <= 0 || palette.blurDp <= 0 || !AuroraGraphics.isGpuBlurOperational()) return;
        try {
            window.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND);
            WindowManager.LayoutParams lp = window.getAttributes();
            if (lp != null) {
                Method setBlurBehind = WindowManager.LayoutParams.class.getMethod("setBlurBehindRadius", int.class);
                setBlurBehind.invoke(lp, radiusPx);
                window.setAttributes(lp);
            }
            Method setBgBlur = Window.class.getMethod("setBackgroundBlurRadius", int.class);
            setBgBlur.invoke(window, Math.max(12, radiusPx / 2));
        } catch (Throwable ignored) { }
    }

    /** Smooth interruptible container page transition (direction: +1 forward, -1 back, 0 fade). */
    public static void animatePageSwap(View outgoing, View incoming, int direction, AuroraTokens.AuroraPalette palette) {
        if (incoming == null) return;
        Context ctx = incoming.getContext();
        long dur = durationMs(ctx, palette, 210L);
        if (outgoing != null && outgoing != incoming) {
            outgoing.animate().cancel();
            outgoing.setVisibility(View.GONE);
            outgoing.setAlpha(1f);
            outgoing.setTranslationX(0f);
        }
        incoming.animate().cancel();
        incoming.setVisibility(View.VISIBLE);
        if (dur <= 0L) {
            incoming.setAlpha(1f);
            incoming.setTranslationX(0f);
            return;
        }
        float shift = direction == 0 ? 0f : dp(ctx, 18) * (direction > 0 ? 1f : -1f);
        incoming.setAlpha(0f);
        incoming.setTranslationX(shift);
        incoming.animate()
            .alpha(1f)
            .translationX(0f)
            .setDuration(dur)
            .setInterpolator(SPRING_GENTLE)
            .start();
    }

    /** Interruptible height + alpha expand/collapse animation (cancels prior animator cleanly). */
    public static void animateExpand(View view, boolean expand, AuroraTokens.AuroraPalette palette) {
        if (view == null) return;
        cancelTrackedAnimator(view);
        long dur = durationMs(view.getContext(), palette, 200L);
        if (dur <= 0L) {
            ViewGroup.LayoutParams lp = view.getLayoutParams();
            if (lp != null) {
                lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                view.setLayoutParams(lp);
            }
            view.setAlpha(expand ? 1f : 0f);
            view.setVisibility(expand ? View.VISIBLE : View.GONE);
            return;
        }
        if (expand) {
            view.setVisibility(View.VISIBLE);
            int widthSpec = View.MeasureSpec.makeMeasureSpec(
                view.getParent() instanceof View ? ((View) view.getParent()).getWidth() : 0,
                view.getParent() instanceof View && ((View) view.getParent()).getWidth() > 0
                    ? View.MeasureSpec.AT_MOST : View.MeasureSpec.UNSPECIFIED);
            view.measure(widthSpec, View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
            int targetH = Math.max(1, view.getMeasuredHeight());
            ValueAnimator va = ValueAnimator.ofInt(0, targetH);
            va.setDuration(dur);
            va.setInterpolator(SPRING_GENTLE);
            va.addUpdateListener(anim -> {
                ViewGroup.LayoutParams lp = view.getLayoutParams();
                if (lp != null) {
                    lp.height = (Integer) anim.getAnimatedValue();
                    view.setLayoutParams(lp);
                }
                view.setAlpha(anim.getAnimatedFraction());
            });
            va.addListener(new AnimatorListenerAdapter() {
                @Override public void onAnimationEnd(Animator animation) {
                    ViewGroup.LayoutParams lp = view.getLayoutParams();
                    if (lp != null) {
                        lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                        view.setLayoutParams(lp);
                    }
                    view.setAlpha(1f);
                    synchronized (ACTIVE_VIEW_ANIMS) {
                        if (ACTIVE_VIEW_ANIMS.get(view) == va) {
                            ACTIVE_VIEW_ANIMS.remove(view);
                        }
                    }
                }
            });
            synchronized (ACTIVE_VIEW_ANIMS) {
                ACTIVE_VIEW_ANIMS.put(view, va);
            }
            attachAutoCancelOnDetach(view, va);
            va.start();
        } else {
            int startH = view.getHeight();
            if (startH <= 0) {
                view.setVisibility(View.GONE);
                return;
            }
            ValueAnimator va = ValueAnimator.ofInt(startH, 0);
            va.setDuration(dur);
            va.setInterpolator(SPRING_FAST);
            va.addUpdateListener(anim -> {
                ViewGroup.LayoutParams lp = view.getLayoutParams();
                if (lp != null) {
                    lp.height = (Integer) anim.getAnimatedValue();
                    view.setLayoutParams(lp);
                }
                view.setAlpha(1f - anim.getAnimatedFraction());
            });
            va.addListener(new AnimatorListenerAdapter() {
                @Override public void onAnimationEnd(Animator animation) {
                    view.setVisibility(View.GONE);
                    ViewGroup.LayoutParams lp = view.getLayoutParams();
                    if (lp != null) {
                        lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                        view.setLayoutParams(lp);
                    }
                    view.setAlpha(1f);
                    synchronized (ACTIVE_VIEW_ANIMS) {
                        if (ACTIVE_VIEW_ANIMS.get(view) == va) {
                            ACTIVE_VIEW_ANIMS.remove(view);
                        }
                    }
                }
            });
            synchronized (ACTIVE_VIEW_ANIMS) {
                ACTIVE_VIEW_ANIMS.put(view, va);
            }
            attachAutoCancelOnDetach(view, va);
            va.start();
        }
    }

    private static void attachAutoCancelOnDetach(View view, ValueAnimator va) {
        final View.OnAttachStateChangeListener detachListener = new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View v) { }
            @Override public void onViewDetachedFromWindow(View v) {
                v.removeOnAttachStateChangeListener(this);
                synchronized (ACTIVE_VIEW_ANIMS) {
                    if (ACTIVE_VIEW_ANIMS.get(v) == va) {
                        ACTIVE_VIEW_ANIMS.remove(v);
                    }
                }
                va.cancel();
            }
        };
        view.addOnAttachStateChangeListener(detachListener);
        va.addListener(new AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(Animator animation) {
                view.removeOnAttachStateChangeListener(detachListener);
            }
            @Override public void onAnimationCancel(Animator animation) {
                view.removeOnAttachStateChangeListener(detachListener);
            }
        });
    }

    public static void cancelTrackedAnimator(View view) {
        if (view == null) return;
        ValueAnimator existing;
        synchronized (ACTIVE_VIEW_ANIMS) {
            existing = ACTIVE_VIEW_ANIMS.remove(view);
        }
        if (existing != null) existing.cancel();
    }

    public interface IntConsumer {
        void accept(int value);
    }

    public static ValueAnimator animateColor(int from, int to, long durMs, IntConsumer onUpdate) {
        if (durMs <= 0L || from == to) {
            if (onUpdate != null) onUpdate.accept(to);
            return null;
        }
        ValueAnimator va = ValueAnimator.ofObject(new ArgbEvaluator(), from, to);
        va.setDuration(durMs);
        va.setInterpolator(SPRING_GENTLE);
        va.addUpdateListener(a -> {
            if (onUpdate != null) onUpdate.accept((Integer) a.getAnimatedValue());
        });
        va.start();
        return va;
    }

    public static void hapticTick(View view, AuroraTokens.AuroraPalette palette) {
        if (view == null || (palette != null && !palette.haptics)) return;
        try {
            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
        } catch (Throwable ignored) { }
    }

    public static void hapticConfirm(View view, AuroraTokens.AuroraPalette palette) {
        if (view == null || (palette != null && !palette.haptics)) return;
        try {
            int code = Build.VERSION.SDK_INT >= 30 ? 16 /* CONFIRM */ : HapticFeedbackConstants.KEYBOARD_TAP;
            view.performHapticFeedback(code);
        } catch (Throwable ignored) { }
    }

    /**
     * Safely requests the highest refresh-rate {@link Display.Mode} matching the display's current
     * physical width and height (60/90/120/144 Hz) on the Settings window without root.
     */
    public static void applyHighRefreshRate(Window window, AuroraConfig config) {
        if (window == null || config == null) return;
        try {
            WindowManager.LayoutParams lp = window.getAttributes();
            if (!config.highRefreshRate) {
                if (lp.preferredDisplayModeId != 0) {
                    lp.preferredDisplayModeId = 0;
                    window.setAttributes(lp);
                }
                return;
            }
            Display display = resolveDisplay(window);
            if (display == null) return;
            Display.Mode current = display.getMode();
            Display.Mode[] modes = display.getSupportedModes();
            if (current == null || modes == null || modes.length == 0) return;
            Display.Mode best = current;
            for (Display.Mode m : modes) {
                if (m.getPhysicalWidth() == current.getPhysicalWidth()
                        && m.getPhysicalHeight() == current.getPhysicalHeight()
                        && m.getRefreshRate() > best.getRefreshRate() + 0.5f) {
                    best = m;
                }
            }
            if (lp.preferredDisplayModeId != best.getModeId()) {
                lp.preferredDisplayModeId = best.getModeId();
                window.setAttributes(lp);
            }
        } catch (Throwable ignored) { }
    }

    /** Returns the actual live display refresh rate in Hz for real diagnostics/About screens. */
    public static float detectRefreshRate(Context context) {
        if (context == null) return 60f;
        try {
            if (Build.VERSION.SDK_INT >= 30) {
                Object d = Context.class.getMethod("getDisplay").invoke(context);
                if (d instanceof Display) {
                    float rate = ((Display) d).getRefreshRate();
                    if (rate > 1f) return rate;
                }
            }
        } catch (Throwable ignored) { }
        try {
            WindowManager wm = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
            if (wm != null) {
                @SuppressWarnings("deprecation")
                Display d = wm.getDefaultDisplay();
                if (d != null && d.getRefreshRate() > 1f) return d.getRefreshRate();
            }
        } catch (Throwable ignored) { }
        return 60f;
    }

    /**
     * Installs safe edge-to-edge WindowInsets padding that ADDS base margins + responsive wide-screen
     * centering gutter on top of status bar, nav bar, display cutout, and IME insets (never wiped out
     * by {@code setFitsSystemWindows(true)}).
     */
    public static void applySafeSystemBarInsets(View target, int basePadHDp, int basePadTopDp,
            int basePadBottomDp, int maxContentWidthDp) {
        if (target == null) return;
        Context ctx = target.getContext();
        int baseH = dp(ctx, basePadHDp);
        int baseTop = dp(ctx, basePadTopDp);
        int baseBot = dp(ctx, basePadBottomDp);
        int maxW = maxContentWidthDp > 0 ? dp(ctx, maxContentWidthDp) : 0;

        int initialGutter = computeSideGutterPx(ctx, baseH, maxW);
        target.setFitsSystemWindows(false);
        target.setPadding(baseH + initialGutter, baseTop, baseH + initialGutter, baseBot);
        target.setOnApplyWindowInsetsListener((v, insets) -> {
            int l = 0, t = 0, r = 0, b = 0;
            try {
                if (Build.VERSION.SDK_INT >= 30) {
                    Class<?> typeCls = Class.forName("android.view.WindowInsets$Type");
                    int sysBars = (Integer) typeCls.getMethod("systemBars").invoke(null);
                    int cutout = (Integer) typeCls.getMethod("displayCutout").invoke(null);
                    int ime = (Integer) typeCls.getMethod("ime").invoke(null);
                    Object ins = insets.getClass().getMethod("getInsets", int.class)
                        .invoke(insets, sysBars | cutout | ime);
                    if (ins != null) {
                        l = ins.getClass().getField("left").getInt(ins);
                        t = ins.getClass().getField("top").getInt(ins);
                        r = ins.getClass().getField("right").getInt(ins);
                        b = ins.getClass().getField("bottom").getInt(ins);
                    }
                } else {
                    @SuppressWarnings("deprecation")
                    int sl = insets.getSystemWindowInsetLeft();
                    @SuppressWarnings("deprecation")
                    int st = insets.getSystemWindowInsetTop();
                    @SuppressWarnings("deprecation")
                    int sr = insets.getSystemWindowInsetRight();
                    @SuppressWarnings("deprecation")
                    int sb = insets.getSystemWindowInsetBottom();
                    l = sl; t = st; r = sr; b = sb;
                    if (Build.VERSION.SDK_INT >= 28) {
                        int[] safe = Api28Cutout.mergeSafeInsets(insets, l, t, r, b);
                        l = safe[0]; t = safe[1]; r = safe[2]; b = safe[3];
                    }
                }
            } catch (Throwable ignored) { }
            int gutter = computeSideGutterPx(v.getContext(), baseH + Math.max(l, r), maxW);
            v.setPadding(l + baseH + gutter, t + baseTop, r + baseH + gutter, b + baseBot);
            return insets;
        });
        if (target.isAttachedToWindow()) {
            target.requestApplyInsets();
        } else {
            target.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override
                public void onViewAttachedToWindow(View v) {
                    v.removeOnAttachStateChangeListener(this);
                    v.requestApplyInsets();
                }

                @Override
                public void onViewDetachedFromWindow(View v) { }
            });
        }
    }

    /** Resolves current window width across API 24–38 (WindowMetrics on API 30+ for foldables/multi-window/desktop). */
    public static int resolveWindowWidthPx(Context ctx) {
        if (ctx == null) return 0;
        if (Build.VERSION.SDK_INT >= 30) {
            try {
                WindowManager wm = (WindowManager) ctx.getSystemService(Context.WINDOW_SERVICE);
                if (wm != null) {
                    Object wmMetrics = WindowManager.class.getMethod("getCurrentWindowMetrics").invoke(wm);
                    if (wmMetrics != null) {
                        Object bounds = wmMetrics.getClass().getMethod("getBounds").invoke(wmMetrics);
                        if (bounds instanceof android.graphics.Rect) {
                            int w = ((android.graphics.Rect) bounds).width();
                            if (w > 0) return w;
                        }
                    }
                }
            } catch (Throwable ignored) { }
        }
        return ctx.getResources() != null ? ctx.getResources().getDisplayMetrics().widthPixels : 0;
    }

    public static int computeSideGutterPx(Context ctx, int existingSidePx, int maxContentWidthPx) {
        if (ctx == null || maxContentWidthPx <= 0) return 0;
        int screenW = resolveWindowWidthPx(ctx);
        int usable = screenW - existingSidePx * 2;
        return usable > maxContentWidthPx ? (usable - maxContentWidthPx) / 2 : 0;
    }

    /**
     * Resolves a readable navigation bar color across API 24–38.
     * On API 24–25 (Android 7.0–7.1), light navigation bar icon tinting does not exist, so light
     * themes use a dark high-contrast navigation bar to prevent invisible white-on-white buttons.
     */
    public static int resolveCompatNavBarColor(int paletteBgBottom, boolean darkPalette, int sdkInt) {
        if (!darkPalette && sdkInt > 0 && sdkInt < 26) {
            return 0xFF0A0D16;
        }
        return paletteBgBottom;
    }

    /**
     * Resolves a safe {@code layoutInDisplayCutoutMode} value across API 24–38.
     * Android 15–18 (API 35–38) enforced edge-to-edge rejects {@code SHORT_EDGES} (1) on non-floating
     * windows with {@link IllegalArgumentException}; {@code ALWAYS} (3) is required on API 30+.
     */
    public static int resolveCutoutMode(int sdkInt) {
        if (sdkInt >= 30) return 3; // LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
        if (sdkInt >= 28) return 1; // LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        return 0; // LAYOUT_IN_DISPLAY_CUTOUT_MODE_DEFAULT
    }

    /** Applies polished edge-to-edge system bar styling matching {@code palette} across API 24–38. */
    public static void applyWindowChrome(Window window, AuroraTokens.AuroraPalette palette, AuroraConfig config) {
        if (window == null || palette == null) return;
        try {
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS
                | WindowManager.LayoutParams.FLAG_TRANSLUCENT_NAVIGATION);
            window.setStatusBarColor(palette.bgTop);
            window.setNavigationBarColor(resolveCompatNavBarColor(palette.bgBottom, palette.dark, Build.VERSION.SDK_INT));
            if (Build.VERSION.SDK_INT >= 29) {
                try {
                    Window.class.getMethod("setNavigationBarContrastEnforced", boolean.class)
                        .invoke(window, Boolean.FALSE);
                } catch (Throwable ignored) { }
            }
            if (Build.VERSION.SDK_INT >= 28) {
                try {
                    Api28Cutout.applyCutoutMode(window, resolveCutoutMode(Build.VERSION.SDK_INT));
                } catch (Throwable ignored) { }
            }
            View decor = window.getDecorView();
            if (decor != null) {
                if (Build.VERSION.SDK_INT >= 30) {
                    applyLightBarsApi30(window, !palette.dark);
                } else {
                    @SuppressWarnings("deprecation")
                    int flags = decor.getSystemUiVisibility();
                    // View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR (0x10) was added in API 26.
                    int lightNavFlag = Build.VERSION.SDK_INT >= 26 ? 0x00000010 : 0;
                    if (!palette.dark) {
                        flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | lightNavFlag;
                    } else {
                        flags &= ~(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | lightNavFlag);
                    }
                    decor.setSystemUiVisibility(flags);
                }
            }
            applyHighRefreshRate(window, config);
        } catch (Throwable ignored) { }
    }

    /** Outlined API 28+ display cutout helpers to keep API 24–27 class verification clean. */
    private static final class Api28Cutout {
        private Api28Cutout() { }

        static void applyCutoutMode(Window window, int mode) {
            WindowManager.LayoutParams lp = window.getAttributes();
            if (lp != null) {
                lp.layoutInDisplayCutoutMode = mode;
                window.setAttributes(lp);
            }
        }

        static int[] mergeSafeInsets(android.view.WindowInsets insets, int l, int t, int r, int b) {
            android.view.DisplayCutout cutout = insets.getDisplayCutout();
            if (cutout != null) {
                l = Math.max(l, cutout.getSafeInsetLeft());
                t = Math.max(t, cutout.getSafeInsetTop());
                r = Math.max(r, cutout.getSafeInsetRight());
                b = Math.max(b, cutout.getSafeInsetBottom());
            }
            return new int[] { l, t, r, b };
        }
    }

    private static void applyLightBarsApi30(Window window, boolean lightIcons) {
        try {
            Object controller = Window.class.getMethod("getInsetsController").invoke(window);
            if (controller != null) {
                int mask = 8 | 16; // APPEARANCE_LIGHT_STATUS_BARS | APPEARANCE_LIGHT_NAVIGATION_BARS
                int value = lightIcons ? mask : 0;
                Method m = controller.getClass().getMethod("setSystemBarsAppearance", int.class, int.class);
                m.invoke(controller, value, mask);
            }
        } catch (Throwable ignored) { }
    }

    private static Display resolveDisplay(Window window) {
        try {
            if (Build.VERSION.SDK_INT >= 30) {
                Object d = Context.class.getMethod("getDisplay").invoke(window.getContext());
                if (d instanceof Display) return (Display) d;
            }
        } catch (Throwable ignored) { }
        try {
            WindowManager wm = window.getWindowManager();
            if (wm != null) {
                @SuppressWarnings("deprecation")
                Display d = wm.getDefaultDisplay();
                return d;
            }
        } catch (Throwable ignored) { }
        return null;
    }

    public static int dp(Context ctx, float dp) {
        if (ctx == null || ctx.getResources() == null) return Math.round(dp * 3f);
        return Math.round(dp * ctx.getResources().getDisplayMetrics().density);
    }

    public static int blendAlpha(int color, float alphaFraction) {
        int a = Math.max(0, Math.min(255, Math.round(Color.alpha(color) * alphaFraction)));
        return (a << 24) | (color & 0x00FFFFFF);
    }

    /**
     * Terminates the current host process without triggering Breakpad/Crashpad main-thread ANRs
     * (dispatches {@code Os.kill(myPid, SIGKILL)} on a daemon thread, inspired by
     * SysAdminDoc/HushFacebook@08dce2f5, GPL-3.0).
     */
    public static void killProcessCleanly() {
        killProcessCleanly(0L);
    }

    private static void killProcessCleanly(final long delayMs) {
        Runnable terminate = () -> {
            if (delayMs > 0L) {
                try { Thread.sleep(delayMs); } catch (InterruptedException ignored) { }
            }
            try {
                android.system.Os.kill(android.os.Process.myPid(), android.system.OsConstants.SIGKILL);
            } catch (Throwable ignored) { }
            try {
                android.os.Process.killProcess(android.os.Process.myPid());
            } catch (Throwable ignored) { }
        };
        try {
            Thread killer = new Thread(terminate, "aurora-clean-kill");
            killer.setDaemon(true);
            killer.start();
        } catch (Throwable oom) {
            terminate.run();
        }
    }

    /** Relaunches the current application's launcher intent cleanly and terminates the old process. */
    public static void restartAppCleanly(Context context) {
        if (context == null) {
            killProcessCleanly();
            return;
        }
        boolean launched = false;
        try {
            Context app = context.getApplicationContext();
            if (app == null) app = context;
            android.content.Intent launch = app.getPackageManager()
                .getLaunchIntentForPackage(app.getPackageName());
            if (launch != null) {
                android.content.Intent restartIntent = launch.getComponent() != null
                    ? android.content.Intent.makeRestartActivityTask(launch.getComponent())
                    : launch.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK
                        | android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK);
                if (context instanceof android.app.Activity) {
                    android.app.Activity act = (android.app.Activity) context;
                    act.startActivity(restartIntent);
                    act.finishAffinity();
                } else {
                    app.startActivity(restartIntent);
                }
                launched = true;
            }
        } catch (Throwable ignored) { }
        killProcessCleanly(launched ? 120L : 0L);
    }
}
