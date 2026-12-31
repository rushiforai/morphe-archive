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
import app.morphe.extension.shared.patches.glassmenus.GlassVideoSnapshot;
import app.morphe.extension.shared.settings.SharedYouTubeSettings;
import app.morphe.extension.shared.ui.Dim;
import app.morphe.extension.youtube.shared.PlayerType;
import app.morphe.extension.youtube.shared.ShortsPlayerState;

/** A lens per attached panel, using the existing menu capture rather than copying the window or video twice. */
public final class LiquidGlassMenus implements GlassMenusPatch.PanelRenderer, LiquidGlassEngine.Backdrop {
    private LiquidGlassEngine.Surface surface = new LiquidGlassEngine.Surface();
    private LiquidGlassEngine.Surface outgoing;
    private final Frames frames = new Frames();
    private final Rect cachedPanel = new Rect();
    private float cachedRadius;
    private float cachedDensity;
    private boolean cachedRoundBottom;
    private boolean cachedDark;
    private float cachedDim;
    private final LiquidGlassEngine.Params params = new LiquidGlassEngine.Params();
    private final RectF shape = new RectF();
    private final Rect area = new Rect();
    private final boolean snackbar;
    private final boolean overVideo;
    private Consumer<Canvas> source;
    private float scale;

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

    // Bound both offscreen layers to the snapshot's detail. Text and icons stay full size.
    static float lensScale(boolean videoMenu, float density, int longestEdge) {
        if (!videoMenu || longestEdge <= 768 || density <= 1f) return 1f;

        return Math.max(1f / density, 768f / longestEdge);
    }

    @Override
    public boolean draw(Canvas canvas, Rect panel, float radius, boolean roundBottom, boolean dark,
                        int videoTint, float opacity, int alpha, float dim, boolean liveVideo,
                        Consumer<Canvas> backdrop) {
        float density = Dim.getMetrics().density;
        GlassVideoSnapshot snapshot = backdrop instanceof GlassVideoSnapshot video ? video : null;
        if (snapshot == null || !cachedPanel.equals(panel) || cachedRadius != radius || cachedDensity != density
                || cachedRoundBottom != roundBottom || cachedDark != dark || cachedDim != dim) {
            frames.clear();
            outgoing = null;
            cachedPanel.set(panel);
            cachedRadius = radius;
            cachedDensity = density;
            cachedRoundBottom = roundBottom;
            cachedDark = dark;
            cachedDim = dim;
        }
        scale = lensScale(!snackbar && (overVideo || liveVideo), density, Math.max(panel.width(), panel.height()));
        density *= scale;
        shape.set(panel.left * scale, panel.top * scale, panel.right * scale, panel.bottom * scale);
        params.setLook(snackbar ? LiquidGlassEngine.Style.BAR : LiquidGlassEngine.Style.MENU, shape.height(), density);
        params.topRadius = radius * scale;
        params.bottomRadius = roundBottom ? params.topRadius : 0;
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
        params.getArea(shape, density, area);

        int save = canvas.save();
        source = backdrop;
        try {
            canvas.clipRect(panel);
            canvas.scale(1f / scale, 1f / scale);
            if (snapshot == null) return surface.render(canvas, shape, area, density, params, this);

            return drawSnapshot(canvas, density, snapshot);
        } finally {
            source = null;
            canvas.restoreToCount(save);
        }
    }

    // Render each endpoint once. The incoming lens is opaque inside its shape, so drawing the old lens
    // over it with decreasing layer alpha blends both the refracted picture and its readability tint.
    private boolean drawSnapshot(Canvas canvas, float density, GlassVideoSnapshot snapshot) {
        Frames.Action action = frames.advance(snapshot.picture(), snapshot.previousPicture(),
                snapshot.left(), snapshot.top(), params.tintColor, params.tintAlpha);
        if (action == Frames.Action.ROTATE) {
            LiquidGlassEngine.Surface next = outgoing;
            outgoing = surface;
            surface = next == null ? new LiquidGlassEngine.Surface() : next;
        }

        if (action != Frames.Action.REPLAY || !surface.replay(canvas, 1f)) {
            if (!surface.render(canvas, shape, area, density, params, this)) {
                frames.clear();
                return false;
            }
        }
        if (frames.blending) outgoing.replay(canvas, snapshot.previousAlpha());
        return true;
    }

    static final class Frames {
        private Object current;
        private int left;
        private int top;
        private int tint;
        private float opacity;
        boolean blending;

        enum Action { RENDER, ROTATE, REPLAY }

        void clear() {
            current = null;
            blending = false;
        }

        /** Rotate only for the direct predecessor, in the same panel coordinates. */
        Action advance(Object picture, Object previous, int x, int y, int color, float alpha) {
            boolean moved = left != x || top != y;
            boolean changed = current != picture;
            boolean rotate = changed && current != null && !moved && current == previous;
            if (changed || moved || previous == null) blending = rotate;
            if (!changed && !moved && tint == color && opacity == alpha) return Action.REPLAY;

            current = picture;
            left = x;
            top = y;
            tint = color;
            opacity = alpha;
            return rotate ? Action.ROTATE : Action.RENDER;
        }
    }

    @Override
    public void draw(Canvas canvas) {
        // The capture is in the original panel coordinates, including any sheet translation.
        canvas.scale(scale, scale);
        source.accept(canvas);
    }
}
