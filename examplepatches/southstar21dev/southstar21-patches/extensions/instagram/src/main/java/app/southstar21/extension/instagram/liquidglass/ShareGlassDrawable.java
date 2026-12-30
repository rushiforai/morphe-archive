package app.southstar21.extension.instagram.liquidglass;

import android.annotation.SuppressLint;
import android.graphics.BlendMode;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.PorterDuff;
import android.graphics.RecordingCanvas;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.view.SurfaceView;
import android.view.View;
import android.view.ViewGroup;

import app.southstar21.extension.shared.liquidglass.Siblings;

/**
 * The share sheet's glass, iOS 26 style: a sheet of frosted glass as wide as the screen with
 * rounded top corners, its bottom running off the screen.
 * <p>
 * It is the background of the sheet's content root, the view Instagram slides up and down, so it
 * follows every open, drag and close exactly. Each time it draws, it records everything drawn
 * below the sheet (the siblings under it at every level up to the window, minus the bottom
 * sheet's dimmer) into a RenderNode at reduced resolution, blurs it strongly, lays the material
 * on top and adds a fine rim along the top edge. Only the part of the sheet on screen is drawn.
 * <p>
 * The finished glass is kept in a RenderNode ({@link #sheetNode()}) that the bottom action row's
 * {@link Band} draws again under the row, so the row sits on the same glass without a seam.
 * Android 12 gets the blurred glass, older versions an opaque material (and no glass under the
 * action row or below the container).
 */
@SuppressLint("NewApi")
final class ShareGlassDrawable extends Drawable {
    /** iOS 26's sheet corner (GlassLook's default roundness). */
    static final float CORNER_DP = 30f;
    /** A thick frosted material: the feed behind shows as soft color only. */
    private static final float BLUR_DP = 44f;
    /** The backdrop is recorded and blurred at this fraction of the screen's resolution. */
    private static final float SCALE = 0.4f;
    /** How far down the top rim and sheen run. */
    private static final float RIM_FADE_DP = 28f;
    private static final float SHEEN_DP = 90f;

    private final View host;
    private final float density;
    /**
     * This sheet's look (see GlassLook): the blur, the material's alpha, the rim and sheen
     * alphas, and the top corners. Read again when GlassLook's version changes.
     */
    private int part;
    private float frost = 1f, cornerPx;
    float milk = 1f, rim = 1f;
    private int lookVersion;
    private View skip;
    private boolean dark;

    private final int[] loc = new int[2];

    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint tintPaint = new Paint();
    private final Paint sheenPaint = new Paint();
    private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    /** A sibling's bounds as it shows, scaled and rotated, while recording what's below the sheet. */
    private final RectF shown = new RectF();
    private final Matrix matrix = new Matrix();
    private LinearGradient sheenShader, rimShader;
    private boolean shadersDark;

    private RenderNode backdrop;
    private RenderNode sheet;
    private RenderEffect effect;
    private int effectBlur = -1;
    private final Outline outline = new Outline();
    private int outlineW = -1, outlineH = -1;
    private int drawnH;

    /** The share menu's glass. */
    ShareGlassDrawable(View host, float density) {
        this(host, density, GlassLook.SHARE);
    }

    /** @param part {@link GlassLook#SHARE} or {@link GlassLook#COMMENTS} */
    ShareGlassDrawable(View host, float density, int part) {
        this.host = host;
        this.density = density;
        this.part = part;
        readLook();
        rimPaint.setStyle(Paint.Style.STROKE);
    }

    /** Which sheet's look it wears: {@link GlassLook#SHARE} or {@link GlassLook#COMMENTS}. */
    void setPart(int part) {
        if (this.part == part) return;
        this.part = part;
        readLook();
        invalidateSelf();
    }

    /** Reads the look again if GlassLook changed since: a cheap int compare otherwise. */
    void syncLook() {
        if (lookVersion != GlassLook.version()) readLook();
    }

    private void readLook() {
        lookVersion = GlassLook.version();
        frost = GlassLook.frost(part);
        milk = GlassLook.milk(part);
        float r = GlassLook.rim(part);
        // The sheen and rim gradients are made again for a new Rim light, the outline for new corners.
        if (r != rim) sheenShader = null;
        rim = r;
        float corner = (part == GlassLook.COMMENTS ? GlassLook.commentsCornerDp() : GlassLook.shareCornerDp()) * density;
        if (corner != cornerPx) outlineW = -1;
        cornerPx = corner;
    }

    /** @param skip a view below the sheet that the glass must not show (the dimmer) */
    void setSkip(View skip) {
        this.skip = skip;
    }

    void setDark(boolean dark) {
        if (this.dark == dark) return;
        this.dark = dark;
        invalidateSelf();
    }

    float cornerPx() {
        syncLook();
        return cornerPx;
    }

    /** The glass as last drawn, in the host's coordinates, or null before the first draw. */
    RenderNode sheetNode() {
        return sheet != null && drawnH > 0 ? sheet : null;
    }

    /** Jelly mode's bend of the top edge, or null for a straight one. */
    private SheetRise rise;
    private final Path edge = new Path(), edgeRim = new Path();
    private boolean bent;

    /**
     * @param samePlace whether only the edge moves: what's behind the sheet needn't be recorded again
     */
    void setRise(SheetRise rise, boolean samePlace) {
        this.rise = rise;
        this.samePlace = samePlace;
    }

    private boolean samePlace;

    /** Whether the top edge isn't the plain one now. Only Android 13 clips to such a shape. */
    private boolean bends() {
        return rise != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && (rise.sides() > 0f || rise.dip() > 0f || rise.behind() > 0f);
    }

    private final float[] at = new float[10];

    /** The sheet's outline with its top edge as {@link SheetRise} bends it, {@code in} px inside it. */
    private void placeEdge(Path out, float w, float bottom, float in) {
        rise.edge(at, w, cornerPx(), in);
        out.rewind();
        out.moveTo(at[0], bottom);
        out.lineTo(at[0], at[1]);
        out.cubicTo(at[2], at[3], at[4], at[5], at[6], at[7]);
        out.quadTo(at[8], at[9], w - at[6], at[7]);
        out.cubicTo(w - at[4], at[5], w - at[2], at[3], w - at[0], at[1]);
        out.lineTo(w - at[0], bottom);
        out.close();
    }

    /** What the backdrop recorded, so the sheet's glass never draws itself (see {@link RenderLoop}). */
    private final RenderLoop.Recording loop = new RenderLoop.Recording("share sheet");

    /** Whether {@code view} may draw the sheet's glass now: false where it would draw itself. */
    boolean drawsIn(View view) {
        return loop.drawIn(view);
    }

    /**
     * The height of glass needed, from the sheet's top down to the bottom of the window: the
     * host draws what lies inside it, the {@link Strip} what lies below the container.
     */
    private int visibleHeight(Rect b) {
        // A preview's sheet is all there is: it ends at the preview's bottom.
        if (inPreview()) return b.height();
        host.getLocationInWindow(loc);
        return Math.max(0, host.getRootView().getHeight() - (loc[1] + b.top));
    }

    /** Whether the sheet is a preview's (the menu's demos, the Glass studio), not Instagram's. */
    private boolean inPreview() {
        return host.getParent() instanceof NavbarPreview;
    }

    @Override
    public void draw(Canvas canvas) {
        Rect b = getBounds();
        if (b.isEmpty()) return;
        syncLook();
        int h = visibleHeight(b);
        if (h <= 0) {
            drawnH = 0;
            return;
        }
        int w = b.width();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && canvas.isHardwareAccelerated()
                && host.getParent() instanceof ViewGroup) {
            record(w, h);
            // Inside a view it recorded, it would draw itself until the renderer crashes.
            if (loop.drawIn(host)) {
                int save = canvas.save();
                canvas.translate(b.left, b.top);
                canvas.drawRenderNode(sheet);
                canvas.restoreToCount(save);
                return;
            }
        }
        // No blur: an opaque material with the same shape.
        float r = cornerPx();
        fillPaint.setColor(NavbarStyle.get().material(dark, 0xF6));
        rect.set(b.left, b.top, b.right, b.top + h + r);
        int save = canvas.save();
        canvas.clipRect(b.left, b.top, b.right, b.top + h);
        canvas.drawRoundRect(rect, r, r, fillPaint);
        canvas.restoreToCount(save);
    }

    private int materialAlpha() {
        return GlassLook.alpha((dark ? 0xB8 : 0xC4) * milk);
    }

    /** Records the blurred backdrop and the finished glass, {@code w} by {@code h} at the host's top. */
    private void record(int w, int h) {
        if (backdrop == null) {
            backdrop = new RenderNode("ShareGlassBackdrop");
            sheet = new RenderNode("ShareGlass");
            loop.nodes(backdrop, sheet);
        }
        float blur = BLUR_DP * frost * density;
        // What the blur reaches past the sheet's edges, limited to the window.
        View root = host.getRootView();
        float left = -blur, top = -blur, right = w + blur, bottom = h + blur;
        // In Instagram, only what's on screen. Not in a preview: the Glass studio's slide by and
        // hold still once drawn, so a frame drawn mid-slide would keep the window's edge in it.
        if (!inPreview()) {
            left = Math.max(left, -loc[0]);
            top = Math.max(top, -loc[1]);
            right = Math.min(right, root.getWidth() - loc[0]);
            bottom = Math.min(bottom, root.getHeight() - loc[1]);
        }
        if (right <= left || bottom <= top) {
            left = 0;
            top = 0;
            right = w;
            bottom = h;
        }
        int nw = Math.max(1, (int) Math.ceil((right - left) * SCALE));
        int nh = Math.max(1, (int) Math.ceil((bottom - top) * SCALE));

        boolean again = samePlace && backdrop.hasDisplayList()
                && backdrop.getWidth() == nw && backdrop.getHeight() == nh;
        samePlace = false;
        if (!again) {
            backdrop.setPosition(0, 0, nw, nh);
            RecordingCanvas rc = backdrop.beginRecording(nw, nh);
            loop.begin();
            try {
                rc.scale(SCALE, SCALE);
                rc.translate(-left, -top);
                recordBelow(rc, left, top, right, bottom);
                rc.drawColor(dark ? Color.BLACK : Color.WHITE, PorterDuff.Mode.DST_OVER);
            } finally {
                loop.end();
                backdrop.endRecording();
            }
        }
        int blurPx = Math.max(1, Math.round(blur * SCALE));
        if (effect == null || effectBlur != blurPx) {
            effectBlur = blurPx;
            ColorMatrix saturation = new ColorMatrix();
            saturation.setSaturation(1.6f);
            effect = RenderEffect.createColorFilterEffect(new ColorMatrixColorFilter(saturation),
                    RenderEffect.createBlurEffect(blurPx, blurPx, Shader.TileMode.CLAMP));
        }
        backdrop.setRenderEffect(effect);

        float r = cornerPx();
        sheet.setPosition(0, 0, w, h);
        bent = bends();
        if (bent) {
            // Another shape on every frame; the plain one is set again after it.
            outlineW = -1;
            placeEdge(edge, w, h + r, 0f);
            outline.setPath(edge);
            sheet.setOutline(outline);
            sheet.setClipToOutline(true);
        } else if (w != outlineW || h != outlineH) {
            outlineW = w;
            outlineH = h;
            // Rounded at the top only: the bottom corners are past the node's bottom edge.
            outline.setRoundRect(0, 0, w, Math.round(h + r), r);
            sheet.setOutline(outline);
            sheet.setClipToOutline(true);
        }
        RecordingCanvas sc = sheet.beginRecording(w, h);
        try {
            int save = sc.save();
            sc.translate(left, top);
            sc.scale(1f / SCALE, 1f / SCALE);
            sc.drawRenderNode(backdrop);
            sc.restoreToCount(save);

            NavbarStyle style = NavbarStyle.get();
            tintPaint.setColor(style.material(dark, materialAlpha()));
            sc.drawRect(0, 0, w, h, tintPaint);
            drawSheenAndRim(sc, w, h, r);
        } finally {
            sheet.endRecording();
        }
        drawnH = h;
    }

    private void drawSheenAndRim(Canvas c, int w, int h, float r) {
        if (sheenShader == null || shadersDark != dark) {
            shadersDark = dark;
            sheenShader = new LinearGradient(0, 0, 0, 1,
                    Color.argb(GlassLook.alpha((dark ? 0x10 : 0x30) * rim), 0xFF, 0xFF, 0xFF), Color.TRANSPARENT,
                    Shader.TileMode.CLAMP);
            rimShader = new LinearGradient(0, 0, 0, 1,
                    Color.argb(GlassLook.alpha((dark ? 0x60 : 0xF0) * rim), 0xFF, 0xFF, 0xFF), Color.TRANSPARENT,
                    Shader.TileMode.CLAMP);
            sheenPaint.setShader(sheenShader);
            rimPaint.setShader(rimShader);
        }
        float sheen = SHEEN_DP * density;
        float top = bent ? rise.behind() : 0f;
        matrix.setScale(1f, sheen);
        matrix.postTranslate(0f, top);
        sheenShader.setLocalMatrix(matrix);
        c.drawRect(0, top, w, Math.min(h, top + sheen), sheenPaint);

        float stroke = Math.max(1f, 0.8f * density);
        rimPaint.setStrokeWidth(stroke);
        float fade = RIM_FADE_DP * density;
        matrix.setScale(1f, fade);
        matrix.postTranslate(0f, top);
        rimShader.setLocalMatrix(matrix);
        float half = stroke / 2f;
        if (bent) {
            placeEdge(edgeRim, w, h + r, half);
            c.drawPath(edgeRim, rimPaint);
            return;
        }
        rect.set(half, half, w - half, h + r);
        // Square corners (Roundness 0) mustn't get a negative radius.
        float rr = Math.max(0f, r - half);
        c.drawRoundRect(rect, rr, rr, rimPaint);
    }

    /**
     * Draws, in the host's coordinates, every sibling drawn below the host or below one of its
     * ancestors, up to the window, that overlaps the recorded area.
     */
    private void recordBelow(RecordingCanvas rc, float minX, float minY, float maxX, float maxY) {
        View path = host;
        // The host's top left in the current parent's coordinates.
        float px = host.getLeft() + host.getTranslationX();
        float py = host.getTop() + host.getTranslationY();
        while (path.getParent() instanceof ViewGroup) {
            ViewGroup p = (ViewGroup) path.getParent();
            int idx = p.indexOfChild(path);
            for (int i = 0; i < idx; i++) {
                View child = p.getChildAt(i);
                if (child == skip || child instanceof EdgeBlurView) continue;
                if (child.getVisibility() != View.VISIBLE || child.getAlpha() == 0f) continue;
                // Where it shows: its translation, and any scale or rotation, from its pivot.
                float left = child.getLeft() - px;
                float top = child.getTop() - py;
                android.graphics.Matrix m = child.getMatrix();
                shown.set(0, 0, child.getWidth(), child.getHeight());
                if (!m.isIdentity()) m.mapRect(shown);
                shown.offset(left, top);
                if (shown.left >= maxX || shown.right <= minX || shown.top >= maxY || shown.bottom <= minY) continue;
                int save = rc.save();
                rc.translate(left, top);
                if (!m.isIdentity()) rc.concat(m);
                float alpha = child.getAlpha();
                if (alpha < 1f) {
                    rc.saveLayerAlpha(0, 0, child.getWidth(), child.getHeight(), Math.round(alpha * 255f));
                }
                drawWithoutSurfaces(rc, child);
                rc.restoreToCount(save);
            }
            // A preview is a world of its own: what's around it (the studio's cards, the other
            // previews) isn't behind the sheet, and is laid out at another scale.
            if (p instanceof NavbarPreview) break;
            // Up a level: the host's position in the grandparent's coordinates.
            px += p.getLeft() + p.getTranslationX() - p.getScrollX();
            py += p.getTop() + p.getTranslationY() - p.getScrollY();
            path = p;
        }
    }

    /**
     * Draws {@code v}, at the canvas origin, without the SurfaceViews in it. A SurfaceView draws a
     * hole down to its video layer, and recorded into the glass that hole would cut through the
     * whole sheet: the video showed through it sharp, around a stray square of backdrop (issue
     * #23). Views holding one are drawn piece by piece instead (background, then children), and
     * the video's place is left to the material's base color.
     */
    private void drawWithoutSurfaces(RecordingCanvas rc, View v) {
        if (v instanceof SurfaceView) return;
        RenderLoop.recorded(v);
        if (!(v instanceof ViewGroup) || !Siblings.holdsSurface(v)) {
            v.draw(rc);
            return;
        }
        Drawable bg = v.getBackground();
        if (bg != null) {
            bg.setBounds(0, 0, v.getWidth(), v.getHeight());
            bg.draw(rc);
        }
        ViewGroup g = (ViewGroup) v;
        int save = rc.save();
        if (g.getClipChildren()) rc.clipRect(0, 0, g.getWidth(), g.getHeight());
        rc.translate(-g.getScrollX(), -g.getScrollY());
        for (int i = 0, n = g.getChildCount(); i < n; i++) {
            View c = g.getChildAt(i);
            if (c.getVisibility() != View.VISIBLE || c.getAlpha() == 0f) continue;
            int s = c.getAlpha() < 1f
                    ? rc.saveLayerAlpha(c.getLeft(), c.getTop(), c.getRight(), c.getBottom(),
                    Math.round(c.getAlpha() * 255f))
                    : rc.save();
            rc.translate(c.getLeft(), c.getTop());
            if (!c.getMatrix().isIdentity()) rc.concat(c.getMatrix());
            drawWithoutSurfaces(rc, c);
            rc.restoreToCount(s);
        }
        rc.restoreToCount(save);
    }

    @Override
    public void getOutline(Outline out) {
        Rect b = getBounds();
        float r = cornerPx();
        out.setRoundRect(b.left, b.top, b.right, Math.round(b.bottom + r), r);
        out.setAlpha(0f);
    }

    @Override
    public void setAlpha(int alpha) {
    }

    @Override
    public void setColorFilter(ColorFilter colorFilter) {
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }

    @Override
    public boolean getPadding(Rect padding) {
        padding.set(0, 0, 0, 0);
        return false;
    }

    /**
     * Background of the bottom action row. The row stays at the bottom of the screen while the
     * sheet is half open, over the recipients. It shows the sheet's own glass again, exactly
     * where it lies under the row (so there is no seam), and fades in over its top edge, so the
     * people scrolling under the row soften away instead of being cut off.
     */
    static final class Band extends Drawable {
        private static final float FADE_DP = 22f;

        private final View view;
        private final View sheetHost;
        private final ShareGlassDrawable glass;
        private final float density;
        private final Paint maskPaint = new Paint();
        private final Matrix matrix = new Matrix();
        private final float[] off = new float[2];
        private LinearGradient mask;

        Band(View view, View sheetHost, ShareGlassDrawable glass, float density) {
            this.view = view;
            this.sheetHost = sheetHost;
            this.glass = glass;
            this.density = density;
            maskPaint.setBlendMode(BlendMode.DST_IN);
        }

        /** {@code v}'s top left in {@code ancestor}'s coordinates, or false if it isn't inside it. */
        static boolean offsetIn(View v, View ancestor, float[] out) {
            float x = 0f, y = 0f;
            while (v != ancestor) {
                x += v.getLeft() + v.getTranslationX();
                y += v.getTop() + v.getTranslationY();
                if (!(v.getParent() instanceof View)) return false;
                v = (View) v.getParent();
                if (v != ancestor) {
                    x -= v.getScrollX();
                    y -= v.getScrollY();
                }
            }
            out[0] = x;
            out[1] = y;
            return true;
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.isEmpty() || Build.VERSION.SDK_INT < Build.VERSION_CODES.S
                    || !canvas.isHardwareAccelerated()) return;
            RenderNode sheet = glass.sheetNode();
            if (sheet == null || !offsetIn(view, sheetHost, off) || !glass.drawsIn(view)) return;
            // In Jelly mode what's on the sheet can be a little behind its glass.
            off[1] -= sheetHost.getScrollY();
            float fade = Math.min(b.height() / 3f, FADE_DP * density);

            int save = canvas.saveLayer(b.left, b.top, b.right, b.bottom, null);
            int s = canvas.save();
            canvas.translate(-off[0], -off[1]);
            canvas.drawRenderNode(sheet);
            canvas.restoreToCount(s);

            if (mask == null) {
                mask = new LinearGradient(0, 0, 0, 1, Color.TRANSPARENT, Color.BLACK, Shader.TileMode.CLAMP);
                maskPaint.setShader(mask);
            }
            matrix.setScale(1f, fade);
            matrix.postTranslate(0f, b.top);
            mask.setLocalMatrix(matrix);
            canvas.drawRect(b.left, b.top, b.right, b.top + fade, maskPaint);
            canvas.restoreToCount(save);
        }

        @Override
        public void setAlpha(int alpha) {
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }

        @Override
        public boolean getPadding(Rect padding) {
            padding.set(0, 0, 0, 0);
            return false;
        }
    }

    /**
     * The glass below the bottom sheet container, over the gesture bar, drawn in the window's
     * overlay: the same glass, continued down to the bottom of the screen.
     */
    static final class Strip extends Drawable {
        private final ShareGlassDrawable glass;
        private final View container;
        private final View sheet;
        private final int[] containerLoc = new int[2];
        private final int[] sheetLoc = new int[2];

        Strip(ShareGlassDrawable glass, View container, View sheet) {
            this.glass = glass;
            this.container = container;
            this.sheet = sheet;
        }

        @Override
        public void draw(Canvas canvas) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || !canvas.isHardwareAccelerated()
                    || !sheet.isAttachedToWindow()) return;
            RenderNode node = glass.sheetNode();
            if (node == null || !glass.drawsIn(sheet.getRootView())) return;
            Rect b = getBounds();
            container.getLocationInWindow(containerLoc);
            sheet.getLocationInWindow(sheetLoc);
            int top = Math.max(containerLoc[1] + container.getHeight(), sheetLoc[1]);
            if (top >= b.bottom) return;
            int save = canvas.save();
            canvas.clipRect(b.left, top, b.right, b.bottom);
            canvas.translate(sheetLoc[0], sheetLoc[1]);
            canvas.drawRenderNode(node);
            canvas.restoreToCount(save);
        }

        @Override
        public void setAlpha(int alpha) {
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
