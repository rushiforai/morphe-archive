package app.southstar21.extension.instagram.liquidglass;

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
import app.southstar21.extension.instagram.compat.Yields;
import app.southstar21.extension.shared.liquidglass.SurfaceSnapshots;
import app.southstar21.extension.shared.settings.Dims;

/**
 * iOS 26 "scroll edge effect": content behind the floating tab bar (or a header at the top)
 * is progressively blurred and faded towards the screen edge, so the glass floats over a
 * soft frosted band instead of sharp content.
 * <p>
 * Sits directly below the bar (or header) and re-records the siblings behind it on each frame
 * where something behind it changed, like {@link LiquidGlassDrawable} does for the pill.
 */
@SuppressLint({"NewApi", "ViewConstructor"})
final class EdgeBlurView extends View {
    /** How far past the bar (or header) the effect fades out. */
    int extraTop;
    /** At the top of the screen: the effect is strongest at the view's top edge. */
    private final boolean atTop;
    private final int blurRadiusPx;
    private final float density;
    /** Look draws the feed's rows inset from the sides, so the levels stretch past the gutters. */
    private final boolean stretch = app.southstar21.extension.instagram.look.PostShapes.insetRows();

    private final Paint maskPaint = new Paint();
    private final Paint fadePaint = new Paint();
    private RenderNode backdrop;
    /** What the backdrop recorded, so the blur never draws itself (see {@link RenderLoop}). */
    private RenderLoop.Recording loop;
    /** The blur is drawn plain for HushGram's frosted bands (see {@link #drawBlur}). */
    private boolean standingDown;
    private RenderEffect blur;
    /**
     * The top variant's progressive blur: the content blurred lightly, medium and strongly, each
     * faded in a little further up, so the blur builds up smoothly instead of a single blurred
     * copy fading over sharp content (which shows both at once where it ends).
     */
    private static final float[] TOP_RADII_DP = {1.5f, 4f, 9f, 16f};
    /** Where each level fades in, as fractions of the tail below the header (0 = its open end). */
    private static final float[][] TOP_RAMPS = {{0f, 0.4f}, {0.15f, 0.6f}, {0.35f, 0.85f}, {0.55f, 1f}};
    /**
     * Edge only (see GlassLook): the whole effect is this tall, measured from the physical screen
     * edge. Wide enough that the blur eases out as a lip, not a hairline.
     */
    private static final float EDGE_BAND_DP = 16f;
    /**
     * Two levels, not four. The light one is the long band's lightest; the second stays well
     * under the band so the lip frosts without the heavy blurs that stutter Explore.
     */
    private static final float[] EDGE_RADII_DP = {1.5f, 6f};
    /** Each level across the whole lip (0 = its open end, 1 = the screen edge), with no plateau. */
    private static final float[][] EDGE_RAMPS = {{0f, 1f}, {0.25f, 1f}};
    /**
     * The long band's edge tint, held back. Squeezed into a few dp those alphas paint a solid
     * bar; this leaves a hint of milk on the lip.
     */
    private static final float EDGE_TINT_SCALE = 0.45f;
    /**
     * Room recorded past the tail's open end, so the blurs there average real content instead of
     * the recording's clamped last row (which smeared into a visible line where the blur ends).
     */
    private static final float TOP_PAD_DP = 32f;

    /** How far below its bottom edge the top variant records (see {@link #TOP_PAD_DP}), in px. */
    static int topPad(float density) {
        return Dims.dp(density, TOP_PAD_DP);
    }

    /**
     * How far in from each screen side each level samples, in dp: its copy of the content is
     * stretched a little so the sides fall outside it. Rows drawn inset from the sides (rounded
     * posts, cards) leave gutters there, and the blur clamps at the screen's edge, so the gutters
     * smeared into dark strips down the band, with the media's corners as bright shoulders where
     * the band ends. The lightest level stays true to the sharp content at the band's open end.
     */
    private static final float[] TOP_SIDE_DP = {0f, 3f, 7f, 12f};
    /** The same for the bottom band's single blur, which fades in over the sharp content. */
    private static final float BOTTOM_SIDE_DP = 12f;
    private RenderNode[] levels;
    private Paint[] levelMasks;
    private int maskHeight = -1;
    private boolean maskDark;
    private boolean dark;
    /** The header's Frost, Milk and Reach (see GlassLook), and the GlassLook version they're from. */
    private float frost = Float.NaN, milk = Float.NaN, reach = Float.NaN;
    /** -1 until the first read, so a bottom lip still picks up a saved Edge only. */
    private int lookVersion = -1;
    /** Edge only is on: both bands are the short lip. Off, the drawing below is the long band. */
    private boolean edgeLip;
    /** Thin top edge, top lip only: 16dp from the physical edge, status bar uncovered. */
    private boolean thinLip;
    /** The gradients were built for Edge only, so a toggle rebuilds them. */
    private boolean maskEdge;
    /** The gradients were built for Thin top edge. */
    private boolean maskThin;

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
            this.extraTop = Dims.dp(density, 36);
        }
        this.blurRadiusPx = Dims.dp(density, 16);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        setWillNotDraw(false);
        // Drawn from a layer of its own: on the many frames where nothing under it changed (a video
        // playing elsewhere on the page), the window draws the finished blur instead of running
        // every level's blur again. Below Android 12 there's no blur, only the tint.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) setLayerType(LAYER_TYPE_HARDWARE, null);
        maskPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_IN));
    }

    /**
     * Reads the look again if GlassLook changed since. A cheap int compare otherwise, so it's
     * done every frame. The bottom lip has no Frost of its own; it only watches Edge only.
     */
    void syncLook() {
        if (lookVersion != GlassLook.version()) readLook();
    }

    /** Edge only is on. Call {@link #syncLook()} first: the flag is whatever was read then. */
    boolean edgeOnly() {
        return edgeLip;
    }

    /** Thin top edge applies. Call {@link #syncLook()} first. Always false on the bottom lip. */
    boolean thinTop() {
        return thinLip;
    }

    /** The lip's height in px. */
    int edgeBandPx() {
        return Dims.dp(density, EDGE_BAND_DP);
    }

    /**
     * Reads the header's Frost, Milk and Reach, Edge only and Thin top edge. Its blur radii, tint
     * and tail follow on this frame; the blur effects are only made again when Frost changed.
     * While Edge only is off the tail is exactly what it was before that setting existed. The
     * bottom lip only watches Edge only.
     */
    private void readLook() {
        lookVersion = GlassLook.version();
        boolean edge = GlassLook.edgeOnly();
        if (!atTop) {
            if (edge == edgeLip) return;
            edgeLip = edge;
            levels = null;
            levelMasks = null;
            maskHeight = -1;
            invalidate();
            return;
        }
        boolean thin = GlassLook.thinTopEdge();
        float f = GlassLook.frost(GlassLook.HEADER);
        float m = GlassLook.milk(GlassLook.HEADER);
        float r = GlassLook.headerReach();
        if (f == frost && m == milk && r == reach && edge == edgeLip && thin == thinLip) return;
        boolean edgeChanged = edge != edgeLip;
        boolean thinChanged = thin != thinLip;
        edgeLip = edge;
        thinLip = thin;
        if (edgeChanged) {
            // A different number of levels: build them again rather than retint the old ones.
            levels = null;
            levelMasks = null;
            invalidate();
        } else if (thinChanged) {
            invalidate();
        } else if (f != frost) {
            levelEffectsFor = -1;
        }
        frost = f;
        milk = m;
        reach = r;
        extraTop = Math.round(28 * reach * density);
        maskHeight = -1;
    }

    private RenderEffect levelBlur(int level, float frost) {
        float dp = (edgeLip ? EDGE_RADII_DP : TOP_RADII_DP)[level];
        float r = dp * frost * density;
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

    /** Drawing into another recording (the selection drop's) with this frame's backdrop as it is. */
    private boolean replaying;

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
        if (levels != null) {
            for (RenderNode level : levels) level.discardDisplayList();
        }
    }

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
        // HushGram's frosted bands record the views under the tab bar, this one included, and
        // are drawn on the page this one records: each would draw the other, and Instagram
        // closes in Android's renderer. Plain while one is set, with nothing kept recorded.
        if (!atTop && Yields.bottomEdgesYieldNow()) {
            if (!standingDown) {
                standingDown = true;
                if (backdrop != null) backdrop.discardDisplayList();
                if (levels != null) for (RenderNode level : levels) level.discardDisplayList();
                if (loop != null) loop.clear();
            }
            return;
        }
        standingDown = false;
        ViewGroup parent = (ViewGroup) getParent();
        int index = parent.indexOfChild(this);
        if (index <= 0) return;

        if (backdrop == null) {
            backdrop = new RenderNode("LiquidGlassEdgeBlur");
            backdrop.setUseCompositingLayer(true, null);
            blur = RenderEffect.createBlurEffect(blurRadiusPx, blurRadiusPx, Shader.TileMode.CLAMP);
        }

        float originX = getLeft() + getTranslationX();
        float originY = getTop() + getTranslationY();
        // The top variant records a little further down than it draws (see TOP_PAD_DP). A bottom
        // lip records the same amount past its open end, which is up, above the view.
        int pad = atTop || edgeLip ? Dims.dp(density, TOP_PAD_DP) : 0;
        int padBefore = edgeLip && !atTop ? pad : 0;
        int rh = h + pad;
        if (loop == null) loop = new RenderLoop.Recording(atTop ? "top edge" : "bottom edge").nodes(backdrop);
        if (!replaying || !backdrop.hasDisplayList()) {
            recordBackdrop(parent, index, w, rh, originX, originY, padBefore);
        }
        // Inside a view it recorded, it would draw itself until the renderer crashes.
        if (!loop.drawIn(this)) return;
        if (atTop || edgeLip) {
            // The single-blur path leaves its effect on the recording. The levels blur a sharp copy.
            if (!atTop) backdrop.setRenderEffect(null);
            drawLevels(canvas, w, h, rh);
            return;
        }
        backdrop.setRenderEffect(blur);

        // Fade the blurred copy in from the top so the blur ramps up progressively.
        int layer = canvas.saveLayer(0, 0, w, h, null);
        canvas.drawRenderNode(backdrop);
        canvas.drawRect(0, 0, w, h, maskPaint);
        canvas.restoreToCount(layer);
    }

    private RenderNode[] withBackdrop(RenderNode[] levels) {
        RenderNode[] all = new RenderNode[levels.length + 1];
        all[0] = backdrop;
        System.arraycopy(levels, 0, all, 1, levels.length);
        return all;
    }

    /** Records the siblings below this view, the part behind it and {@code rh - h} past its open end. */
    private void recordBackdrop(ViewGroup parent, int index, int w, int rh, float originX, float originY,
                                int padBefore) {
        backdrop.setPosition(0, 0, w, rh);
        RecordingCanvas rc = backdrop.beginRecording(w, rh);
        loop.begin();
        try {
            // The top variant's levels, and a lip's, each stretch their own copy (see TOP_SIDE_DP).
            if (!atTop && !edgeLip) stretchSides(rc, w, BOTTOM_SIDE_DP);
            rc.translate(-originX, -originY + padBefore);
            for (int i = 0; i < index; i++) {
                View child = parent.getChildAt(i);
                if (child.getVisibility() != VISIBLE || child.getAlpha() == 0f) continue;
                if (child instanceof EdgeBlurView) continue;
                int save = rc.save();
                rc.translate(child.getLeft() + child.getTranslationX(), child.getTop() + child.getTranslationY());
                RenderLoop.recorded(child);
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
            loop.end();
            backdrop.endRecording();
        }
    }

    /** Light to strong: each level covers the one before it where it has fully faded in. */
    private void drawLevels(Canvas canvas, int w, int h, int rh) {
        // The bottom has no Frost slider; its lip uses the radii as they are.
        float levelFrost = atTop ? frost : 1f;
        int count = edgeLip ? EDGE_RADII_DP.length : TOP_RADII_DP.length;
        // The bottom lip's recording starts above the view, so shift it back when drawing.
        int padBefore = edgeLip && !atTop ? rh - h : 0;
        // Not for a band squeezed shorter than the view, nor a shifted one: the masks in the
        // effects aren't scaled or moved.
        boolean blend = (extent <= 0 || extent >= h) && padBefore == 0;
        if (levels == null || levels.length != count) {
            levels = new RenderNode[count];
            for (int i = 0; i < levels.length; i++) levels[i] = new RenderNode("LiquidGlassEdgeBlurLevel" + i);
            levelEffectsFor = -1;
            if (loop != null) loop.nodes(withBackdrop(levels));
        }
        int key = blend ? maskVersion : -2;
        if (levelEffectsFor != key) {
            levelEffectsFor = key;
            for (int i = 0; i < levels.length; i++) {
                RenderEffect effect = levelBlur(i, levelFrost);
                // The mask is part of the effect: the level is blurred and faded in one go, with
                // no layer of its own to fade it in.
                if (blend) {
                    effect = RenderEffect.createBlendModeEffect(effect,
                            RenderEffect.createShaderEffect(levelMasks[i].getShader()),
                            android.graphics.BlendMode.DST_IN);
                }
                levels[i].setRenderEffect(effect);
            }
        }
        for (int i = 0; i < levels.length; i++) {
            RenderNode level = levels[i];
            level.setPosition(0, 0, w, rh);
            RecordingCanvas rc = level.beginRecording(w, rh);
            try {
                stretchSides(rc, w, TOP_SIDE_DP[i]);
                rc.drawRenderNode(backdrop);
            } finally {
                level.endRecording();
            }
            if (blend) {
                canvas.drawRenderNode(level);
                continue;
            }
            int layer = canvas.saveLayer(0, 0, w, h, null);
            if (padBefore != 0) {
                canvas.save();
                canvas.translate(0, -padBefore);
                canvas.drawRenderNode(level);
                canvas.restore();
            } else {
                canvas.drawRenderNode(level);
            }
            canvas.drawRect(0, 0, w, h, levelMasks[i]);
            canvas.restoreToCount(layer);
        }
    }

    /** Bumped whenever the level masks are made again, and the one the level effects were made with. */
    private int maskVersion, levelEffectsFor = -1;

    /** Widens what's drawn next about the center so {@code sideDp} at each side falls outside {@code w}. */
    private void stretchSides(Canvas canvas, int w, float sideDp) {
        float side = sideDp * density;
        if (!stretch || side <= 0f || w <= 4f * side) return;
        canvas.scale(w / (w - 2f * side), 1f, w / 2f, 0f);
    }

    private void updateGradients(int h) {
        if (h == maskHeight && dark == maskDark && edgeLip == maskEdge && thinLip == maskThin) return;
        maskHeight = h;
        maskDark = dark;
        maskEdge = edgeLip;
        maskThin = thinLip;
        if (edgeLip) {
            updateEdgeGradients(h);
            return;
        }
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
        float tail = Math.min(0.7f, extraTop / (float) h);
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
        maskVersion++;
        // The tint fades in over the whole tail, then keeps building up to the edge.
        int[] colors = new int[EASE_STOPS + 1];
        float[] stops = new float[EASE_STOPS + 1];
        int mid = GlassLook.alpha((dark ? 0x70 : 0x60) * milk);
        for (int k = 0; k < EASE_STOPS; k++) {
            float t = k / (float) (EASE_STOPS - 1);
            stops[k] = t * tail;
            colors[k] = withAlpha(base, Math.round(mid * smoothstep(t)));
        }
        stops[EASE_STOPS] = 1f;
        colors[EASE_STOPS] = withAlpha(base, GlassLook.alpha((dark ? 0xB0 : 0xA0) * milk));
        fadePaint.setShader(new LinearGradient(0, from, 0, to, colors, stops, Shader.TileMode.CLAMP));
    }

    /**
     * The lip: every level eases across the whole band, and the tint is the long band's edge
     * alphas pulled down (see {@link #EDGE_TINT_SCALE}) so the short band doesn't turn into a veil.
     * The header's Milk still scales its tint; the bar's lip never had a Milk of its own.
     */
    private void updateEdgeGradients(int h) {
        float from = atTop ? h : 0;
        float to = atTop ? 0 : h;
        // The top lip runs over the status bar too, at full strength so the clock and icons stay
        // readable over the feed, and eases out over its own height below it. Thin top edge fades
        // across the whole 16dp lip instead (tail 1), the way it did before that cover.
        float tail = atTop && !thinLip ? Math.min(1f, edgeBandPx() / (float) h) : 1f;
        int base = dark ? Color.BLACK : Color.WHITE;
        float peak = (dark ? 0xB0 : 0xA0) * EDGE_TINT_SCALE;
        if (atTop) peak *= milk;
        // onDraw shifts whatever shader is installed; the levels use their own masks.
        maskPaint.setShader(easedGradient(from, to, 0f, tail, Color.BLACK, 0, 0xFF));
        if (levelMasks == null || levelMasks.length != EDGE_RAMPS.length) {
            levelMasks = new Paint[EDGE_RAMPS.length];
            for (int i = 0; i < levelMasks.length; i++) {
                levelMasks[i] = new Paint();
                levelMasks[i].setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_IN));
            }
        }
        for (int i = 0; i < EDGE_RAMPS.length; i++) {
            levelMasks[i].setShader(easedGradient(from, to, EDGE_RAMPS[i][0] * tail, EDGE_RAMPS[i][1] * tail,
                    Color.BLACK, 0, 0xFF));
        }
        maskVersion++;
        fadePaint.setShader(easedGradient(from, to, 0f, tail, base, 0, GlassLook.alpha(peak)));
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
