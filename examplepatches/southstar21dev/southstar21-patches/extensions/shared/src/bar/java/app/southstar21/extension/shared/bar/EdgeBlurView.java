package app.southstar21.extension.shared.bar;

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
 * iOS 26 "scroll edge effect": content behind the floating tab bar is progressively blurred and
 * faded towards the screen edge, so the glass floats over a soft frosted band instead of sharp
 * content.
 * <p>
 * Sits directly below the bar and re-records the siblings behind it on each frame where something
 * behind it changed, like {@link GlassDrawable} does for the pill.
 */
@SuppressLint({"NewApi", "ViewConstructor"})
final class EdgeBlurView extends View {
    /** How far past the bar the effect fades out. */
    final int extraTop;
    private static final int EXTRA_TOP_DP = 36, BLUR_DP = 16;
    /** How far up the band the blur is at full strength, from its open end. */
    private static final float RAMP = 0.55f;
    /**
     * How far in from each screen side the blurred copy samples, in dp: it is stretched a little so
     * the sides fall outside it. Cards drawn inset from the sides leave gutters there, and the blur
     * clamps at the screen's edge, so the gutters smeared into dark strips down the band.
     */
    private static final float SIDE_DP = 12f;

    /** Edge only: the whole effect is this tall, from the bottom of the screen up. */
    private static final int LIP_DP = 16;
    /** Room recorded above the lip, so the blurs at its open end average real content. */
    private static final int LIP_PAD_DP = 32;
    /** The lip's two levels: how strong each blurs, where it eases in (0 = the open end), and its {@link #SIDE_DP}. */
    private static final float[] LIP_RADII_DP = {1.5f, 6f}, LIP_FROM = {0f, 0.25f}, LIP_SIDES_DP = {0f, 3f};
    /** The tint's share in the lip: at full strength it would paint a solid line. */
    private static final float LIP_TINT = 0.45f;

    /**
     * At the screen's top (see {@link FloatingBar#setTopEdge}): the blur builds up in levels from its open end
     * to the status bar, where each is at full strength. How strong each is, where it eases in and is full, as
     * parts of the tail below the status bar, and its {@link #SIDE_DP}.
     */
    private static final float[] TOP_RADII_DP = {3f, 12f}, TOP_FROM = {0f, 0.25f}, TOP_FULL = {0.6f, 1f},
            TOP_SIDES_DP = {0f, 8f};
    /** How far below the status bar it reaches, and with Edge only. */
    private static final int TOP_TAIL_DP = 28, TOP_LIP_TAIL_DP = 8;
    /** How far into the status bar the tint is full: its icons have to stay readable on anything. */
    private static final float TOP_TINT_FULL = 0.3f;

    final boolean atTop;
    /** At the top: the page only fades, without a blur. */
    private boolean plain;
    private final int blurRadiusPx;
    private final float density;
    private final Paint maskPaint = new Paint();
    private final Paint fadePaint = new Paint();
    private RenderNode backdrop;
    /** What the backdrop recorded, so the blur never draws itself (see {@link RenderLoop}). */
    private RenderLoop.Recording loop;
    private RenderEffect blur;
    private int maskHeight = -1;
    private boolean maskDark, maskLip, dark;
    /** What the page fades to. */
    private int page = Color.WHITE, maskPage;
    /** Edge only is on. */
    private boolean lip;
    private RenderNode[] levels;
    private Paint[] levelMasks;
    /** Copies of the video surfaces under the bar, drawn into their holes; null for none. */
    private SurfaceSnapshots snapshots;
    /** Drawing into another recording (the selection drop's) with this frame's backdrop as it is. */
    private boolean replaying;

    EdgeBlurView(Context context, float density) {
        this(context, density, false);
    }

    EdgeBlurView(Context context, float density, boolean atTop) {
        super(context);
        this.atTop = atTop;
        this.density = density;
        extraTop = Dims.dp(density, EXTRA_TOP_DP);
        blurRadiusPx = Dims.dp(density, BLUR_DP);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        setWillNotDraw(false);
        // Drawn from a layer of its own: on the many frames where nothing under it changed, the
        // window draws the finished blur instead of running it again. Below Android 12 there's no
        // blur, only the tint. The one at the top shows while the page scrolls under it, so it would
        // only pay for the layer.
        if (!atTop && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) setLayerType(LAYER_TYPE_HARDWARE, null);
        maskPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_IN));
    }

    /** What the app says is behind the bar, or null for the views below this one. */
    private BarBackdrop behind;
    private boolean nothingBehind;

    void setBehind(BarBackdrop behind) {
        this.behind = behind;
        invalidate();
    }

    void setSnapshots(SurfaceSnapshots snapshots) {
        if (this.snapshots == snapshots) return;
        this.snapshots = snapshots;
        invalidate();
    }

    void setLip(boolean lip) {
        if (this.lip == lip) return;
        this.lip = lip;
        invalidate();
    }

    /** At the top: whether it blurs, or the page only fades to its color. */
    void setPlain(boolean plain) {
        if (this.plain == plain) return;
        this.plain = plain;
        invalidate();
    }

    /** At the top: how far below the status bar it reaches, in px. */
    int tailPx() {
        return Dims.dp(density, lip ? TOP_LIP_TAIL_DP : TOP_TAIL_DP);
    }

    private float[] radii() {
        return atTop && !lip ? TOP_RADII_DP : LIP_RADII_DP;
    }

    int lipPx() {
        return Dims.dp(density, LIP_DP);
    }

    /** What is under it gets the touches: it may lie far outside the bar's place. */
    @Override
    public boolean dispatchTouchEvent(android.view.MotionEvent event) {
        return false;
    }

    /** @param page the color the page fades to, 0 for black and white */
    void setDark(boolean dark, int page) {
        if (page == 0) page = dark ? Color.BLACK : Color.WHITE;
        if (this.dark == dark && this.page == page) return;
        this.dark = dark;
        this.page = page;
        invalidate();
    }

    private int base() {
        return page;
    }

    /**
     * Draws the band as it is on screen into {@code canvas} without recording what's behind it
     * again: the selection drop records the bar's siblings, this view among them, every frame
     * it's shown, and drawing it the usual way re-recorded the whole page a second time.
     */
    void drawRecorded(Canvas canvas) {
        replaying = true;
        try {
            draw(canvas);
        } finally {
            replaying = false;
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        // Let go of the page's display lists; recorded again on the next draw once attached.
        if (backdrop != null) backdrop.discardDisplayList();
        if (levels != null) for (RenderNode level : levels) level.discardDisplayList();
    }

    /** Of the bar it belongs to. */
    Guard guard = new Guard(t -> BarKit.report("Edge blur", t)); // i18n: skip

    @Override
    public void draw(Canvas canvas) {
        if (guard.broken()) return;
        int depth = canvas.getSaveCount();
        try {
            super.draw(canvas);
        } catch (Throwable t) {
            guard.caught(t, canvas, depth);
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        int w = getWidth(), h = getHeight();
        if (w <= 0 || h <= 0) return;
        updateGradients(h);
        if (!plain && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && canvas.isHardwareAccelerated()) drawBlur(canvas, w, h);
        canvas.drawRect(0, 0, w, h, fadePaint);
    }

    private void drawBlur(Canvas canvas, int w, int h) {
        if (!(getParent() instanceof ViewGroup)) return;
        ViewGroup parent = (ViewGroup) getParent();
        int index = parent.indexOfChild(this);
        if (index < 0 || index == 0 && behind == null) return;
        if (backdrop == null) {
            backdrop = new RenderNode("BarEdgeBlur");
            backdrop.setUseCompositingLayer(true, null);
            blur = RenderEffect.createBlurEffect(blurRadiusPx, blurRadiusPx, Shader.TileMode.CLAMP);
            loop = new RenderLoop.Recording(atTop ? "top edge" : "bottom edge").nodes(backdrop);
        }
        boolean inLevels = lip || atTop;
        int pad = inLevels ? Dims.dp(density, LIP_PAD_DP) : 0;
        if (!replaying || !backdrop.hasDisplayList()) recordBackdrop(parent, index, w, h, pad);
        if (nothingBehind) return;
        // Inside a view it recorded, it would draw itself until the renderer crashes.
        if (!loop.drawIn(this)) return;
        // The lip's levels each blur a sharp copy.
        backdrop.setRenderEffect(inLevels ? null : blur);
        if (inLevels) {
            drawLevels(canvas, w, h, pad);
            return;
        }
        // Fade the blurred copy in from the top so the blur ramps up progressively.
        int layer = canvas.saveLayer(0, 0, w, h, null);
        canvas.drawRenderNode(backdrop);
        canvas.drawRect(0, 0, w, h, maskPaint);
        canvas.restoreToCount(layer);
    }

    /** Light, then stronger further out: each fades in over the one before it. */
    private void drawLevels(Canvas canvas, int w, int h, int pad) {
        float[] radii = radii(), sides = atTop && !lip ? TOP_SIDES_DP : LIP_SIDES_DP;
        if (levels == null || levels.length != radii.length) {
            levels = new RenderNode[radii.length];
            RenderNode[] all = new RenderNode[levels.length + 1];
            all[0] = backdrop;
            for (int i = 0; i < levels.length; i++) {
                float r = radii[i] * density;
                all[i + 1] = levels[i] = new RenderNode("BarEdgeLip" + i); // i18n: skip
                levels[i].setRenderEffect(RenderEffect.createBlurEffect(r, r, Shader.TileMode.CLAMP));
            }
            loop.nodes(all);
        }
        for (int i = 0; i < levels.length; i++) {
            RenderNode level = levels[i];
            level.setPosition(0, 0, w, h + pad);
            RecordingCanvas rc = level.beginRecording(w, h + pad);
            try {
                stretchSides(rc, w, sides[i]);
                rc.drawRenderNode(backdrop);
            } finally {
                level.endRecording();
            }
            int layer = canvas.saveLayer(0, 0, w, h, null);
            canvas.save();
            // The room is at the open end, which is below the one at the top.
            if (!atTop) canvas.translate(0, -pad);
            canvas.drawRenderNode(level);
            canvas.restore();
            canvas.drawRect(0, 0, w, h, levelMasks[i]);
            canvas.restoreToCount(layer);
        }
    }

    /** Widens what's drawn next about the middle, so {@code sideDp} at each side falls outside {@code w}. */
    private void stretchSides(Canvas canvas, int w, float sideDp) {
        float side = sideDp * density;
        if (side > 0f && w > 4f * side) canvas.scale(w / (w - 2f * side), 1f, w / 2f, 0f);
    }

    /** Records the siblings below this view, the part behind it and {@code pad} px past its open end. */
    private void recordBackdrop(ViewGroup parent, int index, int w, int h, int pad) {
        backdrop.setPosition(0, 0, w, h + pad);
        RecordingCanvas rc = backdrop.beginRecording(w, h + pad);
        loop.begin();
        try {
            if (!lip && !atTop) stretchSides(rc, w, SIDE_DP);
            rc.translate(-getLeft() - getTranslationX(), (atTop ? 0 : pad) - getTop() - getTranslationY());
            nothingBehind = false;
            if (behind != null) {
                int save = rc.save();
                nothingBehind = !behind.draw(rc);
                rc.restoreToCount(save);
            }
            for (int i = 0; i < index && behind == null; i++) {
                View child = parent.getChildAt(i);
                if (child.getVisibility() != VISIBLE || child.getAlpha() == 0f) continue;
                // The one at the top is nowhere near this one.
                if (child instanceof EdgeBlurView) continue;
                RenderLoop.recorded(child);
                // Without its videos' own views, which would move their surfaces (see Siblings).
                Siblings.draw(rc, child, true);
            }
            // Videos are holes in the recording: fill them with copies where those work, then the
            // base color (for the window's background) everywhere but uncopied videos.
            if (snapshots != null) {
                snapshots.draw(rc);
                snapshots.drawBase(rc, base());
            } else {
                rc.drawColor(base(), PorterDuff.Mode.DST_OVER);
            }
        } finally {
            loop.end();
            backdrop.endRecording();
        }
    }

    private void updateGradients(int h) {
        if (h == maskHeight && dark == maskDark && lip == maskLip && page == maskPage) return;
        maskHeight = h;
        maskDark = dark;
        maskLip = lip;
        maskPage = page;
        if (lip || atTop) {
            if (levelMasks == null || levelMasks.length != radii().length) {
                levelMasks = new Paint[radii().length];
                for (int i = 0; i < levelMasks.length; i++) {
                    levelMasks[i] = new Paint();
                    levelMasks[i].setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_IN));
                }
            }
            if (atTop) {
                // The tail's share of the band. Edge only's is short: its levels go on into the status bar.
                float tail = Math.min(1f, tailPx() / (float) h);
                for (int i = 0; i < levelMasks.length; i++) {
                    levelMasks[i].setShader(lip ? eased(h, LIP_FROM[i] * tail, 1f, Color.BLACK, 0xFF)
                            : eased(h, TOP_FROM[i] * tail, TOP_FULL[i] * tail, Color.BLACK, 0xFF));
                }
                fadePaint.setShader(eased(h, 0f, tail + (1f - tail) * TOP_TINT_FULL, base(), dark ? 0xB0 : 0xA0));
                return;
            }
            for (int i = 0; i < levelMasks.length; i++) levelMasks[i].setShader(eased(h, LIP_FROM[i], 1f, Color.BLACK, 0xFF));
            fadePaint.setShader(eased(h, 0f, 1f, base(), Math.round((dark ? 0xB0 : 0xA0) * LIP_TINT)));
            return;
        }
        maskPaint.setShader(new LinearGradient(0, 0, 0, h, new int[]{Color.TRANSPARENT, Color.BLACK, Color.BLACK},
                new float[]{0f, RAMP, 1f}, Shader.TileMode.CLAMP));
        int color = base() & 0x00FFFFFF;
        fadePaint.setShader(new LinearGradient(0, 0, 0, h,
                new int[]{color, color | (dark ? 0x70 : 0x60) << 24, color | (dark ? 0xB0 : 0xA0) << 24},
                new float[]{0f, 0.6f, 1f}, Shader.TileMode.CLAMP));
    }

    private static final int EASE_STOPS = 13;

    /**
     * Nothing before {@code start} (0..1 from the band's open end to the screen's edge), then easing to
     * {@code color} at {@code alpha}, which it has from {@code full} on.
     */
    private LinearGradient eased(int h, float start, float full, int color, int alpha) {
        int[] colors = new int[EASE_STOPS + 1];
        float[] stops = new float[EASE_STOPS + 1];
        colors[0] = color & 0x00FFFFFF;
        for (int k = 0; k < EASE_STOPS; k++) {
            float t = k / (float) (EASE_STOPS - 1);
            stops[k + 1] = start + (full - start) * t;
            // Flat at both ends, so nothing starts or stops with a visible line.
            float e = t * t * t * (t * (t * 6f - 15f) + 10f);
            colors[k + 1] = color & 0x00FFFFFF | Math.round(alpha * e) << 24;
        }
        return new LinearGradient(0, atTop ? h : 0, 0, atTop ? 0 : h, colors, stops, Shader.TileMode.CLAMP);
    }
}
