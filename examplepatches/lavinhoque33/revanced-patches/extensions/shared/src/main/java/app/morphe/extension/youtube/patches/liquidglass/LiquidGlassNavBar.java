/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/6768
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.liquidglass;

import android.graphics.Canvas;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.Nullable;

import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.shared.ui.glass.GlassCapsuleDrawable;
import app.morphe.extension.shared.utils.Logger;

/**
 * Draws the glass navigation bar ({@link GlassCapsuleDrawable}) as liquid glass, and handles its touches.
 */
public final class LiquidGlassNavBar {

    /**
     * Main thread.
     */
    private static final Map<View, LiquidGlassCapsule> CAPSULES = new WeakHashMap<>();

    private LiquidGlassNavBar() {
    }

    /**
     * @return If the navigation bar passes its touches to {@link #onTouch(View, MotionEvent)}.
     */
    public static boolean isTouchSupported() {
        return false; // Modified during patching.
    }

    /**
     * @param capsule The capsule, on the canvas of the drawable.
     * @return If the capsule was drawn. If not, the glass is drawn as usual.
     */
    public static boolean draw(GlassCapsuleDrawable drawable, GlassCapsuleDrawable.Host host, Canvas canvas,
                               RectF capsule) {
        if (!LiquidGlassSettings.ACTIVE) return false;

        final int saveCount = canvas.save();
        try {
            View bar = drawable.getView();
            LiquidGlassCapsule glass = CAPSULES.get(bar);
            if (glass == null) {
                glass = new LiquidGlassCapsule(bar, LiquidGlassCapsule.Kind.NAVIGATION);
                CAPSULES.put(bar, glass);
            }
            glass.draw(drawable, host, canvas, capsule);
            return true;
        } catch (Exception ex) {
            Logger.printException(() -> "Liquid glass capsule failure", ex);
            return false;
        } finally {
            canvas.restoreToCount(saveCount);
        }
    }

    /**
     * Widens the horizontal edges of the capsule to the search button next to it, if that is shown.
     */
    public static void includeSearch(View bar, RectF span) {
        if (!LiquidGlassSettings.DETACHED_SEARCH) return;

        LiquidGlassCapsule glass = CAPSULES.get(bar);
        if (glass == null || glass.search.isEmpty()) return;

        span.left = glass.capsule.left;
        span.right = glass.search.right;
    }

    /**
     * Injection point, in the touch dispatcher of the navigation bar.
     * Handles the touches of the search button and of the lens over the buttons.
     *
     * @return The touch the navigation bar handles, or null if the bar does not get it.
     */
    @Nullable
    public static MotionEvent onTouch(View bar, MotionEvent event) {
        if (!LiquidGlassSettings.ACTIVE) return event;

        LiquidGlassCapsule glass = CAPSULES.get(bar);
        if (glass == null || !bar.isShown()) return event;

        try {
            return glass.lens.onTouch(bar, event);
        } catch (Exception ex) {
            Logger.printException(() -> "Liquid glass touch failure", ex);
            return event;
        }
    }
}
