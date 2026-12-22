/*
 * Forked from https://github.com/SysAdminDoc/HushThreads at b23e5e6 (GPL-3.0),
 * modified for HushPinterest (Pinterest), 2026.
 *
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.hushpinterest.extension.pinterest.settings;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.view.View;

import java.util.function.Consumer;

/**
 * Two small phone screens side by side, labeled Off and On, each drawn by the same {@link
 * Sketches.Sketch}: simple shapes in quiet greys from the page's colors, with the part the option
 * changes in the accent. No text inside them, and nothing of Pinterest's own artwork. It mirrors in
 * a right-to-left language, Off on the right, and a sketch that throws leaves the view empty and
 * says so once through [failed].
 */
final class PicturePair extends View {
    /** One phone screen's size, and the room between the two and under them for the labels. */
    static final int SCREEN_WIDTH_DP = 104;
    static final int SCREEN_HEIGHT_DP = 184;
    static final int GAP_DP = 20;
    static final int LABEL_DP = 24;

    private final Sketches.Sketch sketch;
    private final Palette palette;
    private final CharSequence off;
    private final CharSequence on;
    private final Consumer<Throwable> failed;
    private final Paint label = new Paint(Paint.ANTI_ALIAS_FLAG);
    private boolean broken;

    PicturePair(Context context, Sketches.Sketch sketch, Palette palette, CharSequence off, CharSequence on,
                CharSequence said, Consumer<Throwable> failed) {
        super(context);
        this.sketch = sketch;
        this.palette = palette;
        this.off = off;
        this.on = on;
        this.failed = failed;
        label.setColor(palette.label);
        label.setTextAlign(Paint.Align.CENTER);
        label.setTextSize(13 * getResources().getDisplayMetrics().scaledDensity);
        label.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        setContentDescription(said);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);
    }

    /** Draws both screens once on a scratch canvas, so a sketch that throws does it here. */
    void tryDraw() {
        Bitmap scratch = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888);
        drawPair(new Canvas(scratch), dp(2 * SCREEN_WIDTH_DP + GAP_DP), dp(SCREEN_HEIGHT_DP + LABEL_DP));
        scratch.recycle();
    }

    /** One screen of the pair, [on] or off, at [width] by [height] pixels. For the tests. */
    Bitmap render(boolean on, int width, int height) {
        Bitmap frame = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        drawScreen(new Canvas(frame), new RectF(0, 0, width, height), on);
        return frame;
    }

    /** Whether its sketch threw while drawing, which hides it. For the tests. */
    boolean failed() {
        return broken;
    }

    /** The label under the first screen and the second, as they read in the phone's language. */
    CharSequence firstLabel() {
        return getLayoutDirection() == LAYOUT_DIRECTION_RTL ? on : off;
    }

    CharSequence secondLabel() {
        return getLayoutDirection() == LAYOUT_DIRECTION_RTL ? off : on;
    }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        int wanted = dp(2 * SCREEN_WIDTH_DP + GAP_DP);
        int width = resolveSize(wanted, widthSpec);
        float scale = Math.min(1f, width / (float) wanted);
        setMeasuredDimension(width, Math.round(dp(SCREEN_HEIGHT_DP) * scale) + dp(LABEL_DP));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (broken) return;
        try {
            drawPair(canvas, getWidth(), getHeight());
        } catch (Throwable failure) {
            broken = true;
            failed.accept(failure);
            post(() -> setVisibility(GONE));
        }
    }

    private void drawPair(Canvas canvas, int width, int height) {
        float wanted = dp(2 * SCREEN_WIDTH_DP + GAP_DP);
        float scale = Math.min(1f, width / wanted);
        float screenWidth = dp(SCREEN_WIDTH_DP) * scale;
        float screenHeight = Math.max(1, height - dp(LABEL_DP));
        float gap = dp(GAP_DP) * scale;
        float left = (width - (2 * screenWidth + gap)) / 2f;
        boolean rtl = getLayoutDirection() == LAYOUT_DIRECTION_RTL;
        for (int index = 0; index < 2; index++) {
            boolean shown = rtl ? index == 0 : index == 1;
            float x = left + index * (screenWidth + gap);
            RectF screen = new RectF(x, 0, x + screenWidth, screenHeight);
            int saved = canvas.save();
            if (rtl) canvas.scale(-1, 1, screen.centerX(), screen.centerY());
            drawScreen(canvas, screen, shown);
            canvas.restoreToCount(saved);
            canvas.drawText((shown ? on : off).toString(), screen.centerX(),
                    screenHeight + dp(LABEL_DP) - dp(6), label);
        }
    }

    private void drawScreen(Canvas canvas, RectF screen, boolean on) {
        float radius = screen.width() * 0.12f;
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(palette.screen);
        canvas.drawRoundRect(screen, radius, radius, paint);
        int saved = canvas.save();
        float inset = Math.max(1, screen.width() * 0.035f);
        RectF inner = new RectF(screen.left + inset, screen.top + inset, screen.right - inset, screen.bottom - inset);
        Path clip = new Path();
        clip.addRoundRect(inner, radius * 0.8f, radius * 0.8f, Path.Direction.CW);
        canvas.clipPath(clip);
        sketch.draw(new Pen(canvas, inner, palette), on);
        canvas.restoreToCount(saved);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(inset);
        paint.setColor(palette.bezel);
        RectF edge = new RectF(screen.left + inset / 2, screen.top + inset / 2, screen.right - inset / 2,
                screen.bottom - inset / 2);
        canvas.drawRoundRect(edge, radius, radius, paint);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    /** The colors a picture is drawn in, from the page's. */
    static final class Palette {
        final int screen;
        final int bezel;
        final int quiet;
        final int quieter;
        final int mid;
        final int changed;
        final int label;
        final int card;

        Palette(int screen, int bezel, int quiet, int quieter, int mid, int changed, int label, int card) {
            this.screen = screen;
            this.bezel = bezel;
            this.quiet = quiet;
            this.quieter = quieter;
            this.mid = mid;
            this.changed = changed;
            this.label = label;
            this.card = card;
        }

        /** [top] laid over [bottom] at [amount]. */
        static int blend(int top, int bottom, float amount) {
            float rest = 1 - amount;
            return Color.rgb(Math.round(Color.red(top) * amount + Color.red(bottom) * rest),
                    Math.round(Color.green(top) * amount + Color.green(bottom) * rest),
                    Math.round(Color.blue(top) * amount + Color.blue(bottom) * rest));
        }
    }

    /**
     * What a sketch draws with: shapes placed in fractions of the screen, 0 to 1 across and down,
     * so every sketch scales with the picture. A radius is a fraction of the width.
     */
    static final class Pen {
        final Canvas canvas;
        final RectF screen;
        final Palette palette;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        Pen(Canvas canvas, RectF screen, Palette palette) {
            this.canvas = canvas;
            this.screen = screen;
            this.palette = palette;
        }

        private RectF area(float x, float y, float width, float height) {
            return new RectF(screen.left + x * screen.width(), screen.top + y * screen.height(),
                    screen.left + (x + width) * screen.width(), screen.top + (y + height) * screen.height());
        }

        private float stroke() {
            return Math.max(1, screen.width() * 0.018f);
        }

        /** The whole screen in [color]. */
        void fill(int color) {
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(color);
            canvas.drawRect(screen, paint);
        }

        /** A rectangle with corners [round] of the screen's width. */
        void box(float x, float y, float width, float height, float round, int color) {
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(color);
            float radius = round * screen.width();
            canvas.drawRoundRect(area(x, y, width, height), radius, radius, paint);
        }

        /** The edge of a rectangle, to mark a part out without hiding what's on it. */
        void outline(float x, float y, float width, float height, float round, int color) {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(stroke());
            paint.setColor(color);
            float radius = round * screen.width();
            RectF edge = area(x, y, width, height);
            float half = stroke() / 2f;
            edge.inset(half, half);
            canvas.drawRoundRect(edge, radius, radius, paint);
        }

        /** A line of text, as a short rounded bar. */
        void text(float x, float y, float width, int color) {
            box(x, y, width, 0.022f, 0.02f, color);
        }

        /** A straight line from [x1], [y1] to [x2], [y2], for an arrow's stroke. */
        void line(float x1, float y1, float x2, float y2, int color) {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(stroke());
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setColor(color);
            canvas.drawLine(screen.left + x1 * screen.width(), screen.top + y1 * screen.height(),
                    screen.left + x2 * screen.width(), screen.top + y2 * screen.height(), paint);
        }

        /** A circle at [x], [y] with radius [r]. */
        void dot(float x, float y, float r, int color) {
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(color);
            canvas.drawCircle(screen.left + x * screen.width(), screen.top + y * screen.height(),
                    r * screen.width(), paint);
        }

        /** A ring, for an outlined icon. */
        void ring(float x, float y, float r, int color) {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(stroke());
            paint.setColor(color);
            canvas.drawCircle(screen.left + x * screen.width(), screen.top + y * screen.height(),
                    r * screen.width(), paint);
        }
    }
}
