package app.template.extension.zalo.ui;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.TimeInterpolator;
import android.animation.ValueAnimator;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.Interpolator;
import android.view.animation.OvershootInterpolator;
import android.view.animation.PathInterpolator;

/**
 * Shared motion tokens, easing curves, velocity-settling math, and panel transitions
 * for Zen UI surfaces and custom overlays.
 */
// [Antigravity 2026-12-07] Unified motion framework
public final class ZenMotion {
    public static final long ENTER_MS = 300L;
    public static final int FOLD_ENTER_MS = 340;
    public static final int EXIT_MS = 230;
    public static final int RETURN_MS = 170;
    public static final long EXPAND_MS = 220L;
    public static final long POPUP_BOUNCE_MS = 360L;

    private ZenMotion() {}

    public static Interpolator slideEnter() {
        return new PathInterpolator(0.20f, 0.56f, 0.30f, 1f);
    }

    public static Interpolator slideExit() {
        return new PathInterpolator(0.40f, 0f, 1f, 1f);
    }

    public static Interpolator standard() {
        return new PathInterpolator(0.40f, 0f, 0.20f, 1f);
    }

    public static Interpolator decelerate() {
        return new DecelerateInterpolator();
    }

    public static Interpolator bounce() {
        return new OvershootInterpolator();
    }

    /** Smooth cubic Hermite curve starting at {@code slope} without overshooting. */
    public static TimeInterpolator releaseHermite(float slope) {
        return t -> t * (t * (3f - 2f * t) + slope * (1f - t) * (1f - t));
    }

    public static boolean enabled() {
        return ValueAnimator.areAnimatorsEnabled();
    }

    public static float lerp(float start, float end, float fraction) {
        return start + (end - start) * fraction;
    }

    public static int lerpInt(int start, int end, float fraction) {
        return Math.round(start + (end - start) * fraction);
    }

    public static int settleDurationMs(float distancePx, float speedPxPerSec,
            int containerWidthPx, int maxDurationMs) {
        float absDist = Math.abs(distancePx);
        if (absDist < 1f) return 0;
        int safeMax = Math.max(95, maxDurationMs);
        float towardTarget = Math.max(0f, speedPxPerSec * Math.signum(distancePx));
        float nominalSpeed = Math.max(1, containerWidthPx) * 1000f / safeMax;
        int duration = Math.round(1000f * absDist / Math.max(nominalSpeed, towardTarget));
        return Math.max(95, Math.min(safeMax, duration));
    }

    public static float releaseSlope(float distancePx, float speedPxPerSec, int durationMs) {
        float absDist = Math.abs(distancePx);
        if (absDist < 1f || durationMs <= 0) return 0f;
        float towardTarget = Math.max(0f, speedPxPerSec * Math.signum(distancePx));
        return Math.min(2.6f, towardTarget * durationMs / (1000f * absDist));
    }

    /** Animates horizontal panel entrance/exit with synchronized alpha and optional backdrop scrim. */
    public static ValueAnimator slideHorizontalFade(View target,
            float fromTx, float toTx,
            float fromAlpha, float toAlpha,
            View scrim, float fromScrimAlpha, float toScrimAlpha,
            long durationMs, TimeInterpolator interpolator,
            Runnable onEnd) {
        if (target == null) {
            if (onEnd != null) onEnd.run();
            return null;
        }
        if (!enabled() || durationMs <= 0L) {
            target.setTranslationX(toTx);
            target.setAlpha(toAlpha);
            if (scrim != null) scrim.setAlpha(toScrimAlpha);
            if (onEnd != null) onEnd.run();
            return null;
        }
        target.setTranslationX(fromTx);
        target.setAlpha(fromAlpha);
        if (scrim != null) scrim.setAlpha(fromScrimAlpha);

        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(durationMs);
        if (interpolator != null) animator.setInterpolator(interpolator);
        animator.addUpdateListener(anim -> {
            float fraction = (float) anim.getAnimatedValue();
            target.setTranslationX(lerp(fromTx, toTx, fraction));
            target.setAlpha(lerp(fromAlpha, toAlpha, fraction));
            if (scrim != null) scrim.setAlpha(lerp(fromScrimAlpha, toScrimAlpha, fraction));
        });
        animator.addListener(new AnimatorListenerAdapter() {
            private boolean cancelled;

            @Override public void onAnimationCancel(Animator animation) {
                cancelled = true;
            }

            @Override public void onAnimationEnd(Animator animation) {
                if (cancelled) return;
                target.setTranslationX(toTx);
                target.setAlpha(toAlpha);
                if (scrim != null) scrim.setAlpha(toScrimAlpha);
                if (onEnd != null) onEnd.run();
            }
        });
        animator.start();
        return animator;
    }

    public static void cancel(ValueAnimator animator) {
        if (animator != null) animator.cancel();
    }

    public static void snapSlideReset(View view) {
        if (view == null) return;
        view.clearAnimation();
        view.animate().cancel();
        view.setTranslationX(0f);
        view.setAlpha(1f);
    }
}
