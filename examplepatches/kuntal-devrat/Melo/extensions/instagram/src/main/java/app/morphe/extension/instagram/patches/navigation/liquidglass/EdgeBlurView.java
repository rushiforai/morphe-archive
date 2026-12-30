/*
 * Ported from southstar21-patches (https://github.com/southstar21dev/southstar21-patches)
 * for Melo. See the included NOTICE and LICENSES/AndroidLiquidGlass-Apache-2.0.txt files.
 */
package app.morphe.extension.instagram.patches.navigation.liquidglass;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RecordingCanvas;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.Shader;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;

/**
 * iOS 26 "scroll edge effect": content behind the floating tab bar (or a header at the top)
 * is progressively blurred and faded towards the screen edge, so the glass floats over a
 * soft frosted band instead of sharp content.
 * <p>
 * Sits directly below the bar (or header) and re-records the siblings behind it each frame,
 * like {@link LiquidGlassDrawable} does for the pill.
 */
@SuppressLint({"NewApi", "ViewConstructor"})
final class EdgeBlurView extends View {
    /** How far past the bar (or header) the effect fades out. */
    int extraTop;
    /** At the top of the screen: the effect is strongest at the view's top edge. */
    private final boolean atTop;
    private final int blurRadiusPx;
    private final float density;

    private final Paint maskPaint = new Paint();
    private final Paint fadePaint = new Paint();
    private RenderNode backdrop;
    private RenderEffect blur;
    /** Downscale factor for Gaussian blur backdrop recordings; fade masks stay at full resolution. */
    private static final float BLUR_SCALE = 0.5f;
    /**
     * The top variant's progressive blur: light and strong passes at half resolution, each
     * eased in smoothly so the blur builds progressively without 4 full-screen saveLayer passes.
     */
    private static final float[] TOP_RADII_DP = {3.5f, 14f};
    /** Where each level fades in, as fractions of the tail below the header (0 = its open end). */
    private static final float[][] TOP_RAMPS = {{0f, 0.72f}, {0.30f, 1f}};
    /**
     * Room recorded past the tail's open end, so the blurs there average real content instead of
     * the recording's clamped last row (which smeared into a visible line where the blur ends).
     */
    private static final float TOP_PAD_DP = 32f;
    private RenderNode[] levels;
    private Paint[] levelMasks;
    private int levelW = -1, levelH = -1;
    private int maskHeight = -1;
    private boolean maskDark;
    private boolean dark;
    /** The header's Frost, Milk and Reach (see GlassLook), and the GlassLook version they're from. */
    private float frost = Float.NaN, milk = Float.NaN, reach = Float.NaN;
    private int lookVersion;

    EdgeBlurView(Context context, float density) {
        this(context, density, false);
    }

    EdgeBlurView(Context context, float density, boolean atTop) {
        super(context);
        this.atTop = atTop;
        this.density = density;
        // The top ends just below the camera, fading out over a short tail.
        if (atTop) {
            readLook();
        } else {
            this.extraTop = Math.round(36 * density);
        }
        this.blurRadiusPx = Math.round(16 * density);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        setWillNotDraw(false);
        maskPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_IN));
    }

    /**
     * For the top variant: reads the header's Frost, Milk and Reach again if GlassLook changed
     * since. A cheap int compare otherwise, so it's done every frame.
     */
    void syncLook() {
        if (atTop && lookVersion != GlassLook.version()) readLook();
    }

    /**
     * Reads the header's Frost, Milk and Reach. Its blur radii, tint and tail follow on this
     * frame; the blur effects are only made again when Frost changed.
     */
    private void readLook() {
        lookVersion = GlassLook.version();
        float f = GlassLook.frost(GlassLook.HEADER);
        float m = GlassLook.milk(GlassLook.HEADER);
        float r = GlassLook.headerReach();
        if (f == frost && m == milk && r == reach) return;
        if (f != frost && levels != null) {
            for (int i = 0; i < levels.length; i++) levels[i].setRenderEffect(levelBlur(i, f));
        }
        frost = f;
        milk = m;
        reach = r;
        extraTop = Math.round(38 * reach * density);
        maskHeight = -1;
    }

    private RenderEffect levelBlur(int level, float frost) {
        float r = Math.max(1f, TOP_RADII_DP[level] * frost * density * BLUR_SCALE);
        return RenderEffect.createBlurEffect(r, r, Shader.TileMode.CLAMP);
    }

    /** Copies of the video surfaces under the bar, drawn into their holes; null for none. */
    private SurfaceSnapshots snapshots;

    boolean isAtTop() {
        return atTop;
    }

    void setSnapshots(SurfaceSnapshots snapshots) {
        this.snapshots = snapshots;
    }

    /**
     * For the top variant: how far down from the top edge the effect reaches, when less than the
     * view's height (a header sliding away). The gradients are scaled to it rather than rebuilt.
     */
    void setExtent(int extent) {
        if (this.extent == extent) return;
        this.extent = extent;
        invalidate();
    }

    private int extent = -1;
    private final android.graphics.Matrix bandMatrix = new android.graphics.Matrix();

    /** The color behind the recorded content (the window's), or 0 for plain black or white. */
    private int background;

    void setBackgroundColorBehind(int color) {
        background = color;
    }

    private int backgroundColor() {
        return Color.alpha(background) == 0xFF ? background : dark ? Color.BLACK : Color.WHITE;
    }

    /** A solid fill instead of the blur (0 for the blur), for a header that's opaque for now. */
    private final Paint solidPaint = new Paint();

    void setSolid(int color) {
        if (solidPaint.getColor() == color && (color != 0) == solid) return;
        solid = color != 0;
        solidPaint.setColor(color);
        invalidate();
    }

    private boolean solid;

    void setDark(boolean dark) {
        if (this.dark == dark) return;
        this.dark = dark;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;
        if (solid) {
            canvas.drawRect(0, 0, w, h, solidPaint);
            return;
        }
        syncLook();
        updateGradients(h);
        // The top variant's band can be shorter than the view: squeeze the gradients towards the
        // top edge and leave the rest of the view untouched.
        int band = atTop && extent > 0 ? Math.min(extent, h) : h;
        bandMatrix.setScale(1f, band / (float) h);
        maskPaint.getShader().setLocalMatrix(bandMatrix);
        fadePaint.getShader().setLocalMatrix(bandMatrix);
        if (levelMasks != null) {
            for (Paint mask : levelMasks) mask.getShader().setLocalMatrix(bandMatrix);
        }
        if (band <= 0) return;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && canvas.isHardwareAccelerated()) {
            drawBlur(canvas, w, h);
        }
        canvas.drawRect(0, 0, w, band, fadePaint);
    }

    private void drawBlur(Canvas canvas, int w, int h) {
        if (!(getParent() instanceof ViewGroup)) return;
        ViewGroup parent = (ViewGroup) getParent();
        int index = parent.indexOfChild(this);
        if (index <= 0) return;

        if (backdrop == null) {
            backdrop = new RenderNode("LiquidGlassEdgeBlur");
            backdrop.setUseCompositingLayer(true, null);
            float scaledBlur = Math.max(1f, blurRadiusPx * BLUR_SCALE);
            blur = RenderEffect.createBlurEffect(scaledBlur, scaledBlur, Shader.TileMode.CLAMP);
        }

        float originX = getLeft() + getTranslationX();
        float originY = getTop() + getTranslationY();
        // The top variant records a little further down than it draws (see TOP_PAD_DP).
        int rh = atTop ? h + Math.round(TOP_PAD_DP * density) : h;
        int nw = Math.max(1, Math.round(w * BLUR_SCALE));
        int nh = Math.max(1, Math.round(rh * BLUR_SCALE));
        if (!HeaderBlurController.enterRecording(this)) return;
        try {
            backdrop.setPosition(0, 0, nw, nh);
            RecordingCanvas rc = backdrop.beginRecording(nw, nh);
            try {
                rc.scale(nw / (float) w, nh / (float) rh);
                rc.translate(-originX, -originY);
                for (int i = 0; i < index; i++) {
                    View child = parent.getChildAt(i);
                    if (child.getVisibility() != VISIBLE || child.getAlpha() == 0f) continue;
                    if (child instanceof EdgeBlurView || HeaderBlurController.isRecording(child)) continue;
                    if (!intersects(child, originX, originY, w, rh)) continue;
                    int save = rc.save();
                    rc.translate(child.getLeft() + child.getTranslationX(), child.getTop() + child.getTranslationY());
                    child.draw(rc);
                    rc.restoreToCount(save);
                }
                // Videos are holes in the recording: fill them with copies where those work, then
                // the base color (for the window's background) everywhere but uncopied videos.
                if (snapshots != null) {
                    snapshots.draw(rc);
                    snapshots.drawBase(rc, backgroundColor());
                } else {
                    rc.drawColor(backgroundColor(), PorterDuff.Mode.DST_OVER);
                }
            } finally {
                backdrop.endRecording();
            }
        } finally {
            HeaderBlurController.exitRecording(this);
        }
        if (atTop) {
            drawLevels(canvas, w, h, rh, nw, nh);
            return;
        }
        backdrop.setRenderEffect(blur);

        // Fade the blurred copy in from the top so the blur ramps up progressively.
        int layer = canvas.saveLayer(0, 0, w, h, null);
        int s = canvas.save();
        canvas.scale(w / (float) nw, h / (float) nh);
        canvas.drawRenderNode(backdrop);
        canvas.restoreToCount(s);
        canvas.drawRect(0, 0, w, h, maskPaint);
        canvas.restoreToCount(layer);
    }

    /** Light to strong: each level covers the one before it where it has fully faded in. */
    private void drawLevels(Canvas canvas, int w, int h, int rh, int nw, int nh) {
        if (levels == null) {
            levels = new RenderNode[TOP_RADII_DP.length];
            for (int i = 0; i < levels.length; i++) {
                levels[i] = new RenderNode("LiquidGlassEdgeBlurLevel" + i);
                levels[i].setRenderEffect(levelBlur(i, frost));
            }
        }
        boolean recordLevels = levelW != nw || levelH != nh;
        for (int i = 0; i < levels.length; i++) {
            RenderNode level = levels[i];
            if (recordLevels || !level.hasDisplayList()) {
                level.setPosition(0, 0, nw, nh);
                RecordingCanvas rc = level.beginRecording(nw, nh);
                try {
                    rc.drawRenderNode(backdrop);
                } finally {
                    level.endRecording();
                }
            }
            int layer = canvas.saveLayer(0, 0, w, h, null);
            int s = canvas.save();
            // Scale by rh / nh (not h / nh) so backdrop recording aligns 1:1 without vertical squashing.
            canvas.scale(w / (float) nw, rh / (float) nh);
            canvas.drawRenderNode(level);
            canvas.restoreToCount(s);
            canvas.drawRect(0, 0, w, h, levelMasks[i]);
            canvas.restoreToCount(layer);
        }
        levelW = nw;
        levelH = nh;
    }

    private static boolean intersects(View v, float x, float y, int w, int h) {
        float left = v.getLeft() + v.getTranslationX();
        float top = v.getTop() + v.getTranslationY();
        return left < x + w && left + v.getWidth() > x && top < y + h && top + v.getHeight() > y;
    }

    private void updateGradients(int h) {
        if (h == maskHeight && dark == maskDark) return;
        maskHeight = h;
        maskDark = dark;
        // Gradients run from the open end (no effect) towards the screen edge (full effect).
        float from = atTop ? h : 0;
        float to = atTop ? 0 : h;
        // At the bottom the ramp runs into the bar, whose glass covers it. A header has no glass:
        // keep it fully blurred and ramp out only below it, over the extra band.
        float ramp = atTop ? Math.min(0.55f, Math.max(0.05f, extraTop / (float) h)) : 0.55f;
        maskPaint.setShader(new LinearGradient(0, from, 0, to,
                new int[]{Color.TRANSPARENT, Color.BLACK, Color.BLACK},
                new float[]{0f, ramp, 1f}, Shader.TileMode.CLAMP));
        int base = dark ? Color.BLACK : Color.WHITE;
        if (!atTop) {
            fadePaint.setShader(new LinearGradient(0, from, 0, to,
                    new int[]{withAlpha(base, 0), withAlpha(base, dark ? 0x70 : 0x60),
                            withAlpha(base, dark ? 0xB0 : 0xA0)},
                    new float[]{0f, 0.6f, 1f}, Shader.TileMode.CLAMP));
            return;
        }
        // The tail is the first `tail` of the gradient (from its open end); past it everything is
        // at full strength. Eased curves, so no level starts or stops with a visible line.
        float tail = Math.min(0.85f, extraTop / (float) h);
        if (levelMasks == null) {
            levelMasks = new Paint[TOP_RAMPS.length];
            for (int i = 0; i < levelMasks.length; i++) {
                levelMasks[i] = new Paint();
                levelMasks[i].setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_IN));
            }
        }
        for (int i = 0; i < TOP_RAMPS.length; i++) {
            levelMasks[i].setShader(easedGradient(from, to, TOP_RAMPS[i][0] * tail, TOP_RAMPS[i][1] * tail,
                    Color.BLACK, 0, 0xFF));
        }
        // The tint fades in over the whole tail, then keeps building up to the edge.
        int[] colors = new int[EASE_STOPS + 1];
        float[] stops = new float[EASE_STOPS + 1];
        int mid = GlassLook.alpha((dark ? 0x52 : 0x48) * milk);
        for (int k = 0; k < EASE_STOPS; k++) {
            float t = k / (float) (EASE_STOPS - 1);
            stops[k] = t * tail;
            colors[k] = withAlpha(base, Math.round(mid * smoothstep(t)));
        }
        stops[EASE_STOPS] = 1f;
        colors[EASE_STOPS] = withAlpha(base, GlassLook.alpha((dark ? 0x9A : 0x8C) * milk));
        fadePaint.setShader(new LinearGradient(0, from, 0, to, colors, stops, Shader.TileMode.CLAMP));
    }

    private static final int EASE_STOPS = 13;

    /** {@code color} at alpha {@code a0} before {@code start}, easing to {@code a1} at {@code end}. */
    private static LinearGradient easedGradient(float from, float to, float start, float end,
                                                int color, int a0, int a1) {
        int[] colors = new int[EASE_STOPS + 2];
        float[] stops = new float[EASE_STOPS + 2];
        colors[0] = withAlpha(color, a0);
        stops[0] = 0f;
        for (int k = 0; k < EASE_STOPS; k++) {
            float t = k / (float) (EASE_STOPS - 1);
            stops[k + 1] = Math.max(stops[k], start + (end - start) * t);
            colors[k + 1] = withAlpha(color, Math.round(a0 + (a1 - a0) * smoothstep(t)));
        }
        stops[EASE_STOPS + 1] = 1f;
        colors[EASE_STOPS + 1] = withAlpha(color, a1);
        return new LinearGradient(0, from, 0, to, colors, stops, Shader.TileMode.CLAMP);
    }

    /** Smootherstep: flat at both ends, so a level eases in with no visible start or end. */
    private static float smoothstep(float t) {
        return t * t * t * (t * (t * 6f - 15f) + 10f);
    }

    private static int withAlpha(int color, int alpha) {
        return (color & 0x00FFFFFF) | (alpha << 24);
    }
}
