package app.southstar21.extension.shared.menu;

import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.view.View;

import app.southstar21.extension.shared.bar.Logo;
import app.southstar21.extension.shared.settings.Fluid;

/**
 * The first page's banner: the Orbit 21 mark in its glass over a faint glow, "Made with (a heart) by
 * southstar21.dev" under it, and a slow light across the glass with two beats of the heart, once as the page opens
 * and once each time it is scrolled back into view. The glass is drawn once into a picture, and at rest nothing
 * is drawn at all.
 */
@SuppressLint("ViewConstructor")
final class LogoBanner extends View {
    static final int HEIGHT_DP = 128;
    /** The mark's size in path units, and the room kept around it for its shadow. */
    private static final float MARK_W = 244f, MARK_H = 112f, PAD = 26f, MARK_DP = 138f;
    private static final float UNIT = MARK_DP / MARK_W;
    private static final long PASS_MS = 1800, WAIT_MS = 500;

    private final float density;
    private final boolean dark;
    private final int accent, ink, sub;
    private final Logo logo;
    private Bitmap glass;
    private final Path glassShape = new Path();
    private final Path heart = new Path();
    private final Paint image = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Paint glow = new Paint(Paint.ANTI_ALIAS_FLAG), light = new Paint(), words = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Matrix place = new Matrix();
    private final LinearGradient band;
    private final RectF at = new RectF();
    private final ValueAnimator pass = ValueAnimator.ofFloat(0f, 1f);
    private final Runnable again = this::passOnce;

    LogoBanner(Context context, Fluid.Palette p) {
        super(context);
        density = context.getResources().getDisplayMetrics().density;
        dark = p.dark;
        accent = p.accent & 0x00FFFFFF;
        ink = p.text;
        sub = p.sub;
        logo = new Logo(dark);
        glassShape.op(Logo.shape(0), Logo.shape(1), Path.Op.UNION);
        glow.setShader(new RadialGradient(0f, 0f, 1f, new int[]{accent | 0x46000000, accent | 0x18000000, accent},
                new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP));
        band = new LinearGradient(-40f, 0f, 40f, 30f, new int[]{0x00FFFFFF, dark ? 0x4DFFFFFF : 0x38FFFFFF, 0x00FFFFFF},
                new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP);
        light.setShader(band);
        words.setTextSize(14f);
        pass.setDuration(PASS_MS);
        pass.setInterpolator(null);
        pass.addUpdateListener(a -> invalidate());
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    private void passOnce() {
        // Not with animations turned off.
        if (android.os.Build.VERSION.SDK_INT >= 26 && !ValueAnimator.areAnimatorsEnabled()) return;
        if (inSight && isAttachedToWindow() && !pass.isRunning()) pass.start();
    }

    /** Most of it is on screen, or was when it was last looked at. */
    private boolean inSight;
    private final android.graphics.Rect seen = new android.graphics.Rect();

    /** Told of every scroll in the menu's window: back in sight after being all gone, the light passes again. */
    private final android.view.ViewTreeObserver.OnScrollChangedListener scrolled = () -> {
        boolean any = getGlobalVisibleRect(seen);
        if (inSight ? any : !any || seen.height() < getHeight() * 0.7f) return;
        inSight = any;
        removeCallbacks(again);
        if (any) postDelayed(again, WAIT_MS);
        else if (pass.isRunning()) {
            pass.cancel();
            invalidate();
        }
    };

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        getViewTreeObserver().addOnScrollChangedListener(scrolled);
        // Once as the page opens, when it has settled.
        inSight = true;
        postDelayed(again, 900);
    }

    @Override
    protected void onDetachedFromWindow() {
        getViewTreeObserver().removeOnScrollChangedListener(scrolled);
        removeCallbacks(again);
        pass.cancel();
        super.onDetachedFromWindow();
        if (glass != null) glass.recycle();
        glass = null;
    }

    private Bitmap glass() {
        if (glass != null) return glass;
        float px = UNIT * density;
        glass = Bitmap.createBitmap(Math.round((MARK_W + 2 * PAD) * px), Math.round((MARK_H + 2 * PAD) * px),
                Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(glass);
        c.scale(px, px);
        c.translate(PAD, PAD);
        logo.drawShape(c, 0);
        logo.drawShape(c, 1);
        return glass;
    }

    @Override
    protected void onDraw(Canvas c) {
        if (getWidth() == 0) return;
        c.save();
        c.scale(density, density);
        float cx = getWidth() / density / 2f, left = cx - MARK_DP / 2f, top = 18f, high = MARK_H * UNIT;
        float t = pass.isRunning() ? (float) pass.getAnimatedValue() : 1f;

        c.save();
        c.translate(cx, top + high / 2f + 8f);
        c.scale(120f, 60f);
        c.drawCircle(0f, 0f, 1f, glow);
        c.restore();

        float room = PAD * UNIT;
        at.set(left - room, top - room, left + MARK_DP + room, top + high + room);
        c.drawBitmap(glass(), null, at, image);
        if (pass.isRunning()) sweep(c, t, left, top);
        madeWith(c, cx, top + high + 30f, t);
        c.restore();
    }

    /** A band of light across the mark's glass. */
    private void sweep(Canvas c, float t, float left, float top) {
        float f = t * t * (3f - 2f * t);
        c.save();
        c.translate(left, top);
        c.scale(UNIT, UNIT);
        c.clipPath(glassShape);
        place.setTranslate(-60f + (MARK_W + 120f) * f, 0f);
        band.setLocalMatrix(place);
        c.drawRect(-10f, -10f, MARK_W + 10f, MARK_H + 10f, light);
        c.restore();
    }

    /** "Made with (a heart) by southstar21.dev", centered on {@code cx}; the heart beats twice with the light. */
    private void madeWith(Canvas c, float cx, float baseline, float t) {
        String before = "Made with ", after = " by ", name = "southstar21.dev"; // i18n: skip
        float heartW = 13f;
        words.setTypeface(Typeface.DEFAULT);
        float wBefore = words.measureText(before), wAfter = words.measureText(after);
        words.setTypeface(Fluid.MEDIUM);
        float x = cx - (wBefore + heartW + wAfter + words.measureText(name)) / 2f;
        words.setTypeface(Typeface.DEFAULT);
        words.setColor(sub);
        c.drawText(before, x, baseline, words);
        x += wBefore;
        // Two quick beats in the pass's first third, then rest.
        float beat = t < 0.3f ? (float) Math.max(0, Math.sin(t / 0.3f * 4 * Math.PI)) * (t < 0.15f ? 1f : 0.6f) : 0f;
        float hs = 5.2f * (1f + 0.22f * beat), hx = x + heartW / 2f, hy = baseline - 4.6f;
        heart.reset();
        heart.moveTo(hx, hy + hs * 0.9f);
        heart.cubicTo(hx - hs * 1.6f, hy - hs * 0.1f, hx - hs * 0.9f, hy - hs * 1.3f, hx, hy - hs * 0.55f);
        heart.cubicTo(hx + hs * 0.9f, hy - hs * 1.3f, hx + hs * 1.6f, hy - hs * 0.1f, hx, hy + hs * 0.9f);
        heart.close();
        words.setColor(0xFFFF375F);
        c.drawPath(heart, words);
        x += heartW;
        words.setColor(sub);
        c.drawText(after, x, baseline, words);
        x += wAfter;
        words.setTypeface(Fluid.MEDIUM);
        words.setColor(ink);
        c.drawText(name, x, baseline, words);
    }
}
