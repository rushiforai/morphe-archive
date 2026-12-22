package me.toidicakhia.extension.tdtu.m3e;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.TimeInterpolator;
import android.animation.ValueAnimator;
import android.annotation.TargetApi;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.view.MotionEvent;
import android.view.View;

import java.util.List;

/**
 * Pure-Android Material 3 Expressive spring physics engine using an exact damped harmonic
 * oscillator interpolator, tactile press scale/corner morphing, and staggered entrance helpers.
 */
public final class M3eMotion {

    /**
     * Updated by the host when user toggles expressive motion in TDTU Patches settings.
     */
    public static volatile boolean expressiveMotionEnabled = true;

    public interface FloatConsumer {
        void accept(float value);
    }

    private M3eMotion() {
    }

    public static boolean areAnimationsEnabled() {
        if (!expressiveMotionEnabled) {
            return false;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            try {
                return Api26AnimatorCheck.areAnimatorsEnabled();
            } catch (Throwable ignored) {
                return true;
            }
        }
        return true;
    }

    @TargetApi(Build.VERSION_CODES.O)
    private static final class Api26AnimatorCheck {
        static boolean areAnimatorsEnabled() {
            return ValueAnimator.areAnimatorsEnabled();
        }
    }

    /**
     * Exact damped harmonic oscillator interpolator matching Material 3 Expressive spring
     * physics ({@code dampingRatio} zeta and {@code stiffness} k with unit mass).
     */
    public static TimeInterpolator createSpringInterpolator(final float dampingRatio, final float stiffness) {
        final float zeta = Math.max(0.15f, dampingRatio);
        final float k = Math.max(50f, stiffness);
        final float wn = (float) Math.sqrt(k);
        // Physical settle horizon mapped to normalized input [0, 1].
        final float settleTime;
        if (zeta < 1.0f) {
            settleTime = Math.max(0.28f, Math.min(1.2f, 4.6f / (zeta * wn)));
        } else {
            settleTime = Math.max(0.22f, Math.min(1.0f, 5.8f / wn));
        }

        return input -> {
            if (input <= 0f) {
                return 0f;
            }
            if (input >= 1f) {
                return 1f;
            }
            double t = input * settleTime;
            double value;
            if (zeta < 0.999f) {
                double wd = wn * Math.sqrt(1.0 - zeta * zeta);
                double env = Math.exp(-zeta * wn * t);
                double coeff = (zeta * wn) / wd;
                value = 1.0 - env * (Math.cos(wd * t) + coeff * Math.sin(wd * t));
            } else if (zeta > 1.001f) {
                double root = Math.sqrt(zeta * zeta - 1.0);
                double r1 = -wn * (zeta - root);
                double r2 = -wn * (zeta + root);
                double c1 = r2 / (r2 - r1);
                double c2 = -r1 / (r2 - r1);
                value = 1.0 - (c1 * Math.exp(r1 * t) + c2 * Math.exp(r2 * t));
            } else {
                double env = Math.exp(-wn * t);
                value = 1.0 - env * (1.0 + wn * t);
            }
            return (float) value;
        };
    }

    public static TimeInterpolator defaultSpatial() {
        return createSpringInterpolator(0.68f, 700f);
    }

    public static TimeInterpolator fastSpatial() {
        return createSpringInterpolator(0.65f, 1400f);
    }

    public static TimeInterpolator slowSpatial() {
        return createSpringInterpolator(0.72f, 350f);
    }

    public static TimeInterpolator defaultEffects() {
        return createSpringInterpolator(1.0f, 1600f);
    }

    public static TimeInterpolator expressiveSpatial() {
        return createSpringInterpolator(0.62f, 620f);
    }

    public static TimeInterpolator bouncyFab() {
        return createSpringInterpolator(0.58f, 550f);
    }

    public static ValueAnimator animateFloat(
            float from,
            float to,
            long durationMs,
            TimeInterpolator interp,
            final FloatConsumer onUpdate,
            final Runnable onEnd
    ) {
        if (!areAnimationsEnabled() || durationMs <= 0L) {
            if (onUpdate != null) {
                onUpdate.accept(to);
            }
            if (onEnd != null) {
                onEnd.run();
            }
            return null;
        }
        ValueAnimator animator = ValueAnimator.ofFloat(from, to);
        animator.setDuration(durationMs);
        animator.setInterpolator(interp != null ? interp : defaultSpatial());
        if (onUpdate != null) {
            animator.addUpdateListener(a -> onUpdate.accept((float) a.getAnimatedValue()));
        }
        if (onEnd != null) {
            animator.addListener(new AnimatorListenerAdapter() {
                private boolean cancelled;

                @Override
                public void onAnimationCancel(Animator animation) {
                    cancelled = true;
                }

                @Override
                public void onAnimationEnd(Animator animation) {
                    if (!cancelled) {
                        onEnd.run();
                    }
                }
            });
        }
        animator.start();
        return animator;
    }

    public static void attachSpringPress(final View view, final float pressedScale) {
        if (view == null) {
            return;
        }
        view.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) {
            }

            @Override
            public void onViewDetachedFromWindow(View v) {
                v.animate().cancel();
                v.setScaleX(1f);
                v.setScaleY(1f);
            }
        });
        view.setOnTouchListener((v, event) -> {
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                if (areAnimationsEnabled()) {
                    v.animate()
                            .scaleX(pressedScale)
                            .scaleY(pressedScale)
                            .setDuration(140L)
                            .setInterpolator(fastSpatial())
                            .start();
                } else {
                    v.setScaleX(pressedScale);
                    v.setScaleY(pressedScale);
                }
            } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                if (areAnimationsEnabled()) {
                    v.animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .setDuration(300L)
                            .setInterpolator(defaultSpatial())
                            .start();
                } else {
                    v.setScaleX(1f);
                    v.setScaleY(1f);
                }
            }
            return false;
        });
    }

    public static void attachSpringCornerMorph(
            final View view,
            final GradientDrawable bg,
            final float restRadiusPx,
            final float pressedRadiusPx,
            final float pressedScale
    ) {
        if (view == null || bg == null) {
            return;
        }
        final float[] currentRadius = new float[]{restRadiusPx};
        final ValueAnimator[] active = new ValueAnimator[1];
        view.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) {
            }

            @Override
            public void onViewDetachedFromWindow(View v) {
                v.animate().cancel();
                v.setScaleX(1f);
                v.setScaleY(1f);
                if (active[0] != null) {
                    active[0].cancel();
                    active[0] = null;
                }
                currentRadius[0] = restRadiusPx;
                bg.setCornerRadius(Math.max(0f, restRadiusPx));
            }
        });
        view.setOnTouchListener((v, event) -> {
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                if (active[0] != null) {
                    active[0].cancel();
                }
                if (areAnimationsEnabled()) {
                    v.animate()
                            .scaleX(pressedScale)
                            .scaleY(pressedScale)
                            .setDuration(150L)
                            .setInterpolator(fastSpatial())
                            .start();
                    active[0] = animateFloat(currentRadius[0], pressedRadiusPx, 170L, fastSpatial(), r -> {
                        currentRadius[0] = r;
                        bg.setCornerRadius(Math.max(0f, r));
                    }, null);
                } else {
                    v.setScaleX(pressedScale);
                    v.setScaleY(pressedScale);
                    currentRadius[0] = pressedRadiusPx;
                    bg.setCornerRadius(Math.max(0f, pressedRadiusPx));
                }
            } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                if (active[0] != null) {
                    active[0].cancel();
                }
                if (areAnimationsEnabled()) {
                    v.animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .setDuration(320L)
                            .setInterpolator(defaultSpatial())
                            .start();
                    active[0] = animateFloat(currentRadius[0], restRadiusPx, 320L, defaultSpatial(), r -> {
                        currentRadius[0] = r;
                        bg.setCornerRadius(Math.max(0f, r));
                    }, null);
                } else {
                    v.setScaleX(1f);
                    v.setScaleY(1f);
                    currentRadius[0] = restRadiusPx;
                    bg.setCornerRadius(Math.max(0f, restRadiusPx));
                }
            }
            return false;
        });
    }

    public static void staggerEntrance(List<View> views, long startDelayMs, long staggerMs) {
        if (views == null || views.isEmpty()) {
            return;
        }
        if (!areAnimationsEnabled()) {
            for (int i = 0; i < views.size(); i++) {
                View v = views.get(i);
                if (v != null) {
                    v.setAlpha(1f);
                    v.setTranslationY(0f);
                    v.setScaleX(1f);
                    v.setScaleY(1f);
                }
            }
            return;
        }
        TimeInterpolator spatial = defaultSpatial();
        for (int i = 0; i < views.size(); i++) {
            View v = views.get(i);
            if (v == null) {
                continue;
            }
            float density = v.getResources() != null ? v.getResources().getDisplayMetrics().density : 1f;
            long delay = Math.max(0L, startDelayMs + i * staggerMs);
            v.animate().cancel();
            v.setAlpha(0f);
            v.setTranslationY(18f * density);
            v.setScaleX(0.96f);
            v.setScaleY(0.96f);
            v.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .scaleX(1f)
                    .scaleY(1f)
                    .setStartDelay(delay)
                    .setDuration(360L)
                    .setInterpolator(spatial)
                    .start();
        }
    }

    /**
     * GPU-composited horizontal shared-axis transition ({@code direction}: {@code +1} right-to-left,
     * {@code -1} left-to-right). Cancels prior animators, snaps cleanly when animations are disabled,
     * and hides {@code outgoing} while resetting {@code translationX=0, alpha=1} on end/cancel.
     */
    public static void animateSharedAxisX(
            final View incoming,
            final View outgoing,
            int direction,
            long durationMs
    ) {
        if (incoming == null && outgoing == null) {
            return;
        }
        if (incoming != null) {
            incoming.animate().setListener(null).cancel();
        }
        if (outgoing != null && outgoing != incoming) {
            outgoing.animate().setListener(null).cancel();
        }
        if (!areAnimationsEnabled() || durationMs <= 0L) {
            if (outgoing != null && outgoing != incoming) {
                outgoing.setVisibility(View.GONE);
                outgoing.setTranslationX(0f);
                outgoing.setAlpha(1f);
            }
            if (incoming != null) {
                incoming.setVisibility(View.VISIBLE);
                incoming.setTranslationX(0f);
                incoming.setAlpha(1f);
            }
            return;
        }
        int dir = direction >= 0 ? 1 : -1;
        View metricHost = incoming != null ? incoming : outgoing;
        float density = metricHost.getResources() != null
                ? metricHost.getResources().getDisplayMetrics().density
                : 1f;
        float shiftPx = 28f * density;

        if (outgoing != null && outgoing != incoming) {
            outgoing.animate()
                    .translationX(-dir * shiftPx)
                    .alpha(0f)
                    .setDuration(Math.max(120L, Math.round(durationMs * 0.72f)))
                    .setInterpolator(defaultEffects())
                    .setListener(new AnimatorListenerAdapter() {
                        private boolean done;

                        private void finish() {
                            if (done) {
                                return;
                            }
                            done = true;
                            outgoing.setVisibility(View.GONE);
                            outgoing.setTranslationX(0f);
                            outgoing.setAlpha(1f);
                            outgoing.animate().setListener(null);
                        }

                        @Override
                        public void onAnimationCancel(Animator animation) {
                            finish();
                        }

                        @Override
                        public void onAnimationEnd(Animator animation) {
                            finish();
                        }
                    })
                    .start();
        }

        if (incoming != null) {
            incoming.setVisibility(View.VISIBLE);
            incoming.setTranslationX(dir * shiftPx);
            incoming.setAlpha(0f);
            incoming.animate()
                    .translationX(0f)
                    .alpha(1f)
                    .setDuration(durationMs)
                    .setInterpolator(expressiveSpatial())
                    .setListener(new AnimatorListenerAdapter() {
                        private boolean done;

                        private void finish() {
                            if (done) {
                                return;
                            }
                            done = true;
                            incoming.setTranslationX(0f);
                            incoming.setAlpha(1f);
                            incoming.animate().setListener(null);
                        }

                        @Override
                        public void onAnimationCancel(Animator animation) {
                            finish();
                        }

                        @Override
                        public void onAnimationEnd(Animator animation) {
                            finish();
                        }
                    })
                    .start();
        }
    }

    /**
     * Smooth spring slide + fade reveal/hide ({@code 220ms} in, {@code 160ms} out).
     * Cancels prior animators and snaps cleanly when animations are disabled.
     */
    public static void animateReveal(
            final View view,
            boolean show,
            float slideDp,
            final Runnable onHidden
    ) {
        if (view == null) {
            if (!show && onHidden != null) {
                onHidden.run();
            }
            return;
        }
        view.animate().setListener(null).cancel();
        float density = view.getResources() != null
                ? view.getResources().getDisplayMetrics().density
                : 1f;
        float slidePx = slideDp * density;

        if (!areAnimationsEnabled()) {
            view.setTranslationY(0f);
            view.setAlpha(1f);
            view.setVisibility(show ? View.VISIBLE : View.GONE);
            if (!show && onHidden != null) {
                onHidden.run();
            }
            return;
        }

        if (show) {
            if (view.getVisibility() != View.VISIBLE) {
                view.setAlpha(0f);
                view.setTranslationY(slidePx);
                view.setVisibility(View.VISIBLE);
            }
            view.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(220L)
                    .setInterpolator(defaultSpatial())
                    .setListener(new AnimatorListenerAdapter() {
                        private boolean done;

                        private void finish() {
                            if (done) {
                                return;
                            }
                            done = true;
                            view.setAlpha(1f);
                            view.setTranslationY(0f);
                            view.animate().setListener(null);
                        }

                        @Override
                        public void onAnimationCancel(Animator animation) {
                            finish();
                        }

                        @Override
                        public void onAnimationEnd(Animator animation) {
                            finish();
                        }
                    })
                    .start();
        } else {
            if (view.getVisibility() == View.GONE) {
                view.setTranslationY(0f);
                view.setAlpha(1f);
                if (onHidden != null) {
                    onHidden.run();
                }
                return;
            }
            view.animate()
                    .alpha(0f)
                    .translationY(slidePx)
                    .setDuration(160L)
                    .setInterpolator(defaultEffects())
                    .setListener(new AnimatorListenerAdapter() {
                        private boolean done;

                        private void finish() {
                            if (done) {
                                return;
                            }
                            done = true;
                            view.setVisibility(View.GONE);
                            view.setTranslationY(0f);
                            view.setAlpha(1f);
                            view.animate().setListener(null);
                            if (onHidden != null) {
                                onHidden.run();
                            }
                        }

                        @Override
                        public void onAnimationCancel(Animator animation) {
                            finish();
                        }

                        @Override
                        public void onAnimationEnd(Animator animation) {
                            finish();
                        }
                    })
                    .start();
        }
    }

    /**
     * Subtle tactile {@code -4dp} spring hop when re-tapping an active tab or confirming an action.
     */
    public static void animateIconHop(final View view) {
        if (view == null) {
            return;
        }
        view.animate().setListener(null).cancel();
        if (!areAnimationsEnabled()) {
            view.setTranslationY(0f);
            view.setScaleX(1f);
            view.setScaleY(1f);
            return;
        }
        float density = view.getResources() != null
                ? view.getResources().getDisplayMetrics().density
                : 1f;
        float hopPx = -4f * density;
        view.animate()
                .translationY(hopPx)
                .scaleX(1.08f)
                .scaleY(1.08f)
                .setDuration(95L)
                .setInterpolator(fastSpatial())
                .setListener(new AnimatorListenerAdapter() {
                    private boolean cancelled;

                    @Override
                    public void onAnimationCancel(Animator animation) {
                        cancelled = true;
                        view.setTranslationY(0f);
                        view.setScaleX(1f);
                        view.setScaleY(1f);
                        view.animate().setListener(null);
                    }

                    @Override
                    public void onAnimationEnd(Animator animation) {
                        if (cancelled) {
                            return;
                        }
                        view.animate()
                                .translationY(0f)
                                .scaleX(1f)
                                .scaleY(1f)
                                .setDuration(240L)
                                .setInterpolator(bouncyFab())
                                .setListener(new AnimatorListenerAdapter() {
                                    private boolean done;

                                    private void finish() {
                                        if (done) {
                                            return;
                                        }
                                        done = true;
                                        view.setTranslationY(0f);
                                        view.setScaleX(1f);
                                        view.setScaleY(1f);
                                        view.animate().setListener(null);
                                    }

                                    @Override
                                    public void onAnimationCancel(Animator animation) {
                                        finish();
                                    }

                                    @Override
                                    public void onAnimationEnd(Animator animation) {
                                        finish();
                                    }
                                })
                                .start();
                    }
                })
                .start();
    }
}
