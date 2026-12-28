/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/6768
 * https://github.com/MorpheApp/morphe-patches/pull/7136
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.liquidglass;

import android.app.Activity;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.RectF;
import android.os.Build;

import java.util.function.Consumer;

import app.morphe.extension.shared.patches.glassmenus.GlassMenusPatch;
import app.morphe.extension.shared.settings.SharedYouTubeSettings;
import app.morphe.extension.shared.ui.Dim;
import app.morphe.extension.youtube.shared.PlayerType;
import app.morphe.extension.youtube.shared.ShortsPlayerState;

/** A lens per attached panel, using the existing menu capture rather than copying the window or video twice. */
public final class LiquidGlassMenus implements GlassMenusPatch.PanelRenderer, LiquidGlassEngine.Backdrop {
    private final LiquidGlassEngine.Surface surface = new LiquidGlassEngine.Surface();
    private final LiquidGlassEngine.Params params = new LiquidGlassEngine.Params();
    private final RectF shape = new RectF();
    private final Rect area = new Rect();
    private final boolean snackbar;
    private final boolean overVideo;
    private Consumer<Canvas> source;

    /** Injection point. Do not load settings until a glass panel is actually attached. */
    @SuppressWarnings("unused")
    public static void initialize(Activity activity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            GlassMenusPatch.setRendererFactory(snackbar -> {
                boolean enabled = snackbar ? LiquidGlassSettings.SNACKBAR : LiquidGlassSettings.MENUS;
                return enabled ? new LiquidGlassMenus(snackbar) : null;
            });
        }
    }

    private LiquidGlassMenus(boolean snackbar) {
        this.snackbar = snackbar;
        PlayerType type = PlayerType.getCurrent();
        overVideo = ShortsPlayerState.getCurrent().isOpen() || type == PlayerType.WATCH_WHILE_FULLSCREEN
                || type == PlayerType.WATCH_WHILE_SLIDING_MAXIMIZED_FULLSCREEN;
    }

    @Override
    public int blurRadius(int frostedRadius) {
        // Use the liquid radii at the default menu blur. Keep the slider proportional and never disable capture.
        float radius = snackbar ? 5f : overVideo ? 6.5f : 2.5f;
        return Math.max(1, Math.round(frostedRadius * radius / SharedYouTubeSettings.GLASS_MENUS_BLUR.defaultValue));
    }

    static float tintAlpha(float tint, float readability, float opacity, float defaultOpacity,
                           boolean dark, boolean snackbar) {
        float added = snackbar ? 0 : dark ? 0.10f : 0.12f;
        float normal = Math.min(snackbar ? 0.78f : 0.72f, tint + added * readability);
        if (opacity <= defaultOpacity) return normal * opacity / defaultOpacity;

        // Respect the menu's independent opacity and the extra contrast needed over bright video frames.
        float extra = (opacity - defaultOpacity) / (1 - defaultOpacity);
        return normal + (1 - normal) * extra;
    }

    @Override
    public boolean draw(Canvas canvas, Rect panel, float radius, boolean roundBottom, boolean dark,
                        int videoTint, float opacity, int alpha, float dim, Consumer<Canvas> backdrop) {
        float density = Dim.getMetrics().density;
        params.setLook(snackbar ? LiquidGlassEngine.Style.BAR : LiquidGlassEngine.Style.MENU, panel.height(), density);
        params.topRadius = radius;
        params.bottomRadius = roundBottom ? radius : 0;
        params.dockedBottom = !roundBottom;
        params.isDark = dark || overVideo;
        params.frostPx = 0; // The capture already applies the scaled blur once, before the lens.
        params.alphaMul = alpha / 255f;
        params.dimAmount = Math.min(dim, overVideo ? 0.18f : 0.65f);
        params.lensMode = snackbar;
        if (snackbar) {
            params.vibrance = Math.min(params.vibrance, 1.24f);
            params.tintColor = params.isDark ? 0xFF1A1C22 : Color.WHITE;
            params.contrastTint = 0.55f * LiquidGlassSettings.READABILITY_TINT;
        } else {
            params.tintColor = params.isDark ? 0xFF151922 : 0xFFF7FAFF;
            if (videoTint != Color.TRANSPARENT && dark == params.isDark) params.tintColor = videoTint;
        }
        params.tintAlpha = tintAlpha(LiquidGlassSettings.TINT, LiquidGlassSettings.READABILITY_TINT, opacity,
                SharedYouTubeSettings.GLASS_MENUS_OPACITY.defaultValue / 100f, params.isDark, snackbar);
        shape.set(panel);
        params.getArea(shape, density, area);

        int save = canvas.save();
        source = backdrop;
        try {
            canvas.clipRect(panel);
            return surface.render(canvas, shape, area, density, params, this);
        } finally {
            source = null;
            canvas.restoreToCount(save);
        }
    }

    @Override
    public void draw(Canvas canvas) {
        source.accept(canvas);
    }
}
