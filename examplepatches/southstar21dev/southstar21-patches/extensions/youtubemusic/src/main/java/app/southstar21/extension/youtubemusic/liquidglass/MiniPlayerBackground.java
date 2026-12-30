package app.southstar21.extension.youtubemusic.liquidglass;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewParent;

import app.southstar21.extension.youtubemusic.player.SeekBarColor;

/**
 * The page's background: the glass capsule (or card) and the progress ring over YouTube
 * Music's own background, cross-faded.
 */
final class MiniPlayerBackground extends Drawable implements Drawable.Callback {
    private final MiniPlayerGlass host;

    private Drawable original;
    /** 1 while the mini player shows, 0 once the full player is open. */
    private float glassAlpha = 1f;
    private final Paint ringPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF ring = new RectF();

    MiniPlayerBackground(MiniPlayerGlass host) {
        this.host = host;
        ringPaint.setStyle(Paint.Style.STROKE);
        ringPaint.setStrokeCap(Paint.Cap.ROUND);
    }

    void setOriginal(Drawable drawable) {
        if (original != null) original.setCallback(null);
        original = drawable == null ? null : drawable.mutate();
        if (original != null) {
            original.setCallback(this);
            original.setBounds(getBounds());
        }
        invalidateSelf();
    }

    /** Hands over the background it wraps, for another one that takes its place. */
    Drawable takeOriginal() {
        Drawable taken = original;
        if (taken != null) taken.setCallback(null);
        original = null;
        return taken;
    }

    void setGlassAlpha(float alpha) {
        if (alpha == glassAlpha) return;
        glassAlpha = alpha;
        invalidateSelf();
    }

    @Override
    public void draw(Canvas canvas) {
        if (glassAlpha < 1f && MiniPlayerGlass.ownBackground()) {
            // Lightweight glass or a neutral player color: the full player keeps YouTube
            // Music's own background, with no blurred cover recorded or drawn.
            if (original != null) {
                original.setAlpha(Math.round((1f - glassAlpha) * 255));
                original.draw(canvas);
            }
        } else if (glassAlpha < 1f) {
            // Under a full blurred cover YouTube Music's background can't be seen: not drawn
            // (a whole screen less to paint each frame). It may have none (with the queue
            // sheet up): the blurred cover is drawn all the same.
            if (original != null && (glassAlpha > 0f || !hasBackdrop())) {
                original.setAlpha(Math.round((1f - glassAlpha) * 255));
                original.draw(canvas);
            }
            drawArtBackdrop(canvas, 1f - glassAlpha);
        }
        if (glassAlpha <= 0f) return;
        // Docked, the album art stands alone, ringed by the progress: no glass behind it.
        // The ring fades by its paint's alpha: a layer to fade it was an offscreen pass the
        // size of the screen on every frame of the player opening and closing.
        if (host.docked) {
            DockJelly jelly = Dock.melting();
            drawRing(canvas, jelly == null ? glassAlpha : glassAlpha * jelly.ringAlpha());
            return;
        }
        // The glass card fades through a layer, only as large as the card.
        int save = -1;
        if (glassAlpha < 1f) {
            RectF pill = host.glass.getPill();
            save = canvas.saveLayerAlpha(pill.left - 2, pill.top - 2, pill.right + 2, pill.bottom + 2,
                    Math.round(glassAlpha * 255));
        }
        host.glass.draw(canvas);
        if (save >= 0) canvas.restoreToCount(save);
    }

    // The full player's backdrop: the album cover, blurred across the whole page. It's drawn
    // small and scaled up, which blurs it cheaply, from the cover image itself (the cover's
    // view is blank while a new song loads), and only when that image changes. Two of them,
    // the new one fading in over the old.
    private final android.graphics.RenderNode[] backdrops = new android.graphics.RenderNode[2];
    /**
     * The small cover each backdrop shows, blurred. The backdrops hold them in layers of
     * their own (see Layers): the blur runs when a new cover is recorded, not wherever and
     * whenever the backdrop is drawn (the page and each glass row show it).
     */
    private final android.graphics.RenderNode[] blurred = new android.graphics.RenderNode[2];
    /**
     * The same covers as finished bitmaps (where {@link BlurredCover} can make them): drawn
     * wherever the backdrop shows, which a blur node would render again each time.
     */
    private final android.graphics.Bitmap[] bitmaps = new android.graphics.Bitmap[2];
    /** How bright each row of those is (see CoverBlend). */
    private final float[][] bright = new float[2][];
    /** The bitmap last asked for: one asked for before it that comes later is left out. */
    private int asked;
    private int version;
    /** The backdrop's blur, in the small drawing (an eighth of the page each way). */
    private static final float BACKDROP_BLUR_DP = 20f;
    /** Darkens the backdrop, so white text and glass read over light covers too. */
    static final int BACKDROP_WASH = 0x8C000000;
    private final Paint bitmapPaint = new Paint(Paint.FILTER_BITMAP_FLAG);
    private int current;
    private long fadeStart = -FADE_MS;
    private static final long FADE_MS = 450;
    private boolean backdropDirty = true;
    private float backdropAlpha;

    /** Records the backdrop again on the next draw, fading over from the old one. */
    void refreshBackdrop() {
        backdropDirty = true;
        invalidateSelf();
    }

    boolean hasBackdrop() {
        return bitmaps[current] != null
                || (backdrops[current] != null && backdrops[current].hasDisplayList());
    }

    /** The backdrop showing, or fading in over the other: 0 or 1. */
    int slot() {
        return current;
    }

    /** One of the two backdrops' covers, darkened and blurred, where it's a bitmap; else null. */
    android.graphics.Bitmap cover(int slot) {
        return bitmaps[slot];
    }

    /** How bright each row of that cover is; null without the bitmap. */
    float[] brightness(int slot) {
        return bright[slot];
    }

    /** Changes with the backdrops' pictures. */
    int version() {
        return version;
    }

    /** How far the new backdrop has faded in. */
    float fade() {
        return Math.min(1f, (SystemClock.uptimeMillis() - fadeStart) / (float) FADE_MS);
    }

    /** Whether the new backdrop is still fading in. */
    boolean fading() {
        return SystemClock.uptimeMillis() - fadeStart < FADE_MS;
    }

    @android.annotation.SuppressLint("NewApi")
    private void drawArtBackdrop(Canvas canvas, float alpha) {
        View a = host.art;
        if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.S || !canvas.isHardwareAccelerated()
                || alpha <= 0f) return;
        // Recording needs the cover laid out; painting what was recorded doesn't (YouTube Music
        // lays the cover out again, empty for a few frames, as the queue sheet opens).
        // The cover image too, when there is one: drawn at no size it left the backdrop empty.
        boolean canRecord = host.coverImage() != null
                ? host.thumbnail.getWidth() > 0 && host.thumbnail.getHeight() > 0
                : a != null && a.getWidth() > 0 && a.getHeight() > 0;
        if (!canRecord && !hasBackdrop()) return;
        if (backdrops[0] == null) {
            for (int i = 0; i < 2; i++) {
                blurred[i] = new android.graphics.RenderNode("FullPlayerCover");
                // Blurred well past the cover's shapes, so the backdrop reads as one even
                // color: lightly blurred, the cover's middle showed under the art as a blob.
                blurred[i].setRenderEffect(android.graphics.RenderEffect.createBlurEffect(
                        BACKDROP_BLUR_DP * host.density, BACKDROP_BLUR_DP * host.density,
                        android.graphics.Shader.TileMode.CLAMP));
                backdrops[i] = new android.graphics.RenderNode("FullPlayerBackdrop");
                backdrops[i].setUseCompositingLayer(true, null);
            }
        }
        if (backdropDirty && canRecord) {
            backdropDirty = false;
            boolean had = hasBackdrop();
            if (BlurredCover.supported()) {
                render(a);
                // The first one has none to stay until it's there: as a node for that moment.
                if (!had) record(current, a);
            } else {
                next();
                record(current, a);
            }
            // What was just recorded reaches the glass and the queue sheet a frame later.
            invalidateSelf();
        }
        backdropAlpha = alpha;
        paintBackdrop(canvas);
        if (fading()) invalidateSelf();
    }

    /** Turns to the slot for a new cover, which fades in over the last one. */
    private void next() {
        // A second image while fading in (YouTube Music sets a first version, then the full one)
        // replaces the one fading in, the fade still starting from the old song.
        if (fading()) return;
        boolean had = hasBackdrop();
        current ^= 1;
        fadeStart = had ? SystemClock.uptimeMillis() : -FADE_MS;
    }

    /** Has the cover made into a bitmap; the last one shows until it's there. */
    @android.annotation.SuppressLint("NewApi")
    private void render(View a) {
        android.graphics.RenderNode cover = new android.graphics.RenderNode("FullPlayerCover");
        cover.setRenderEffect(android.graphics.RenderEffect.createBlurEffect(
                BACKDROP_BLUR_DP * host.density, BACKDROP_BLUR_DP * host.density,
                android.graphics.Shader.TileMode.CLAMP));
        draw(cover, a);
        int ask = ++asked;
        BlurredCover.render(cover, cover.getWidth(), cover.getHeight(), 0, (bitmap, rows) -> {
            if (ask != asked) return;
            // The first one takes the place of its own node, which looks the same.
            boolean first = bitmaps[current] == null;
            if (first && bitmap == null) return;
            if (!first) next();
            if (bitmap == null) {
                bitmaps[current] = null;
                bright[current] = null;
                record(current, a);
                invalidateSelf();
                return;
            }
            bitmaps[current] = bitmap;
            bright[current] = rows;
            blurred[current].discardDisplayList();
            backdrops[current].discardDisplayList();
            version++;
            invalidateSelf();
        });
    }

    @android.annotation.SuppressLint("NewApi")
    private void record(int index, View a) {
        android.graphics.RenderNode cover = blurred[index];
        draw(cover, a);
        version++;
        int w = cover.getWidth(), h = cover.getHeight();
        android.graphics.RenderNode backdrop = backdrops[index];
        backdrop.setPosition(0, 0, w, h);
        android.graphics.RecordingCanvas bc = backdrop.beginRecording(w, h);
        try {
            bc.drawRenderNode(cover);
        } finally {
            backdrop.endRecording();
        }
    }

    /** Draws the cover small into {@code cover}. */
    @android.annotation.SuppressLint("NewApi")
    private void draw(android.graphics.RenderNode cover, View a) {
        Rect b = getBounds();
        int w = Math.max(1, b.width() / 8), h = Math.max(1, b.height() / 8);
        cover.setPosition(0, 0, w, h);
        android.graphics.RecordingCanvas rc = cover.beginRecording(w, h);
        try {
            // Opaque whatever the cover holds: the backdrop is all that's behind the player.
            rc.drawColor(Color.BLACK);
            // Covering the page, centered, a little larger so the blur has no edges.
            float side = Math.max(w, h) * 1.25f;
            rc.save();
            rc.translate(w / 2f, h / 2f);
            drawCover(rc, a, side, side);
            rc.restore();
            // Darkened, so white text and glass stay legible over light covers (in the small
            // drawing, not as a layer over the whole screen).
            rc.drawColor(BACKDROP_WASH);
        } finally {
            cover.endRecording();
        }
    }

    /** The cover filling {@code w} x {@code h} centered on the origin, cropped to fit. */
    private void drawCover(Canvas canvas, View a, float w, float h) {
        // The image as its view shows it: video thumbnails come with black bars the view crops.
        View image = host.coverImage() != null ? host.thumbnail : null;
        if (image != null && image.getWidth() > 0 && image.getHeight() > 0) {
            float s = Math.max(w / image.getWidth(), h / image.getHeight());
            canvas.scale(s, s);
            canvas.translate(-image.getWidth() / 2f, -image.getHeight() / 2f);
            image.draw(canvas);
            return;
        }
        // No image (a video): the cover's view as it is.
        float s = Math.max(w / a.getWidth(), h / a.getHeight());
        canvas.scale(s, s);
        canvas.translate(-a.getWidth() / 2f, -a.getHeight() / 2f);
        a.draw(canvas);
    }

    @android.annotation.SuppressLint("NewApi")
    private void paintBackdrop(Canvas canvas) {
        int now = current, before = current ^ 1;
        if (backdropAlpha <= 0f || !drawable(now)) return;
        float t = fade();
        Rect b = getBounds();
        if (t < 1f && drawable(before)) {
            drawSlot(canvas, before, backdropAlpha, b);
            drawSlot(canvas, now, backdropAlpha * t, b);
        } else {
            drawSlot(canvas, now, backdropAlpha, b);
        }
    }

    boolean drawable(int index) {
        return bitmaps[index] != null || (backdrops[index] != null && backdrops[index].hasDisplayList());
    }

    @android.annotation.SuppressLint("NewApi")
    void drawSlot(Canvas canvas, int index, float alpha, Rect b) {
        android.graphics.Bitmap bitmap = bitmaps[index];
        if (bitmap != null) {
            bitmapPaint.setAlpha(Math.round(alpha * 255));
            canvas.drawBitmap(bitmap, null, b, bitmapPaint);
            return;
        }
        backdrops[index].setAlpha(alpha);
        drawScaled(canvas, backdrops[index], b);
    }

    @android.annotation.SuppressLint("NewApi")
    private void drawScaled(Canvas canvas, android.graphics.RenderNode node, Rect b) {
        int save = canvas.save();
        canvas.translate(b.left, b.top);
        canvas.scale(b.width() / (float) node.getWidth(), b.height() / (float) node.getHeight());
        canvas.drawRenderNode(node);
        canvas.restoreToCount(save);
    }

    /**
     * What the full player's glass looks through: YouTube Music's background and the blurred
     * art as last drawn, without recording anything again.
     */
    void drawUnder(Canvas canvas) {
        boolean own = MiniPlayerGlass.ownBackground();
        if (original != null && glassAlpha < 1f && (own || glassAlpha > 0f || !hasBackdrop())) original.draw(canvas);
        if (!own && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S
                && canvas.isHardwareAccelerated()) {
            paintBackdrop(canvas);
        }
        host.fullCover.drawUnder(canvas, own);
    }

    private static int withAlpha(int color, float alpha) {
        return (color & 0x00FFFFFF) | (Math.round((color >>> 24) * alpha) << 24);
    }

    /** The progress ring around the round thumbnail, faded by {@code alpha}. */
    private void drawRing(Canvas canvas, float alpha) {
        View a = host.art;
        if (a == null || a.getWidth() == 0 || a.getVisibility() != View.VISIBLE) return;
        // No art (Player tweaks hides it), no ring around it.
        if (Dock.widthDp() == 0) return;
        float progress = host.progress();
        if (progress < 0f) return;
        float left = 0, top = 0;
        for (View v = a; v != host.page; ) {
            left += v.getLeft() + v.getTranslationX();
            top += v.getTop() + v.getTranslationY();
            ViewParent p = v.getParent();
            if (!(p instanceof View)) return;
            v = (View) p;
        }
        // The art's middle as drawn: scaled around its pivot, which needn't be its middle
        // (Player tweaks moves it to resize the art).
        float px = a.getPivotX(), py = a.getPivotY();
        float cx = left + px + (a.getWidth() / 2f - px) * a.getScaleX();
        float cy = top + py + (a.getHeight() / 2f - py) * a.getScaleY();
        float r = Math.min(a.getWidth() * a.getScaleX(), a.getHeight() * a.getScaleY()) / 2f
                + MiniPlayerGlass.RING_GAP_DP * host.density;
        ring.set(cx - r, cy - r, cx + r, cy + r);
        drawRing(canvas, ringPaint, ring, host.density, NavbarStyle.miniPlayer().ring, progress, alpha);
    }

    /** The progress ring around the docked art, in {@code color} ({@link GlassLook#RING_RED} and so on). */
    static void drawRing(Canvas canvas, Paint paint, RectF ring, float density, int color, float progress, float alpha) {
        if (color == GlassLook.RING_OFF) return;
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        float width = MiniPlayerGlass.RING_WIDTH_DP * density, gap = MiniPlayerGlass.RING_GAP_DP * density;
        // Dark under the see-through track and the gap to the art: bits of the page showed there,
        // sharp in the middle of the blur along the bottom.
        float under = gap + width / 2f, r = ring.width() / 2f + width / 2f - under / 2f;
        paint.setStrokeWidth(under);
        paint.setColor(withAlpha(Color.BLACK, alpha));
        canvas.drawCircle(ring.centerX(), ring.centerY(), r, paint);
        paint.setStrokeWidth(width);
        paint.setColor(withAlpha(MiniPlayerGlass.RING_TRACK_COLOR, alpha));
        canvas.drawOval(ring, paint);
        if (progress > 0f) {
            paint.setColor(withAlpha(color == GlassLook.RING_WHITE ? Color.WHITE
                    : SeekBarColor.or(MiniPlayerGlass.RING_COLOR), alpha));
            canvas.drawArc(ring, -90f, 360f * progress, false, paint);
        }
    }

    @Override
    protected void onBoundsChange(Rect bounds) {
        host.glass.setBounds(bounds);
        if (original != null) original.setBounds(bounds);
    }

    @Override
    public boolean getPadding(Rect padding) {
        // Keep the page's own padding.
        padding.set(0, 0, 0, 0);
        return false;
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
    public void invalidateDrawable(Drawable who) {
        invalidateSelf();
    }

    @Override
    public void scheduleDrawable(Drawable who, Runnable what, long when) {
        scheduleSelf(what, when);
    }

    @Override
    public void unscheduleDrawable(Drawable who, Runnable what) {
        unscheduleSelf(what);
    }
}
