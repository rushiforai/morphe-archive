package app.southstar21.extension.instagram.menu;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;

import app.southstar21.extension.instagram.preview.Hero;
import app.southstar21.extension.instagram.settings.Setting;
import app.southstar21.extension.instagram.ui.Logo;

/**
 * The home page's banner, kept quiet: the Orbit 21 mark in its glass over a faint glow, "Made
 * with (a heart) by southstar21.dev" under it, and now and then a slow light passing across the
 * glass and two beats of the heart. The glass is drawn once into pictures.
 */
final class LogoHero extends Hero {
    static final int HEIGHT_DP = 128;
    /** The heart beats twice every so many seconds, the beats taking this long. */
    private static final float BEAT_EVERY = 3.2f, BEAT_S = 0.55f;
    /** The mark's size in path units, and the room kept around it for its shadow. */
    private static final float MARK_W = 244f, MARK_H = 112f, PAD = 26f;
    private static final float MARK_DP = 138f;
    /** A sweep of light every so many seconds, taking this long. */
    private static final float SWEEP_EVERY = 7f, SWEEP_S = 1.8f;

    private final int accent;
    private final Logo logo;
    private Bitmap ring, digits;
    private final Path glassShape = new Path();
    private final Matrix matrix = new Matrix();
    private final Paint image = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final RectF dst = new RectF();

    LogoHero(Activity activity, int accent) {
        super(activity, null);
        this.accent = accent | 0xFF000000;
        logo = new Logo(dark);
        glassShape.op(Logo.shape(0), Logo.shape(1), Path.Op.UNION);
    }

    @Override
    protected void update(Setting setting) {
    }

    @Override
    protected boolean moves() {
        // Every frame only while the light passes; between, the glow's slow breath is enough.
        float t = age() / 1000f;
        return animating() && (t % SWEEP_EVERY < SWEEP_S + 0.1f || t % BEAT_EVERY < BEAT_S + 0.1f);
    }

    /** Draws outline {@code index} (or the ring and digits) into a picture {@code dp} per path unit. */
    private Bitmap picture(int index, float left, float top, float width, float height, float unitDp) {
        float px = unitDp * density;
        int bw = Math.max(1, Math.round((width + 2 * PAD) * px)), bh = Math.max(1, Math.round((height + 2 * PAD) * px));
        Bitmap b = Bitmap.createBitmap(bw, bh, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        c.scale(px, px);
        c.translate(PAD - left, PAD - top);
        logo.drawShape(c, index);
        return b;
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        for (Bitmap b : new Bitmap[]{ring, digits}) if (b != null) b.recycle();
        ring = digits = null;
    }

    @Override
    protected void paintHero(Canvas c) {
        float unit = MARK_DP / MARK_W;
        if (ring == null) {
            ring = picture(0, 0f, 0f, MARK_W, MARK_H, unit);
            digits = picture(1, 0f, 0f, MARK_W, MARK_H, unit);
        }
        float t = animating() ? age() / 1000f : 0f;
        float cx = w / 2f;
        float left = cx - MARK_W * unit / 2f, top = 18f;
        // A faint, wide glow, fading out well inside the banner.
        float gy = top + MARK_H * unit / 2f + 8f;
        c.save();
        c.scale(1f, 0.5f, cx, gy);
        glow(c, cx, gy, 120f, accent, 0.55f);
        c.restore();
        draw(c, ring, left, top, unit);
        draw(c, digits, left, top, unit);
        sweep(c, t, left, top, unit);
        madeWith(c, cx, top + MARK_H * unit + 30f, t);
    }

    private final Path heart = new Path();

    /** "Made with (a heart) by southstar21.dev", centered on {@code cx}; the heart beats now and then. */
    private void madeWith(Canvas c, float cx, float baseline, float t) {
        text.setTextSize(14f);
        text.setTextAlign(Paint.Align.LEFT);
        text.setTypeface(android.graphics.Typeface.DEFAULT);
        String before = "Made with ", after = " by ", name = "southstar21.dev";
        float heartW = 13f;
        float wBefore = text.measureText(before), wAfter = text.measureText(after);
        text.setTypeface(MEDIUM);
        float wName = text.measureText(name);
        float x = cx - (wBefore + heartW + wAfter + wName) / 2f;
        text.setTypeface(android.graphics.Typeface.DEFAULT);
        text.setColor(sub);
        c.drawText(before, x, baseline, text);
        x += wBefore;
        // Two quick beats, then rest.
        float into = t % BEAT_EVERY, beat = 0f;
        if (animating() && into < BEAT_S) {
            float f = into / BEAT_S;
            beat = (float) Math.max(0, Math.sin(f * 2 * Math.PI)) * (f < 0.5f ? 1f : 0.6f);
        }
        float hs = 5.2f * (1f + 0.22f * beat), hx = x + heartW / 2f, hy = baseline - 4.6f;
        heart.reset();
        heart.moveTo(hx, hy + hs * 0.9f);
        heart.cubicTo(hx - hs * 1.6f, hy - hs * 0.1f, hx - hs * 0.9f, hy - hs * 1.3f, hx, hy - hs * 0.55f);
        heart.cubicTo(hx + hs * 0.9f, hy - hs * 1.3f, hx + hs * 1.6f, hy - hs * 0.1f, hx, hy + hs * 0.9f);
        heart.close();
        paint.setShader(null);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xFFFF375F);
        c.drawPath(heart, paint);
        x += heartW;
        c.drawText(after, x, baseline, text);
        x += wAfter;
        text.setTypeface(MEDIUM);
        text.setColor(ink);
        c.drawText(name, x, baseline, text);
        text.setTextAlign(Paint.Align.CENTER);
    }

    /** A picture made by {@link #picture}, its artwork's top left at ({@code left}, {@code top}) dp. */
    private void draw(Canvas c, Bitmap b, float left, float top, float unit) {
        if (b == null || b.isRecycled()) return;
        float l = left - PAD * unit, tp = top - PAD * unit;
        dst.set(l, tp, l + b.getWidth() / density, tp + b.getHeight() / density);
        c.drawBitmap(b, null, dst, image);
    }

    /** A band of light across the mark's glass, once every {@link #SWEEP_EVERY} seconds. */
    private void sweep(Canvas c, float t, float left, float top, float unit) {
        float into = t % SWEEP_EVERY;
        if (into > SWEEP_S) return;
        float f = into / SWEEP_S;
        f = f * f * (3f - 2f * f);
        float x = -60f + (MARK_W + 120f) * f;
        c.save();
        c.translate(left, top);
        c.scale(unit, unit);
        c.clipPath(glassShape);
        paint.setShader(new LinearGradient(x - 40f, 0f, x + 40f, 30f,
                new int[]{0x00FFFFFF, dark ? 0x4DFFFFFF : 0x38FFFFFF, 0x00FFFFFF}, new float[]{0f, 0.5f, 1f},
                Shader.TileMode.CLAMP));
        paint.setColor(0xFF000000);
        c.drawRect(-10f, -10f, MARK_W + 10f, MARK_H + 10f, paint);
        paint.setShader(null);
        c.restore();
    }
}
