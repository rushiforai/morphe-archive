package dev.electroundead.gboardvoice;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;
import android.view.View;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.WeakHashMap;

/**
 * Compatibility bridge allowing GboardSamsung's Keys Cafe keycap color effects to render on top
 * of Liquid Glass keycaps without replacing GboardLiquidGlassKeyDrawable as the SoftKeyView
 * background (preserving Goo, Lens, Jelly, Tilt-Light, and key reconciliation).
 */
public final class LiquidGlassKeyEffectsBridge {
    private static final long DURATION_MS = 460L;
    private static final String LIQUID_GLASS_KEY_DRAWABLE_SUFFIX = ".GboardLiquidGlassKeyDrawable";
    private static final String KEY_CAP_EFFECT_DRAWABLE_CLASS =
            "dev.jason.gboardpatches.extension.keyeffects.GboardKeyCapEffectDrawable";

    private static final WeakHashMap<View, KeyEffectState> ACTIVE_EFFECTS = new WeakHashMap<>();
    private static WeakReference<View> pendingTarget = new WeakReference<>(null);

    private static final Paint PAINT = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Path CLIP_PATH = new Path();

    private static volatile boolean glassReflectionAttempted;
    private static Field softKeyViewField;
    private static Field capField;
    private static Field hiddenField;
    private static Method resolveCornerRadiusMethod;

    private static volatile boolean effectsReflectionAttempted;
    private static Method drawKeyColorEffectMethod;

    private static final class KeyEffectState {
        boolean active;
        int mode;
        int c1;
        int c2;
        float alphaScale;
        long startMs;
        long seed;
    }

    private LiquidGlassKeyEffectsBridge() {
    }

    /**
     * Called from GboardKeyEffectsRuntime.ensureKeyCapDrawable(View, boolean).
     * When the target View currently uses GboardLiquidGlassKeyDrawable as its background,
     * captures the target for triggerPending(...) and returns true so ensureKeyCapDrawable
     * does NOT overwrite the Liquid Glass background.
     */
    public static boolean captureIfLiquidGlass(View target) {
        if (target == null) {
            return false;
        }
        Drawable bg = target.getBackground();
        if (bg != null && bg.getClass().getName().endsWith(LIQUID_GLASS_KEY_DRAWABLE_SUFFIX)) {
            pendingTarget = new WeakReference<>(target);
            return true;
        }
        return false;
    }

    /**
     * Called from GboardKeyEffectsRuntime.onTouchDown(...) when ensureKeyCapDrawable returned null
     * because the pressed key is rendered by Liquid Glass.
     */
    public static void triggerPending(int mode, int c1, int c2, int intensity) {
        View target = pendingTarget.get();
        pendingTarget = new WeakReference<>(null);
        triggerForView(target, mode, c1, c2, intensity, SystemClock.uptimeMillis());
    }

    static void triggerForView(View target, int mode, int c1, int c2, int intensity, long nowMs) {
        if (target == null) {
            return;
        }
        if (mode == 0) {
            ACTIVE_EFFECTS.remove(target);
            return;
        }
        KeyEffectState state = ACTIVE_EFFECTS.get(target);
        if (state == null) {
            state = new KeyEffectState();
            ACTIVE_EFFECTS.put(target, state);
        }
        state.mode = mode;
        state.c1 = c1;
        state.c2 = c2;
        state.alphaScale = Math.max(0.2f, Math.min(1.0f, intensity / 100f));
        state.startMs = nowMs;
        state.seed = nowMs ^ (c1 * 31L);
        state.active = true;
        if (target.isAttachedToWindow()) {
            target.postInvalidateOnAnimation();
        } else {
            target.invalidate();
        }
    }

    /**
     * Called at the end of GboardLiquidGlassKeyDrawable.draw(Canvas) to render any active Keys Cafe
     * keycap color effect directly inside the exact Liquid Glass keycap rect and corner radius.
     */
    public static void drawOverlay(Drawable glassDrawable, Canvas canvas) {
        if (glassDrawable == null || canvas == null || ACTIVE_EFFECTS.isEmpty()) {
            return;
        }
        try {
            if (!ensureGlassReflection(glassDrawable.getClass())) {
                return;
            }
            if (hiddenField != null && hiddenField.getBoolean(glassDrawable)) {
                return;
            }
            View softKeyView = (View) softKeyViewField.get(glassDrawable);
            if (softKeyView == null) {
                return;
            }
            KeyEffectState state = ACTIVE_EFFECTS.get(softKeyView);
            if (state == null || !state.active) {
                return;
            }
            long now = SystemClock.uptimeMillis();
            float progress = computeProgress(now, state.startMs);
            if (progress >= 1f) {
                state.active = false;
                ACTIVE_EFFECTS.remove(softKeyView);
                return;
            }
            RectF cap = (RectF) capField.get(glassDrawable);
            if (cap == null || cap.isEmpty()) {
                return;
            }
            float radius = (Float) resolveCornerRadiusMethod.invoke(glassDrawable);
            float density = softKeyView.getResources().getDisplayMetrics().density;
            if (!ensureEffectsReflection(glassDrawable.getClass().getClassLoader())) {
                return;
            }
            drawKeyColorEffectMethod.invoke(
                    null,
                    canvas,
                    PAINT,
                    CLIP_PATH,
                    cap,
                    radius,
                    state.mode,
                    state.c1,
                    state.c2,
                    progress,
                    state.alphaScale,
                    state.seed,
                    density
            );
            if (softKeyView.isAttachedToWindow()) {
                softKeyView.postInvalidateOnAnimation();
            } else {
                glassDrawable.invalidateSelf();
            }
        } catch (Throwable ignored) {
            // Overlay must never break Liquid Glass rendering or typing.
        }
    }

    static float computeProgress(long nowMs, long startMs) {
        float p = (nowMs - startMs) / (float) DURATION_MS;
        return p < 0f ? 0f : p;
    }

    static boolean hasActiveEffect(View view) {
        KeyEffectState state = ACTIVE_EFFECTS.get(view);
        return state != null && state.active;
    }

    static void clearAllForTest() {
        ACTIVE_EFFECTS.clear();
        pendingTarget = new WeakReference<>(null);
    }

    private static boolean ensureGlassReflection(Class<?> glassClass) {
        if (!glassReflectionAttempted) {
            glassReflectionAttempted = true;
            try {
                Field skv = glassClass.getDeclaredField("softKeyView");
                skv.setAccessible(true);
                Field cap = glassClass.getDeclaredField("cap");
                cap.setAccessible(true);
                Field hidden = glassClass.getDeclaredField("hidden");
                hidden.setAccessible(true);
                Method radius = glassClass.getDeclaredMethod("resolveCornerRadius");
                radius.setAccessible(true);
                softKeyViewField = skv;
                capField = cap;
                hiddenField = hidden;
                resolveCornerRadiusMethod = radius;
            } catch (Throwable ignored) {
                softKeyViewField = null;
                capField = null;
                hiddenField = null;
                resolveCornerRadiusMethod = null;
            }
        }
        return softKeyViewField != null && capField != null && resolveCornerRadiusMethod != null;
    }

    private static boolean ensureEffectsReflection(ClassLoader classLoader) {
        if (!effectsReflectionAttempted) {
            effectsReflectionAttempted = true;
            try {
                Class<?> capEffectClass = Class.forName(KEY_CAP_EFFECT_DRAWABLE_CLASS, false, classLoader);
                Method drawMethod = capEffectClass.getDeclaredMethod(
                        "drawKeyColorEffect",
                        Canvas.class,
                        Paint.class,
                        Path.class,
                        RectF.class,
                        float.class,
                        int.class,
                        int.class,
                        int.class,
                        float.class,
                        float.class,
                        long.class,
                        float.class
                );
                drawMethod.setAccessible(true);
                drawKeyColorEffectMethod = drawMethod;
            } catch (Throwable ignored) {
                drawKeyColorEffectMethod = null;
            }
        }
        return drawKeyColorEffectMethod != null;
    }
}