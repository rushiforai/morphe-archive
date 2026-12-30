/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 *
 * Additional term under GPLv3 Section 7(b): When conveying this material
 * or modified versions, preserve this notice and credit hxreborn for this
 * material in any Appropriate Legal Notices displayed by works containing it.
 */
/*
 * Modified for Heval's Morphe Patches on 2026-12-14 from hxreborn/morphe-patches (commit 55f4dc7),
 * extensions/shared/src/main/java/app/hxreborn/extension/shared/glass/GlassSurface.java:
 * package renamed; dp conversion and night mode through the local GlassUnits helper.
 * 2026-12-18: Navigation bar page looks: rounded ends or corners, Light/Dark tint colour, edge
 * refraction strength, and shine and grain (GlassSheen).
 * 2026-12-18: hasChosenTint() and inkBackground() for the tab colours on Light or Dark glass (GlassInk).
 * 2026-12-25: Bar opacity is also used as set where the bar is drawn solid (GlassUnits.drawsSolid, #278).
 */
package app.template.extension.truecaller.glass;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.view.View;
import android.view.ViewOutlineProvider;

import static app.template.extension.truecaller.glass.GlassUnits.dpExact;


public final class GlassSurface extends ViewOutlineProvider {

    private static final int FALLBACK_TINT_ALPHA = 224;

    private static final int CORNER_RADIUS_DP = 50;

    /** Corner radius when Rounded ends is off (the corner radius of Morphe's glass bar). */
    private static final int SQUARE_CORNER_RADIUS_DP = 18;

    /** Glass colours of the Light and Dark tint choices (Morphe's glass bar colours). */
    private static final int LIGHT_GLASS_COLOR = GlassInk.LIGHT_GLASS;

    private static final int DARK_GLASS_COLOR = GlassInk.DARK_GLASS;

    private static final int SHADOW_RADIUS_DP = 10;

    private static final int DARK_SHADOW_COLOR = 0x33000000;

    private static final int LIGHT_SHADOW_COLOR = 0x14000000;

    private static final float EDGE_WIDTH_DP = 1f;

    private static final int DARK_EDGE_TOP = 0x40FFFFFF;

    private static final int DARK_EDGE_BOTTOM = 0x1FFFFFFF;

    private static final int LIGHT_EDGE_TOP = 0xB3FFFFFF;

    private static final int LIGHT_EDGE_BOTTOM = 0x14000000;

    private static final int DARK_INDICATOR_INK = 0x17FFFFFF;

    private static final int LIGHT_INDICATOR_INK = 0x17000000;

    private static final int OPAQUE_ALPHA = 0xFF000000;

    private static final int EDGE_REFRACTION_DP = 24;

    private static final int DARK_RIM_STROKE = 0x1FFFFFFF;

    private static final int LIGHT_RIM_STROKE = 0x14000000;

    private static final float RIM_STRENGTH = 0.75f;

    private static final int DARK_RIM_GLINT = 0x5CFFFFFF;

    private static final int LIGHT_RIM_GLINT = 0xB3FFFFFF;

    private static final float RIM_LIGHT_X = -1f;

    private static final float RIM_LIGHT_Y = -1f;

    private static final float GLOW_FLAT_ALPHA = 0.06f;

    private static final float GLOW_SPOT_ALPHA = 0.12f;

    private static final float GLOW_RADIUS_FRACTION = 1.2f;

    private static final float[] GLOW_STOPS = { 0f, 0.5f, 0.625f, 0.75f, 0.875f, 1f };

    private static final int[] GLOW_COLORS = { 0xFFFFFFFF, 0xFFFFFFFF, 0xD7FFFFFF, 0x80FFFFFF, 0x28FFFFFF, 0x00FFFFFF };

    private static final int FULL_ALPHA = 255;

    private final Context context;

    private final boolean nightTheme;

    private boolean dark;

    private float maxRadius;

    private float shapedRadius = Float.NaN;

    private boolean shapedDark;

    private final GlassSheen sheen;

    /** The Light or Dark tint colour, drawn instead of the app's bar colour; null on Auto. */
    private Drawable tintOverride;

    private float edgeStrength = 1f;

    private final Path capsule = new Path();

    private final Path edge = new Path();

    private final Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Paint edgePaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Matrix glowPosition = new Matrix();

    private final RectF bounds = new RectF();

    private final RectF lensReach = new RectF();

    private final Rect tintReach = new Rect();

    private final float shippedEdgeRefraction;

    private float edgeRefraction;

    private GlassRim rim;

    private RadialGradient glow;

    private boolean blurred;

    private GlassBackdrop backdrop;

    private float drop;

    private Drawable tint;

    private int tintAlpha;

    private int backdropColor;

    private boolean blurRequested;

    private float blurRadius;

    private int width;

    private int height;

    private float shapedEdgeStrength = Float.NaN;

    public GlassSurface(Context context, int blurStrengthDp) {
        this.context = context;
        this.nightTheme = GlassUnits.isNight(context);
        this.edgePaint.setStyle(Paint.Style.STROKE);
        this.edgePaint.setStrokeWidth(dpExact(context, EDGE_WIDTH_DP));
        this.maxRadius = dpExact(context, CORNER_RADIUS_DP);
        this.shippedEdgeRefraction = dpExact(context, EDGE_REFRACTION_DP);
        this.edgeRefraction = this.shippedEdgeRefraction;
        this.glowPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.ADD));
        this.sheen = new GlassSheen(dpExact(context, 1));
        applyDark(this.nightTheme);
        setBlurStrengthDp(blurStrengthDp);
    }

    /** Shadow and rim colours for light or dark glass. */
    private void applyDark(boolean dark) {
        this.dark = dark;
        final float shadowRadius = dpExact(this.context, SHADOW_RADIUS_DP);
        final int shadowColor = dark ? DARK_SHADOW_COLOR : LIGHT_SHADOW_COLOR;
        this.shadowPaint.setColor(shadowColor);
        this.shadowPaint.setShadowLayer(shadowRadius, 0, 0, shadowColor);
        this.rim = GlassShaders.isSupported() ? GlassRim.create(this.context, this.edgePaint.getStrokeWidth(),
                dark ? DARK_RIM_STROKE : LIGHT_RIM_STROKE, dark ? DARK_RIM_GLINT : LIGHT_RIM_GLINT,
                RIM_LIGHT_X, RIM_LIGHT_Y) : null;
    }

    /** Fully round ends (as shipped) or rounded corners. */
    void setRoundEnds(boolean roundEnds) {
        this.maxRadius = dpExact(this.context, roundEnds ? CORNER_RADIUS_DP : SQUARE_CORNER_RADIUS_DP);
    }

    /** The Tint colour choice: Auto keeps the app's bar colour and theme, Light or Dark replace them. */
    void setTintColor(String tint) {
        final boolean dark = GlassChoice.isDarkGlass(tint, this.nightTheme);
        if (dark != this.dark) {
            applyDark(dark);
        }
        if (GlassChoice.LIGHT.equals(tint) || GlassChoice.DARK.equals(tint)) {
            this.tintOverride = new ColorDrawable(dark ? DARK_GLASS_COLOR : LIGHT_GLASS_COLOR);
            this.tintOverride.setBounds(0, 0, this.width, this.height);
        } else {
            this.tintOverride = null;
        }
    }

    /** Edge refraction relative to the shipped strength (1 = as shipped). */
    void setRefraction(float fraction) {
        this.edgeRefraction = this.shippedEdgeRefraction * Math.max(0f, fraction);
        if (this.backdrop != null) {
            this.backdrop.setEdgeRefraction(this.edgeRefraction);
        }
    }

    /** Shine and grain strengths, 0-100 (0 is off). */
    void setSheen(int shinePercent, int grainPercent) {
        this.sheen.set(shinePercent, grainPercent, this.dark);
    }

    /** The corner radius of the bar shape for a height (half the height with round ends). */
    float cornerRadius(int height) {
        return radius(height);
    }

    public void setEdgeStrength(float edgeStrength) {
        this.edgeStrength = edgeStrength;
    }

    public void setBlurStrengthDp(int blurStrengthDp) {
        this.blurRequested = blurStrengthDp > 0;
        // Asked here and not through isSupported(), so that the API check sees that no blur is made before Android 12.
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || blurStrengthDp <= 0) {
            this.backdrop = null;
            return;
        }
        final float blurRadius = dpExact(this.context, blurStrengthDp);
        if (this.backdrop == null) {
            this.backdrop = new GlassBackdrop(blurRadius, this.edgeRefraction);
            this.backdrop.setDrop(this.drop);
            this.backdrop.setShape(this.width, this.height, radius(this.height));
        } else if (blurRadius != this.blurRadius) {
            this.backdrop.setRadius(blurRadius);
        }
        this.blurRadius = blurRadius;
    }

    public void setTint(Drawable background) {
        this.tint = background.mutate();
        this.tint.setBounds(0, 0, this.width, this.height);
    }

    private Drawable activeTint() {
        return (this.tintOverride != null) ? this.tintOverride : this.tint;
    }

    void resolveBackdropColor(View view) {
        this.backdropColor = windowColor(view) | OPAQUE_ALPHA;
    }

    /** How far below its view the bar is drawn (it slides away on its own beside the search button). */
    void setDrop(float pixels) {
        this.drop = pixels;
        if (this.backdrop != null) {
            this.backdrop.setDrop(pixels);
        }
    }

    boolean backdropNeedsRedraw(View source, View bar) {
        return this.backdrop != null && source != null && bar.isShown() && bar.getWindowVisibility() == View.VISIBLE
                && this.backdrop.needsRedraw(source, bar);
    }

    public void setTintAlpha(int tintAlpha) {
        this.tintAlpha = tintAlpha;
    }

    public void setSize(int width, int height) {
        if (width != this.width || height != this.height || this.edgeStrength != this.shapedEdgeStrength
                || this.maxRadius != this.shapedRadius || this.dark != this.shapedDark) {
            this.width = width;
            this.height = height;
            this.shapedEdgeStrength = this.edgeStrength;
            this.shapedRadius = this.maxRadius;
            this.shapedDark = this.dark;
            buildShapes(width, height);
        }
        if (this.tint != null) {
            this.tint.setBounds(0, 0, width, height);
        }
        if (this.tintOverride != null) {
            this.tintOverride.setBounds(0, 0, width, height);
        }
        this.bounds.set(0, 0, width, height);
        if (this.backdrop != null) {
            this.backdrop.setShape(width, height, radius(height));
        }
    }

    private void buildShapes(int width, int height) {
        final float radius = radius(height);
        this.capsule.reset();
        this.capsule.addRoundRect(0, 0, width, height, radius, radius, Path.Direction.CW);
        final float inset = this.edgePaint.getStrokeWidth() / 2f;
        this.edge.reset();
        this.edge.addRoundRect(inset, inset, width - inset, height - inset, radius - inset, radius - inset,
                Path.Direction.CW);
        this.edgePaint.setShader(
                new LinearGradient(0, inset, 0, height - inset, scaleAlpha(this.dark ? DARK_EDGE_TOP : LIGHT_EDGE_TOP),
                        scaleAlpha(this.dark ? DARK_EDGE_BOTTOM : LIGHT_EDGE_BOTTOM), Shader.TileMode.CLAMP));
        final float glowRadius = Math.min(width, height) * GLOW_RADIUS_FRACTION;
        this.glow = (glowRadius > 0f)
                ? new RadialGradient(0f, 0f, glowRadius, GLOW_COLORS, GLOW_STOPS, Shader.TileMode.CLAMP) : null;
    }

    boolean isDark() {
        return this.dark;
    }

    /** Whether the Tint colour choice (Light or Dark) replaces the app's bar colour and theme. */
    boolean hasChosenTint() {
        return this.tintOverride != null;
    }

    /**
     * What the tabs sit on with a chosen tint, approximated for GlassInk: the Light or Dark glass
     * colour at the opacity it rests at, over the window colour (the glass alone until the window
     * colour is known). A frosted bar really shows the blurred page; the window colour stands for it.
     */
    int inkBackground() {
        final boolean translucent = this.backdrop != null || isTintOnly();
        final int alpha = translucent ? this.tintAlpha : Math.max(this.tintAlpha, FALLBACK_TINT_ALPHA);
        return GlassInk.glassOver(this.dark, alpha, this.backdropColor);
    }

    int indicatorInk() {
        return this.dark ? DARK_INDICATOR_INK : LIGHT_INDICATOR_INK;
    }

    @Override
    public void getOutline(View view, Outline outline) {
        outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), radius(view.getHeight()));
    }

    public void drawBehind(Canvas canvas, View source, View bar) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            final int save = canvas.save();
            canvas.clipOutPath(this.capsule);
            canvas.drawPath(this.capsule, this.shadowPaint);
            canvas.restoreToCount(save);
        }
        final int save = canvas.save();
        canvas.clipPath(this.capsule);
        this.blurred = this.backdrop != null && source != null && canvas.isHardwareAccelerated()
                && GlassBackdrop.canBlur(source);
        if (this.blurred) {
            this.backdrop.draw(canvas, source, bar, this.backdropColor);
        }
        drawTint(canvas);
        this.sheen.drawSurface(canvas, this.width, this.height, radius(this.height));
        canvas.restoreToCount(save);
    }

    void drawInLens(Canvas canvas, RectF lens, float strength) {
        final boolean glass = this.blurred && canvas.isHardwareAccelerated();
        this.lensReach.set(this.bounds);
        this.lensReach.union(lens);
        this.lensReach.roundOut(this.tintReach);
        if (glass) {
            drawTint(canvas, this.tintReach, FULL_ALPHA);
            final int save = canvas.save();
            final float pivot = Math.max(1f, Math.min(this.width - 1f, lens.centerX()));
            final float scale = scaleCovering(lens, pivot);
            canvas.scale(scale, scale, pivot, this.height / 2f);
            this.backdrop.drawRecordedBlur(canvas);
            canvas.restoreToCount(save);
        }
        final int resting = restingTintAlpha();
        drawTint(canvas, this.tintReach, glass ? resting : Math.round(resting + (FULL_ALPHA - resting) * strength));
        drawGlowOver(canvas, this.lensReach, lens.centerX(), strength);
    }

    private void drawTint(Canvas canvas, Rect area, int alpha) {
        final Drawable tint = activeTint();
        if (tint == null) {
            return;
        }
        tint.setBounds(area);
        tint.setAlpha(alpha);
        tint.draw(canvas);
        tint.setBounds(0, 0, this.width, this.height);
    }

    private float scaleCovering(RectF lens, float pivot) {
        final float across = Math.max((pivot - lens.left) / pivot, (lens.right - pivot) / (this.width - pivot));
        return Math.max(1f, Math.max(lens.height() / this.height, across));
    }

    void clipToCapsule(Canvas canvas) {
        canvas.clipPath(this.capsule);
    }

    void drawGlow(Canvas canvas, float centerX, float strength) {
        if (strength <= 0f || this.glow == null) {
            return;
        }
        final int save = canvas.save();
        canvas.clipPath(this.capsule);
        drawGlowOver(canvas, this.bounds, centerX, strength);
        canvas.restoreToCount(save);
    }

    private void drawGlowOver(Canvas canvas, RectF area, float centerX, float strength) {
        if (strength <= 0f || this.glow == null) {
            return;
        }
        this.glowPaint.setShader(null);
        this.glowPaint.setColor(Color.WHITE);
        this.glowPaint.setAlpha(Math.round(FULL_ALPHA * GLOW_FLAT_ALPHA * strength));
        canvas.drawRect(area, this.glowPaint);
        this.glowPosition.setTranslate(centerX, this.height / 2f);
        this.glow.setLocalMatrix(this.glowPosition);
        this.glowPaint.setShader(this.glow);
        this.glowPaint.setAlpha(Math.round(FULL_ALPHA * GLOW_SPOT_ALPHA * strength));
        canvas.drawRect(area, this.glowPaint);
    }

    public void drawEdge(Canvas canvas) {
        if (this.rim != null && canvas.isHardwareAccelerated()) {
            this.rim.draw(canvas, this.bounds, radius(this.height), RIM_STRENGTH * this.edgeStrength);
        } else {
            canvas.drawPath(this.edge, this.edgePaint);
        }
        this.sheen.drawRim(canvas, this.width, this.height, radius(this.height));
    }

    private void drawTint(Canvas canvas) {
        final Drawable tint = activeTint();
        if (tint == null) {
            return;
        }
        tint.setAlpha(restingTintAlpha());
        tint.draw(canvas);
    }

    private int restingTintAlpha() {
        final boolean translucent = this.blurred || isTintOnly();
        return translucent ? this.tintAlpha : Math.max(this.tintAlpha, FALLBACK_TINT_ALPHA);
    }

    /** No blur is asked for, so the bar has exactly the opacity that was set. */
    private boolean isTintOnly() {
        return !this.blurRequested && (GlassBackdrop.isSupported() || GlassUnits.drawsSolid());
    }

    private int scaleAlpha(int color) {
        return Color.argb(Math.round(Color.alpha(color) * this.edgeStrength), Color.red(color), Color.green(color),
                Color.blue(color));
    }

    private int windowColor(View view) {
        final Drawable windowBackground = view.getRootView().getBackground();
        if (windowBackground instanceof ColorDrawable color) {
            return color.getColor();
        }
        final TypedArray attributes = this.context.obtainStyledAttributes(new int[] { android.R.attr.colorBackground });
        try {
            return attributes.getColor(0, this.dark ? Color.BLACK : Color.WHITE);
        } finally {
            attributes.recycle();
        }
    }

    private float radius(int height) {
        return Math.min(this.maxRadius, height / 2f);
    }

}
