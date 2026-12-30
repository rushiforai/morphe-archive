package app.southstar21.extension.youtubemusic.liquidglass;

import android.annotation.SuppressLint;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.RecordingCanvas;
import android.graphics.RectF;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.Shader;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;

import app.southstar21.extension.shared.liquidglass.Siblings;

/**
 * Lightweight glass for a {@link LiquidGlassDrawable}: one blur and painted shading, and the tab
 * bar's glass drawing the song bar's too while both are at rest.
 */
@SuppressLint("NewApi")
final class LightweightGlass {
    private final LiquidGlassDrawable drawable;

    LightweightGlass(LiquidGlassDrawable drawable) {
        this.drawable = drawable;
    }

    /**
     * The blurred backdrop's colors made more vivid and a little brighter, which reads as frosted
     * glass; a blur alone leaves them dull and grey.
     */
    private static final android.graphics.ColorMatrix FROSTED = frosted();

    private static android.graphics.ColorMatrix frosted() {
        android.graphics.ColorMatrix colors = new android.graphics.ColorMatrix();
        colors.setSaturation(1.5f);
        float lift = 15f;
        colors.postConcat(new android.graphics.ColorMatrix(new float[]{
                1, 0, 0, 0, lift,
                0, 1, 0, 0, lift,
                0, 0, 1, 0, lift,
                0, 0, 0, 1, 0}));
        return colors;
    }

    /** The content behind the pill, blurred and frosted by its RenderEffect. */
    private RenderNode lightNode;
    private float lightBlur = -1f;
    /** What lightNode was recorded for: its area, and the theme. */
    private final RectF lightRecordedArea = new RectF();
    private boolean lightDark;
    /** Clips the blurred backdrop to the pill by its outline (a mask pass less than clipPath). */
    private RenderNode lightClip;
    private final Outline lightOutline = new Outline();
    private final Paint basePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF lightArea = new RectF();
    private final RectF shadowRect = new RectF();
    private final Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint sheenPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    /** The pill's top and bottom and the theme the sheen's gradient was made for. */
    private float sheenTop = Float.NaN, sheenBottom = Float.NaN;
    private boolean sheenDark;
    private int sheenFill;
    /**
     * The lightweight backdrop is recorded this many times smaller on each side and blurred at
     * that size: once blurred it looks the same, and a small blur is one quick pass where a wide
     * one is several (the GPU scales a wide blur down and back up in steps).
     */
    private static final int LIGHT_DOWNSAMPLE = 4;

    /**
     * The glass drawn simply: what's behind the pill through one blur (and a color matrix),
     * re-recorded on each draw into a plain node, clipped to the pill, under a translucent fill,
     * a sheen and a painted shadow. No refraction shader, no layers, no elevation shadow, no edge
     * blur. Blurred only on Android 14+ (on 12 and 13 a blur redrawn while the player moves can
     * crash the app); before that the backdrop's base color stands in for the page, or its text
     * would show sharp through the glass.
     */
    void drawLightweight(Canvas canvas, float radius) {
        LiquidGlassDrawable guest = sharedWith;
        boolean share = guest != null && canvas.isHardwareAccelerated() && canShare(guest);
        float guestRadius = 0f;
        if (share) {
            guest.style = guest.styleSource.get();
            guestPillInHost(guest, guestPill);
            guestRadius = guest.cornerRadius();
            guest.stepTint();
        }
        if (share != guestDrawn || share && !guestPill.equals(guestDrawnPill)) {
            // The song bar draws (or stops drawing) its own glass to match.
            guest.host.invalidate();
        }
        guestDrawn = share;
        if (share) guestDrawnPill.set(guestPill);
        float gx = share ? guestOffsetX(guest) : 0f, gy = share ? guestOffsetY(guest) : 0f;

        drawPaintedShadow(canvas, radius);
        if (share) {
            int save = canvas.save();
            canvas.translate(gx, gy);
            guest.lightweight.drawPaintedShadow(canvas, guestRadius);
            canvas.restoreToCount(save);
        }

        float blur = drawable.style.blurDp * drawable.density;
        if (blur > 0f) {
            boolean blurred = Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE
                    && canvas.isHardwareAccelerated()
                    && drawLightBackdrop(canvas, blur, radius, share ? guest : null, guestRadius);
            if (!blurred) {
                basePaint.setColor(drawable.dark ? Color.BLACK : Color.WHITE);
                canvas.drawRoundRect(drawable.pill, radius, radius, basePaint);
                if (share) canvas.drawRoundRect(guestPill, guestRadius, guestRadius, basePaint);
            }
        }

        drawFill(canvas, radius);
        if (share) {
            int save = canvas.save();
            canvas.translate(gx, gy);
            guest.lightweight.drawFill(canvas, guestRadius);
            canvas.restoreToCount(save);
        }
    }

    private final Paint joinedPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final android.graphics.Matrix joinedMatrix = new android.graphics.Matrix();
    private Shader joinedSheen;
    private int joinedFill, joinedTop;
    /** While the joined shape is drawn: the backdrop's area and outline are its, not the pill's. */
    private JoinedGlass joined;

    /**
     * Jelly mode's shape in place of the pill (see {@link JoinedGlass}), in the same layers
     * as {@link #drawLightweight}: shadow, blurred backdrop, fill and sheen.
     */
    boolean drawJoined(Canvas canvas, JoinedGlass jelly) {
        if (!jelly.trace(drawable.density)) return false;
        android.graphics.Path path = jelly.path.path;
        guestDrawn = false;

        int alpha = Math.round((drawable.dark ? 0.10f : 0.05f) * 255 * drawable.style.shadow / 0.5f);
        if (alpha > 0) {
            float step = drawable.density;
            joinedPaint.setShader(null);
            joinedPaint.setStyle(Paint.Style.FILL_AND_STROKE);
            for (int i = 3; i >= 1; i--) {
                joinedPaint.setStrokeWidth(i * step);
                joinedPaint.setColor(Color.argb(Math.min(255, alpha / i), 0, 0, 0));
                int save = canvas.save();
                canvas.translate(0f, i * step);
                canvas.drawPath(path, joinedPaint);
                canvas.restoreToCount(save);
            }
            joinedPaint.setStyle(Paint.Style.FILL);
        }

        float blur = drawable.style.blurDp * drawable.density;
        if (blur > 0f) {
            boolean blurred = false;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE && canvas.isHardwareAccelerated()) {
                joined = jelly;
                try {
                    blurred = drawLightBackdrop(canvas, blur, 0f, null, 0f);
                } finally {
                    joined = null;
                }
            }
            if (!blurred) {
                joinedPaint.setShader(null);
                joinedPaint.setColor(drawable.dark ? Color.BLACK : Color.WHITE);
                canvas.drawPath(path, joinedPaint);
            }
        }

        int fill = drawable.materialColor(Math.round(255 * drawable.currentTint()));
        int top = over(Color.argb(drawable.dark ? 0x1A : 0x59, 0xFF, 0xFF, 0xFF), fill);
        if (joinedSheen == null || fill != joinedFill || top != joinedTop) {
            joinedFill = fill;
            joinedTop = top;
            joinedSheen = new LinearGradient(0, 0, 0, 1, top, fill, Shader.TileMode.CLAMP);
        }
        joinedPaint.setColor(Color.BLACK);
        float left = jelly.bounds.left - 1f, right = jelly.bounds.right + 1f;
        // A whole pixel, so the two parts meet without a line between them.
        float seam = Math.round(jelly.seam);
        sheen(canvas, path, left, jelly.bounds.top - 1f, right, seam, jelly.songTop, jelly.songBottom);
        sheen(canvas, path, left, seam, right, jelly.bounds.bottom + 1f, jelly.barTop, jelly.barBottom);
        return true;
    }

    /** One part of the joined shape's fill, its sheen running from {@code from} down to {@code to}. */
    private void sheen(Canvas canvas, android.graphics.Path path, float left, float top, float right, float bottom,
                       float from, float to) {
        if (bottom <= top) return;
        joinedMatrix.setScale(1f, Math.max(1f, to - from));
        joinedMatrix.postTranslate(0f, from);
        joinedSheen.setLocalMatrix(joinedMatrix);
        joinedPaint.setShader(joinedSheen);
        int save = canvas.save();
        canvas.clipRect(left, top, right, bottom);
        canvas.drawPath(path, joinedPaint);
        canvas.restoreToCount(save);
    }

    /** The fill and the sheen over it in one pass, in the pill. */
    private void drawFill(Canvas canvas, float radius) {
        // A gradient from the sheen laid over the fill at the top down to the plain fill at the bottom.
        int fill = drawable.materialColor(Math.round(255 * drawable.currentTint()));
        if (drawable.pill.top != sheenTop || drawable.pill.bottom != sheenBottom || drawable.dark != sheenDark || fill != sheenFill) {
            sheenTop = drawable.pill.top;
            sheenBottom = drawable.pill.bottom;
            sheenDark = drawable.dark;
            sheenFill = fill;
            int sheen = Color.argb(drawable.dark ? 0x1A : 0x59, 0xFF, 0xFF, 0xFF);
            sheenPaint.setShader(new LinearGradient(0, drawable.pill.top, 0, drawable.pill.bottom,
                    over(sheen, fill), fill, Shader.TileMode.CLAMP));
        }
        canvas.drawRoundRect(drawable.pill, radius, radius, sheenPaint);
    }

    /** {@code top} drawn over {@code bottom}, as one color. */
    private static int over(int top, int bottom) {
        float at = Color.alpha(top) / 255f, ab = Color.alpha(bottom) / 255f;
        float a = at + ab * (1f - at);
        if (a <= 0f) return Color.TRANSPARENT;
        float kb = ab * (1f - at);
        return Color.argb(Math.round(a * 255),
                Math.round((Color.red(top) * at + Color.red(bottom) * kb) / a),
                Math.round((Color.green(top) * at + Color.green(bottom) * kb) / a),
                Math.round((Color.blue(top) * at + Color.blue(bottom) * kb) / a));
    }

    /** A soft shadow under the pill from three offset round rects, instead of an elevation shadow. */
    private void drawPaintedShadow(Canvas canvas, float radius) {
        // NavbarStyle's shadow is 0.5.
        int alpha = Math.round((drawable.dark ? 0.10f : 0.05f) * 255 * drawable.style.shadow / 0.5f);
        if (alpha <= 0) return;
        float step = drawable.density;
        for (int i = 3; i >= 1; i--) {
            shadowRect.set(drawable.pill);
            shadowRect.inset(-i * 0.5f * step, -i * 0.5f * step);
            shadowRect.offset(0, i * step);
            shadowPaint.setColor(Color.argb(Math.min(255, alpha / i), 0, 0, 0));
            float r = radius + i * 0.5f * step;
            canvas.drawRoundRect(shadowRect, r, r, shadowPaint);
        }
    }

    /**
     * Records the siblings drawn below the glass around the pill (with room for the blur) over
     * the base color, into {@link #lightNode}, and draws it. The node only refers to the views'
     * display lists, so recording is cheap. False if there's nothing to record.
     */
    private boolean drawLightBackdrop(Canvas canvas, float blur, float radius,
                                      LiquidGlassDrawable guest, float guestRadius) {
        if (!(drawable.host.getParent() instanceof ViewGroup)) return false;
        ViewGroup parent = (ViewGroup) drawable.host.getParent();
        int hostIndex = parent.indexOfChild(drawable.host);
        if (hostIndex <= 0) return false;

        float hostX = drawable.host.getLeft() + drawable.host.getTranslationX();
        float hostY = drawable.host.getTop() + drawable.host.getTranslationY();
        float margin = (float) Math.ceil(blur);
        RectF body = joined != null ? joined.bounds : drawable.pill;
        lightArea.set((float) Math.floor(hostX + body.left - margin), (float) Math.floor(hostY + body.top - margin),
                (float) Math.ceil(hostX + body.right + margin), (float) Math.ceil(hostY + body.bottom + margin));
        // With the song bar's glass: one recording for both, the area under the song bar
        // recorded the way it would record it itself (see shareBackdrop).
        int endIndex = hostIndex;
        if (guest != null) {
            guestArea.set((float) Math.floor(hostX + guestPill.left - margin), (float) Math.floor(hostY + guestPill.top - margin),
                    (float) Math.ceil(hostX + guestPill.right + margin), (float) Math.ceil(hostY + guestPill.bottom + margin));
            // Not past the top of this glass's pill: below that is this glass's part.
            guestArea.bottom = Math.min(guestArea.bottom, hostY + drawable.pill.top);
            lightArea.union(guestArea);
            endIndex = parent.indexOfChild(guest.host);
        }
        int w = Math.round(lightArea.width()), h = Math.round(lightArea.height());
        if (w <= 0 || h <= 0) return false;

        if (lightNode == null) lightNode = new RenderNode("LiquidGlassLight");
        if (blur != lightBlur) {
            // Set only when it changes: a new effect makes the GPU redo it.
            lightBlur = blur;
            lightNode.setRenderEffect(RenderEffect.createChainEffect(
                    RenderEffect.createColorFilterEffect(new android.graphics.ColorMatrixColorFilter(FROSTED)),
                    RenderEffect.createBlurEffect(blur / LIGHT_DOWNSAMPLE, blur / LIGHT_DOWNSAMPLE,
                            Shader.TileMode.CLAMP)));
        }
        int sw = (w + LIGHT_DOWNSAMPLE - 1) / LIGHT_DOWNSAMPLE, sh = (h + LIGHT_DOWNSAMPLE - 1) / LIGHT_DOWNSAMPLE;
        // Recorded again only when what's behind may have changed (see refreshBackdrop) or the
        // area it shows moved: otherwise the recorded node is drawn again as it is.
        boolean reuse = !drawable.lightStale && lightNode.hasDisplayList() && lightDark == drawable.dark
                && lightNode.getWidth() == sw && lightNode.getHeight() == sh
                && lightRecordedArea.equals(lightArea) && lightShared == (guest != null);
        lightNode.setPosition(0, 0, sw, sh);
        if (reuse) {
            drawLightNode(canvas, hostX, hostY, radius, guest != null, guestRadius);
            return true;
        }
        RecordingCanvas rc = lightNode.beginRecording(sw, sh);
        try {
            // Under the content, which may have no background of its own: blurred text over
            // nothing would come out mostly clear, with the sharp text showing.
            rc.drawColor(drawable.dark ? Color.BLACK : Color.WHITE);
            rc.scale(1f / LIGHT_DOWNSAMPLE, 1f / LIGHT_DOWNSAMPLE);
            rc.translate(-lightArea.left, -lightArea.top);
            for (int i = 0; i < endIndex; i++) {
                View child = parent.getChildAt(i);
                if (child == drawable.host || child.getVisibility() != View.VISIBLE || child.getAlpha() == 0f) continue;
                if (child instanceof EdgeBlurView || drawable.isExcluded(child)) continue;
                if (guest != null && guest.isExcluded(child)) continue;
                if (!LiquidGlassDrawable.intersects(child, lightArea.left, lightArea.top, w, h)) continue;
                if (i > hostIndex) {
                    // Above this glass's host (the player page, say): only the song bar looks
                    // through it, so it's kept to the song bar's part of the recording.
                    int save = rc.save();
                    rc.clipRect(guestArea);
                    Siblings.draw(rc, child);
                    rc.restoreToCount(save);
                    continue;
                }
                Siblings.draw(rc, child);
            }
        } finally {
            lightNode.endRecording();
        }
        drawable.lightStale = false;
        lightDark = drawable.dark;
        lightShared = guest != null;
        lightRecordedArea.set(lightArea);

        drawLightNode(canvas, hostX, hostY, radius, guest != null, guestRadius);
        return true;
    }

    /**
     * Draws lightNode clipped to the pill. Directly, not through a layer to keep the blur (see
     * Layers): the content is drawn into the recording too, so the renderer redoes the blur on
     * every frame YouTube Music draws anyway, and a layer only added a pass.
     */
    private void drawLightNode(Canvas canvas, float hostX, float hostY, float radius,
                               boolean withGuest, float guestRadius) {
        if (lightClip == null) lightClip = new RenderNode("LiquidGlassLightClip");
        // The clip node covers the pill, and the song bar's pill when it draws that one too: one
        // outline shaped like both, so the blurred node is drawn from this one place only (drawn
        // from two places, the renderer blurred it once for each).
        clipBounds.set(joined != null ? joined.bounds : drawable.pill);
        if (withGuest) clipBounds.union(guestPill);
        int pw = Math.round(clipBounds.width()), ph = Math.round(clipBounds.height());
        lightClip.setPosition(0, 0, pw, ph);
        if (joined != null) {
            clipShape.reset();
            clipShape.addPath(joined.path.path, -clipBounds.left, -clipBounds.top);
            lightOutline.setPath(clipShape);
        } else if (withGuest) {
            clipShape.reset();
            clipShape.addRoundRect(drawable.pill.left - clipBounds.left, drawable.pill.top - clipBounds.top,
                    drawable.pill.right - clipBounds.left, drawable.pill.bottom - clipBounds.top, radius, radius, android.graphics.Path.Direction.CW);
            clipShape.addRoundRect(guestPill.left - clipBounds.left, guestPill.top - clipBounds.top,
                    guestPill.right - clipBounds.left, guestPill.bottom - clipBounds.top, guestRadius, guestRadius,
                    android.graphics.Path.Direction.CW);
            lightOutline.setPath(clipShape);
        } else {
            lightOutline.setRoundRect(0, 0, pw, ph, radius);
        }
        lightClip.setOutline(lightOutline);
        lightClip.setClipToOutline(true);
        RecordingCanvas cc = lightClip.beginRecording(pw, ph);
        try {
            cc.translate(lightArea.left - hostX - clipBounds.left, lightArea.top - hostY - clipBounds.top);
            // Recorded small (LIGHT_DOWNSAMPLE): scaled back up here, blurred already.
            cc.scale(LIGHT_DOWNSAMPLE, LIGHT_DOWNSAMPLE);
            cc.drawRenderNode(lightNode);
        } finally {
            lightClip.endRecording();
        }
        int save = canvas.save();
        canvas.translate(clipBounds.left, clipBounds.top);
        canvas.drawRenderNode(lightClip);
        canvas.restoreToCount(save);
    }

    // region Shared with the song bar

    /** Lightweight glass: the glass whose glass this one draws too (the song bar's), and the reverse. */
    LiquidGlassDrawable sharedWith, sharedFrom;
    /** Whether the last draw drew the song bar's glass, and where (this host's coordinates). */
    boolean guestDrawn;
    private final RectF guestDrawnPill = new RectF();
    /** The song bar's pill in this host's coordinates, and its part of the recording in the parent's. */
    private final RectF guestPill = new RectF();
    private final RectF guestArea = new RectF();
    /** Whether lightNode's last recording covered the song bar too. */
    private boolean lightShared;
    private final RectF clipBounds = new RectF();
    private final android.graphics.Path clipShape = new android.graphics.Path();

    /**
     * Lightweight glass: {@code owner} (the tab bar's) also draws {@code guest} (the song bar's,
     * above it in the same parent) whenever both are at rest: both shadows, one blurred backdrop
     * clipped to both pills, both fills. While content moves that's one blur and one recording
     * of the list per frame instead of two. While either fades or the bar slides, the song bar
     * draws its own glass as before.
     */
    static void shareBackdrop(LiquidGlassDrawable owner, LiquidGlassDrawable guest) {
        owner.lightweight.sharedWith = guest;
        guest.lightweight.sharedFrom = owner;
    }

    /** Whether this (the owner) can draw {@code guest}'s glass now. */
    private boolean canShare(LiquidGlassDrawable guest) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) return false;
        // In Jelly mode's hands, it draws itself.
        if (guest.joins()) return false;
        View b = drawable.host, g = guest.host;
        if (!(b.getParent() instanceof ViewGroup) || g.getParent() != b.getParent()) return false;
        if (!b.isShown() || b.getAlpha() != 1f || b.getTranslationY() != 0f) return false;
        if (g.getVisibility() != View.VISIBLE || g.getAlpha() != 1f || g.getWidth() == 0 || g.getHeight() == 0) return false;
        ViewGroup parent = (ViewGroup) b.getParent();
        if (parent.indexOfChild(g) <= parent.indexOfChild(b)) return false;
        // Drawn after this glass's host, or this glass would cover its title and buttons.
        if (g.getZ() < b.getZ()) return false;
        NavbarStyle gs = guest.styleSource.get();
        return gs.lightweight() && gs.blurDp == drawable.style.blurDp && guest.dark == drawable.dark && !guest.getPill().isEmpty();
    }

    private float guestOffsetX(LiquidGlassDrawable guest) {
        return guest.host.getLeft() + guest.host.getTranslationX() - drawable.host.getLeft() - drawable.host.getTranslationX();
    }

    private float guestOffsetY(LiquidGlassDrawable guest) {
        return guest.host.getTop() + guest.host.getTranslationY() - drawable.host.getTop() - drawable.host.getTranslationY();
    }

    /** {@code guest}'s pill in this host's coordinates. */
    private void guestPillInHost(LiquidGlassDrawable guest, RectF out) {
        out.set(guest.getPill());
        out.offset(guestOffsetX(guest), guestOffsetY(guest));
    }

    /** Whether this (the owner) drew {@code guest}'s glass in its last draw, as it is now. */
    boolean drawsGuest(LiquidGlassDrawable guest) {
        if (!guestDrawn || !canShare(guest)) return false;
        guestPillInHost(guest, tmpPill);
        return tmpPill.equals(guestDrawnPill);
    }

    private final RectF tmpPill = new RectF();


    // endregion
}
