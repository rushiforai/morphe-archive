package app.southstar21.extension.youtubemusic.liquidglass;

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
import app.southstar21.extension.shared.liquidglass.Siblings;
import app.southstar21.extension.shared.liquidglass.SurfaceSnapshots;
import app.southstar21.extension.shared.settings.Dims;

/**
 * iOS 26 "scroll edge effect": content behind the floating tab bar
 * is progressively blurred and faded towards the screen edge, so the glass floats over a
 * soft frosted band instead of sharp content.
 * <p>
 * Sits directly below the bar and re-records the siblings behind it when they may have moved,
 * like {@link LiquidGlassDrawable} does for the pill.
 */
@SuppressLint({"NewApi", "ViewConstructor"})
final class EdgeBlurView extends View {
    /** How far past the bar the effect fades out. */
    final int extraTop;
    private final int blurRadiusPx;

    private final Paint maskPaint = new Paint();
    private final Paint fadePaint = new Paint();
    /** The backdrop is recorded this many times smaller on each side (see recordBackdrop). */
    private static final int DOWNSAMPLE = 8;

    /** Edge only: the whole effect is a lip this tall, measured from the bottom of the screen. */
    private static final float EDGE_BAND_DP = 16f;
    /** Its two levels, light and stronger, and where each eases in (0 = its open end, 1 = the edge). */
    private static final float[] EDGE_RADII_DP = {1.5f, 6f};
    private static final float[] EDGE_FROM = {0f, 0.25f};
    /** The band's edge tint, held back: squeezed into a few dp it would paint a solid bar. */
    private static final float EDGE_TINT_SCALE = 0.45f;
    /** Recorded above the lip's open end, so the blurs there average real content. */
    private static final float EDGE_PAD_DP = 32f;

    private final float density;
    private boolean edgeOnly, maskEdge;
    private RenderNode sharp;
    private RenderNode[] levels;
    private Paint[] levelMasks;

    private RenderNode backdrop;
    private int maskHeight = -1;
    private boolean maskDark;
    private boolean dark;

    EdgeBlurView(Context context, float density) {
        super(context);
        this.density = density;
        this.extraTop = Dims.dp(density, 36);
        this.blurRadiusPx = Dims.dp(density, 16);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        setWillNotDraw(false);
        maskPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_IN));
    }

    /** Edge only: a thin lip at the screen's edge instead of the band behind the bar. */
    void setEdgeOnly(boolean on) {
        if (edgeOnly == on) return;
        edgeOnly = on;
        drop();
        invalidate();
    }

    /** The view's height: the lip's, or {@code band} and the room it fades out over. */
    int heightFor(int band) {
        return edgeOnly ? Dims.dp(density, EDGE_BAND_DP) : band + extraTop;
    }

    /** Lets go of what was recorded, for while it isn't shown. */
    void drop() {
        backdropStale = true;
        backdrop = null;
        sharp = null;
        levels = null;
    }

    /** Copies of the video surfaces under the bar, drawn into their holes; null for none. */
    private SurfaceSnapshots snapshots;

    void setSnapshots(SurfaceSnapshots snapshots) {
        this.snapshots = snapshots;
    }

    void setDark(boolean dark) {
        if (this.dark == dark) return;
        this.dark = dark;
        refreshBackdrop();
    }

    /** What's behind may have changed: record it again on the next draw. */
    void refreshBackdrop() {
        backdropStale = true;
        invalidate();
    }

    /**
     * Set when the backdrop must be recorded again. Other redraws (the hole following the
     * docked player as it opens) reuse the blurred backdrop as it is.
     */
    private boolean backdropStale = true;
    private int recordedW, recordedH;

    /** Left clear, in this view's coordinates: the docked player's capsule (empty for none). */
    private final android.graphics.RectF hole = new android.graphics.RectF();
    private final android.graphics.Path holePath = new android.graphics.Path();

    /**
     * Keeps the effect off {@code left, top, right, bottom} (a capsule): the docked player sits
     * below this view, and would otherwise be blurred and darkened with the content.
     */
    void setHole(float left, float top, float right, float bottom) {
        if (hole.left == left && hole.top == top && hole.right == right && hole.bottom == bottom) return;
        hole.set(left, top, right, bottom);
        holePath.reset();
        if (!hole.isEmpty()) {
            float r = hole.height() / 2f;
            holePath.addRoundRect(hole, r, r, android.graphics.Path.Direction.CW);
        }
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;
        updateGradients(h);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && canvas.isHardwareAccelerated()) {
            drawEffect(canvas, w, h);
            return;
        }
        int save = canvas.save();
        if (!hole.isEmpty()) canvas.clipOutPath(holePath);
        canvas.drawRect(0, 0, w, h, fadePaint);
        canvas.restoreToCount(save);
    }

    /**
     * The effect is one node: the blurred, faded and darkened backdrop in a small layer of its own
     * (see recordBackdrop), recorded again only when what's behind may have changed. Every other
     * frame the app draws, the GPU puts the finished layer on screen, scaled up. The docked
     * player's hole is a clip on the way out, which after the blur keeps its edge sharp (the
     * hole can't be part of the layer: the blur would fill it in again).
     */
    private void drawEffect(Canvas canvas, int w, int h) {
        // Recorded again only when what's behind may have moved: the hole following the docked
        // player as it opens reuses the blurred backdrop as it is.
        boolean reuse = !backdropStale && w == recordedW && h == recordedH
                && backdrop != null && backdrop.hasDisplayList();
        boolean blurred = reuse || recordBackdrop(w, h);
        int save = canvas.save();
        if (!hole.isEmpty()) canvas.clipOutPath(holePath);
        if (!blurred) {
            // Nothing to blur yet: the fade alone.
            canvas.drawRect(0, 0, w, h, fadePaint);
            canvas.restoreToCount(save);
            return;
        }
        if (!edgeOnly) canvas.scale(DOWNSAMPLE, DOWNSAMPLE);
        canvas.drawRenderNode(backdrop);
        canvas.restoreToCount(save);
    }

    /**
     * The bar's slide fades this view, which has one drawing op (the layer): the fade goes
     * straight onto it, without an offscreen pass the size of the view first.
     */
    @Override
    public boolean hasOverlappingRendering() {
        return false;
    }

    /**
     * Records the siblings behind this view into {@link #backdrop}, faded in from the top by the
     * mask and blurred. The blur is wide, so it's recorded at an eighth of the size on each side,
     * with no visible difference once blurred: far fewer pixels to draw and blur, and a blur
     * small enough for the GPU to do in two passes (a wider one first scales down and back up).
     * The mask and the darkening fade are drawn in the same small layer, before the blur (both
     * are smooth, so the blur changes nothing visible), rather than in passes of their own.
     * False if there's nothing to record.
     */
    private boolean recordBackdrop(int w, int h) {
        if (!(getParent() instanceof ViewGroup)) return false;
        ViewGroup parent = (ViewGroup) getParent();
        int index = parent.indexOfChild(this);
        if (index <= 0) return false;
        backdropStale = false;
        recordedW = w;
        recordedH = h;

        if (edgeOnly) {
            recordLip(parent, index, w, h);
            return true;
        }

        if (backdrop == null) {
            backdrop = new RenderNode("LiquidGlassEdgeBlur");
            backdrop.setUseCompositingLayer(true, null);
            backdrop.setRenderEffect(RenderEffect.createBlurEffect(
                    blurRadiusPx / (float) DOWNSAMPLE, blurRadiusPx / (float) DOWNSAMPLE, Shader.TileMode.CLAMP));
        }

        int sw = (w + DOWNSAMPLE - 1) / DOWNSAMPLE;
        int sh = (h + DOWNSAMPLE - 1) / DOWNSAMPLE;
        backdrop.setPosition(0, 0, sw, sh);
        RecordingCanvas rc = backdrop.beginRecording(sw, sh);
        try {
            rc.scale(1f / DOWNSAMPLE, 1f / DOWNSAMPLE);
            drawBehind(rc, parent, index, 0);
            // Fade the blurred copy in from the top so the blur ramps up progressively.
            rc.drawRect(0, 0, w, h, maskPaint);
            // Then the darkening fade over it.
            rc.drawRect(0, 0, w, h, fadePaint);
        } finally {
            backdrop.endRecording();
        }
        return true;
    }

    /** The siblings behind this view, moved {@code down} px. */
    private void drawBehind(RecordingCanvas rc, ViewGroup parent, int index, int down) {
        int content = rc.save();
        rc.translate(-getLeft() - getTranslationX(), down - getTop() - getTranslationY());
        for (int i = 0; i < index; i++) {
            View child = parent.getChildAt(i);
            if (child.getVisibility() != VISIBLE || child.getAlpha() == 0f) continue;
            if (child instanceof EdgeBlurView) continue;
            Siblings.draw(rc, child);
        }
        // Videos are holes in the recording: fill them with copies where those work, then
        // the base color (for the window's background) everywhere but uncopied videos.
        if (snapshots != null) {
            snapshots.draw(rc);
            snapshots.drawBase(rc, dark ? Color.BLACK : Color.WHITE);
        } else {
            rc.drawColor(dark ? Color.BLACK : Color.WHITE, PorterDuff.Mode.DST_OVER);
        }
        rc.restoreToCount(content);
    }

    /**
     * Edge only, as one node like the band: what's behind blurred lightly and stronger, each eased
     * in towards the edge, and the tint over them. At its full size, for its blurs are small.
     */
    private void recordLip(ViewGroup parent, int index, int w, int h) {
        if (backdrop == null) {
            backdrop = new RenderNode("LiquidGlassEdgeLip");
            backdrop.setUseCompositingLayer(true, null);
            sharp = new RenderNode("LiquidGlassEdgeLipSharp");
            levels = new RenderNode[EDGE_RADII_DP.length];
            for (int i = 0; i < levels.length; i++) {
                levels[i] = new RenderNode("LiquidGlassEdgeLipLevel" + i);
                float r = EDGE_RADII_DP[i] * density;
                levels[i].setRenderEffect(RenderEffect.createBlurEffect(r, r, Shader.TileMode.CLAMP));
            }
        }
        int pad = Dims.dp(density, EDGE_PAD_DP), tall = h + pad;
        sharp.setPosition(0, 0, w, tall);
        RecordingCanvas rc = sharp.beginRecording(w, tall);
        try {
            drawBehind(rc, parent, index, pad);
        } finally {
            sharp.endRecording();
        }
        for (RenderNode level : levels) {
            level.setPosition(0, 0, w, tall);
            rc = level.beginRecording(w, tall);
            try {
                rc.drawRenderNode(sharp);
            } finally {
                level.endRecording();
            }
        }
        backdrop.setPosition(0, 0, w, h);
        rc = backdrop.beginRecording(w, h);
        try {
            for (int i = 0; i < levels.length; i++) {
                int layer = rc.saveLayer(0, 0, w, h, null);
                rc.translate(0, -pad);
                rc.drawRenderNode(levels[i]);
                rc.translate(0, pad);
                rc.drawRect(0, 0, w, h, levelMasks[i]);
                rc.restoreToCount(layer);
            }
            rc.drawRect(0, 0, w, h, fadePaint);
        } finally {
            backdrop.endRecording();
        }
    }

    private static final int EASE_STOPS = 13;

    /** From nothing at {@code start} (a fraction of {@code h}), easing to {@code color} at {@code alpha} at the edge. */
    private static LinearGradient eased(int h, float start, int color, int alpha) {
        int[] colors = new int[EASE_STOPS];
        float[] stops = new float[EASE_STOPS];
        for (int k = 0; k < EASE_STOPS; k++) {
            float t = k / (float) (EASE_STOPS - 1);
            stops[k] = start + (1f - start) * t;
            // Flat at both ends, so nothing starts or stops with a visible line.
            colors[k] = withAlpha(color, Math.round(alpha * t * t * t * (t * (t * 6f - 15f) + 10f)));
        }
        return new LinearGradient(0, 0, 0, h, colors, stops, Shader.TileMode.CLAMP);
    }

    private void updateGradients(int h) {
        if (h == maskHeight && dark == maskDark && edgeOnly == maskEdge) return;
        maskHeight = h;
        maskDark = dark;
        maskEdge = edgeOnly;
        if (edgeOnly) {
            levelMasks = new Paint[EDGE_FROM.length];
            for (int i = 0; i < levelMasks.length; i++) {
                levelMasks[i] = new Paint();
                levelMasks[i].setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_IN));
                levelMasks[i].setShader(eased(h, EDGE_FROM[i], Color.BLACK, 0xFF));
            }
            fadePaint.setShader(eased(h, 0f, dark ? Color.BLACK : Color.WHITE,
                    Math.round((dark ? 0xB0 : 0xA0) * EDGE_TINT_SCALE)));
            return;
        }
        // Gradients run from the open end (no effect) towards the screen edge (full effect).
        maskPaint.setShader(new LinearGradient(0, 0, 0, h,
                new int[]{Color.TRANSPARENT, Color.BLACK, Color.BLACK},
                new float[]{0f, 0.55f, 1f}, Shader.TileMode.CLAMP));
        int base = dark ? Color.BLACK : Color.WHITE;
        fadePaint.setShader(new LinearGradient(0, 0, 0, h,
                new int[]{withAlpha(base, 0), withAlpha(base, dark ? 0x70 : 0x60),
                        withAlpha(base, dark ? 0xB0 : 0xA0)},
                new float[]{0f, 0.6f, 1f}, Shader.TileMode.CLAMP));
    }

    private static int withAlpha(int color, int alpha) {
        return (color & 0x00FFFFFF) | (alpha << 24);
    }
}
