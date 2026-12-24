package com.zboard.extension.motion;

import android.animation.ValueAnimator;
import android.graphics.RuntimeShader;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.animation.LinearInterpolator;

import androidx.annotation.RequiresApi;

import com.zboard.extension.config.ZBoardConfig;

import java.util.WeakHashMap;

/**
 * Cancel-safe analytical damped harmonic oscillator & O-Haptics controller.
 * Uses pure Android framework ValueAnimator — zero androidx.dynamicanimation dependency.
 */
public final class ZBoardMotionController {
    private static final WeakHashMap<View, ValueAnimator> ACTIVE_ANIMATORS = new WeakHashMap<>();

    private ZBoardMotionController() {}

    public static void animateKeyScale(View view, boolean pressed, ZBoardConfig.MotionPreset preset) {
        if (view == null) return;
        cancelFor(view);

        final float target = pressed ? 0.92f : 1.0f;
        final float start = view.getScaleX();

        final float k;
        final float zeta;
        final long durationMs;
        if (preset == ZBoardConfig.MotionPreset.ZBOARD_LIQUID) {
            k = 620f;
            zeta = 0.64f;
            durationMs = 320L;
        } else if (preset == ZBoardConfig.MotionPreset.CLASSIC_FLAT) {
            k = 1500f;
            zeta = 1.0f;
            durationMs = 90L;
        } else {
            k = 820f;
            zeta = 0.74f;
            durationMs = 250L;
        }

        final float safeZeta = Math.max(0.55f, zeta);
        final float omegaN = (float) Math.sqrt(k);
        final float delta = target - start;

        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(durationMs);
        animator.setInterpolator(new LinearInterpolator());
        animator.addUpdateListener(anim -> {
            float t = anim.getAnimatedFraction() * (durationMs / 1000f);
            float progress = evalDampedSpring(t, omegaN, safeZeta);
            float scale = start + delta * progress;
            view.setScaleX(scale);
            view.setScaleY(scale);
        });
        ACTIVE_ANIMATORS.put(view, animator);
        animator.start();
    }

    public static void cancelFor(View view) {
        ValueAnimator existing = ACTIVE_ANIMATORS.remove(view);
        if (existing != null) {
            existing.cancel();
        }
    }

    public static void performTick(View view, Vibrator vibrator, boolean oHapticsEnabled) {
        if (view == null) return;
        if (oHapticsEnabled && vibrator != null && vibrator.hasVibrator() && Build.VERSION.SDK_INT >= 29) {
            vibrator.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK));
        } else {
            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
        }
    }

    private static float evalDampedSpring(float t, float omegaN, float zeta) {
        if (zeta >= 1.0f) {
            float decay = (float) Math.exp(-omegaN * t);
            return 1f - decay * (1f + omegaN * t);
        }
        float omegaD = (float) (omegaN * Math.sqrt(1f - zeta * zeta));
        float decay = (float) Math.exp(-zeta * omegaN * t);
        return (float) (1f - decay * (Math.cos(omegaD * t) + (zeta / Math.sqrt(1f - zeta * zeta)) * Math.sin(omegaD * t)));
    }

    /**
     * Isolated AGSL RuntimeShader wrapper so Android 10-12 ART verification never crashes.
     */
    @RequiresApi(33)
    public static final class AgslBridge {
        private AgslBridge() {}

        public static RuntimeShader createSpotlightShader(String agslSource) {
            return new RuntimeShader(agslSource);
        }
    }
}
