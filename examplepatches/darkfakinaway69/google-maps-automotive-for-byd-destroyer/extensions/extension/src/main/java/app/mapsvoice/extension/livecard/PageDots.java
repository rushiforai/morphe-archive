package app.mapsvoice.extension.livecard;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.view.View;

/**
 * A Live card's page indicator (Material 3 Expressive): a small tonal pill of dots, the current one longer.
 * <ul>
 * <li>Vertical: which Live card shows (one per card: Now playing, Weather...), with the card's icon on top. It sits
 * on the card's inside edge (the side facing the map), within the card's padding, so it covers none of its
 * contents.</li>
 * <li>Horizontal: which layout of the card shows (Now playing: picture behind, or album cover), at the top middle of
 * the card, within its padding.</li>
 * </ul>
 * It shows only when there is more than one page, fades in when the page changes or the card is touched or appears,
 * and fades away {@link #HIDE_MS} later. The current dot springs to its place.
 */
public final class PageDots extends View {
    /** How long it stays after the last change or touch. */
    public static final long HIDE_MS = 2500;

    private final boolean vertical;
    private final float density;
    private final Paint pill = new Paint(Paint.ANTI_ALIAS_FLAG), dot = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF r = new RectF();
    private final Handler main = new Handler(Looper.getMainLooper());
    private final Runnable hide = () -> fade(0f);
    private Drawable icon;
    private int count = 1, index;
    /** 0 = hidden, 1 = shown. */
    private final Spring shown;
    /** Where the current dot is (springs between pages). */
    private final Spring at;

    public PageDots(Context context, boolean vertical) {
        super(context);
        this.vertical = vertical;
        this.density = context.getResources().getDisplayMetrics().density;
        shown = new Spring(Spring.EFFECTS_DEFAULT, 0.002f, v -> {
            float a = Math.max(0f, Math.min(1f, v));
            setAlpha(a);
            float s = 0.85f + 0.15f * a;   // grows a little as it appears
            setScaleX(s);
            setScaleY(s);
            setVisibility(a > 0.01f ? VISIBLE : INVISIBLE);
        });
        at = new Spring(Spring.SPATIAL_FAST, 0.002f, v -> invalidate());
        setAlpha(0f);
        setVisibility(INVISIBLE);
        setColors(0x66000000, Color.WHITE);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    /** The pill's colour and the dots' colour (the current dot is full, the others dimmer). */
    public void setColors(int pillColor, int dotColor) {
        pill.setColor(pillColor);
        dot.setColor(dotColor);
        if (icon != null) icon.setColorFilter(new android.graphics.PorterDuffColorFilter(dotColor, android.graphics.PorterDuff.Mode.SRC_IN));
        invalidate();
    }

    /** The vertical indicator's icon (the card's kind), or null. */
    public void setIcon(Drawable icon) {
        this.icon = icon;
        if (icon != null) icon.setColorFilter(new android.graphics.PorterDuffColorFilter(dot.getColor(), android.graphics.PorterDuff.Mode.SRC_IN));
        requestLayout();
        invalidate();
    }

    /** [count] pages, [index] showing. With one page it stays hidden. [flash]: show it now (and hide it later). */
    public void set(int count, int index, boolean flash) {
        boolean moved = index != this.index;
        this.count = Math.max(1, count);
        this.index = Math.max(0, Math.min(this.count - 1, index));
        if (moved) at.animateTo(this.index);
        else if (!at.running()) at.snapTo(this.index);
        if (this.count < 2) {
            main.removeCallbacks(hide);
            fade(0f);
        } else if (flash) {
            flash();
        }
        requestLayout();
        invalidate();
    }

    /** Shows it for {@link #HIDE_MS}. */
    public void flash() {
        if (count < 2) return;
        fade(1f);
        main.removeCallbacks(hide);
        main.postDelayed(hide, HIDE_MS);
    }

    /** Hides it at once (the card closes or changes shape). */
    public void hideNow() {
        main.removeCallbacks(hide);
        shown.snapTo(0f);
    }

    private void fade(float to) {
        shown.animateTo(to);
    }

    private int dp(float v) {
        return Math.round(v * density);
    }

    // Dots 6 dp, the current one 16 dp long, 4 dp apart, in a pill with 5 dp around them.
    private static final float DOT = 6, CURRENT = 16, GAP = 4, PAD = 5, ICON = 14;

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        float along = PAD * 2 + (count - 1) * (DOT + GAP) + CURRENT + (vertical && icon != null ? ICON + GAP : 0);
        float across = vertical && icon != null ? ICON + PAD * 2 - 2 : DOT + PAD * 2;
        int w = dp(vertical ? across : along), h = dp(vertical ? along : across);
        setMeasuredDimension(w, h);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float w = getWidth(), h = getHeight();
        r.set(0, 0, w, h);
        float round = Math.min(w, h) / 2f;
        canvas.drawRoundRect(r, round, round, pill);
        float start = dp(PAD);
        if (vertical && icon != null) {
            int size = dp(ICON);
            int left = Math.round((w - size) / 2f);
            icon.setBounds(left, Math.round(start), left + size, Math.round(start) + size);
            icon.draw(canvas);
            start += dp(ICON + GAP);
        }
        float current = at.value();
        float pos = start;
        int full = dot.getAlpha();
        for (int i = 0; i < count; i++) {
            // The current dot is longer; it grows as the spring arrives, and the last one shrinks.
            float near = Math.max(0f, 1f - Math.abs(i - current));
            float len = dp(DOT) + (dp(CURRENT) - dp(DOT)) * near;
            float thick = dp(DOT);
            if (vertical) {
                float cx = w / 2f;
                r.set(cx - thick / 2f, pos, cx + thick / 2f, pos + len);
            } else {
                float cy = h / 2f;
                r.set(pos, cy - thick / 2f, pos + len, cy + thick / 2f);
            }
            dot.setAlpha(Math.round(full * (0.45f + 0.55f * near)));
            canvas.drawRoundRect(r, thick / 2f, thick / 2f, dot);
            pos += len + dp(GAP);
        }
        dot.setAlpha(full);
    }

    @Override
    protected void onDetachedFromWindow() {
        main.removeCallbacks(hide);
        super.onDetachedFromWindow();
    }
}
