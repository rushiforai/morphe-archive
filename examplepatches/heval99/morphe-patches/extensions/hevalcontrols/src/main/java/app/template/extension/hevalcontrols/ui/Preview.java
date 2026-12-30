package app.template.extension.hevalcontrols.ui;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.View;

/**
 * A small drawing of a phone screen with a setting off or on (issue #275), in this screen's colours and
 * without words, on a 100 x 120 grid. The "on" drawing starts as the "off" one and changes once, so the eye
 * lands on the difference; with system animations off it is drawn changed at once.
 */
final class Preview extends View {
    private static final float WIDTH = 100, HEIGHT = 120, BAR_TOP = 100;
    private static final float[] NAMES = {30, 38, 26, 34, 36, 28, 32, 40, 24, 34};

    private final PreviewScene scene;
    private final Palette palette;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF box = new RectF();
    private final Path clip = new Path();
    private final ValueAnimator change;
    /** 0 is off, 1 is on. */
    private float on;

    Preview(Context context, Palette palette, PreviewScene scene, boolean showOn) {
        super(context);
        this.scene = scene;
        this.palette = palette;
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        if (!showOn) {
            change = null;
            return;
        }
        change = ValueAnimator.ofFloat(0, 1);
        change.setStartDelay(500);
        change.setDuration(600);
        change.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator animator) {
                on = (Float) animator.getAnimatedValue();
                invalidate();
            }
        });
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (change != null && on < 1) change.start();
    }

    @Override
    protected void onDetachedFromWindow() {
        if (change != null) {
            change.cancel();
            on = 1;
        }
        super.onDetachedFromWindow();
    }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        int width = MeasureSpec.getSize(widthSpec);
        setMeasuredDimension(width, Math.round(width * HEIGHT / WIDTH));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        int save = canvas.save();
        float scale = getWidth() / WIDTH;
        canvas.scale(scale, scale);
        clip.rewind();
        clip.addRoundRect(0, 0, WIDTH, HEIGHT, 10, 10, Path.Direction.CW);
        canvas.clipPath(clip);
        boolean black = scene == PreviewScene.BLACK_THEME;
        // The black theme only shows in dark mode, so its drawing is always dark.
        int page = black ? mix(0xff1b2027, 0xff000000, on) : palette.background;
        int card = black ? mix(0xff2a313b, 0xff0d0d10, on) : palette.surface;
        int ink = black ? 0xffc8cad6 : palette.secondary;
        canvas.drawColor(page);
        if (scene.isKeyboard()) {
            messages(canvas, card, ink);
            keyboard(canvas, ink);
        } else {
            rows(canvas, card, ink);
            bar(canvas, black ? card : palette.surfaceVariant, ink);
        }
        canvas.restoreToCount(save);
    }

    private void rows(Canvas canvas, int card, int ink) {
        boolean compact = scene == PreviewScene.COMPACT_ROWS, odds = scene == PreviewScene.NO_ODDS;
        boolean scores = scene != PreviewScene.GLASS_BAR && scene != PreviewScene.FROSTED_BAR;
        float height = compact ? mix(24, 14, on) : odds ? mix(32, 22, on) : 22;
        float line = compact ? mix(5, 3.2f, on) : 5;
        float logo = scene == PreviewScene.NO_LOGOS ? 1 - on : 1;
        float body = odds ? 22 : height;
        int team = 0;
        for (float top = 6; top < HEIGHT; top += height + 3) {
            fill(canvas, 6, top, 94, top + height, 4, card, 1);
            for (int side = 0; side < 2; side++) {
                float y = top + body / 2 + (side == 0 ? -line : line);
                paint.setColor(palette.accent);
                paint.setAlpha(Math.round(255 * logo * (side == 0 ? 1 : 0.55f)));
                canvas.drawCircle(14, y, compact ? mix(3, 2.2f, on) : 3, paint);
                float start = 14 + 7 * logo - 2 * (1 - logo);
                fill(canvas, start, y - 1.5f, start + NAMES[team++ % NAMES.length], y + 1.5f, 1.5f, ink, 0.75f);
                if (scores) score(canvas, y, side, ink, compact ? mix(8, 6, on) : 8);
            }
            if (odds) {
                for (int i = 0; i < 3; i++) {
                    float left = 11 + i * 27;
                    fill(canvas, left, top + 21, left + 24, top + 28, 2.5f, palette.accent, 0.45f * (1 - on));
                }
            }
        }
    }

    /** A score digit, or the short dash that stands for a hidden one. */
    private void score(Canvas canvas, float y, int side, int ink, float size) {
        float hidden = scene == PreviewScene.HIDDEN_SCORES ? on : 0;
        paint.setColor(ink);
        paint.setTextSize(size);
        paint.setFakeBoldText(true);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setAlpha(Math.round(255 * (1 - hidden)));
        canvas.drawText(side == 0 ? "2" : "1", 85, y + size * 0.36f, paint);
        if (hidden > 0) fill(canvas, 82, y - 0.9f, 88, y + 0.9f, 0.9f, ink, 0.5f * hidden);
    }

    private void bar(Canvas canvas, int color, int ink) {
        boolean glass = scene == PreviewScene.GLASS_BAR, frosted = scene == PreviewScene.FROSTED_BAR;
        float floating = frosted ? 1 : glass ? on : 0;
        float side = 12 * floating, top = BAR_TOP - 2 * floating, bottom = HEIGHT - 6 * floating, radius = 8 * floating;
        // Frosted: what lies behind the bar melts into one soft tone.
        float cover = frosted ? mix(0.35f, 0.93f, on) : mix(1, 0.7f, floating);
        fill(canvas, side, top, WIDTH - side, bottom, radius, color, cover);
        if (floating > 0) {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(0.8f);
            paint.setColor(palette.outline);
            paint.setAlpha(Math.round(130 * floating));
            canvas.drawRoundRect(box, radius, radius, paint);
            paint.setStyle(Paint.Style.FILL);
        }
        float step = (WIDTH - 2 * side) / 4, middle = (top + bottom) / 2;
        for (int i = 0; i < 4; i++) {
            paint.setColor(i == 0 ? palette.accent : ink);
            paint.setAlpha(i == 0 ? 255 : 150);
            canvas.drawCircle(side + step * (i + 0.5f), middle, 2.6f, paint);
        }
    }

    /** Chat bubbles, down to the bottom edge so a see-through keyboard has something behind it. */
    private void messages(Canvas canvas, int card, int ink) {
        for (int i = 0; i < 6; i++) {
            boolean mine = i % 2 == 1;
            float top = 6 + i * 20, width = NAMES[i] + 18, left = mine ? 94 - width : 6;
            fill(canvas, left, top, left + width, top + 15, 6, mine ? palette.accent : card, 1);
            fill(canvas, left + 6, top + 6, left + width - 6, top + 9, 1.5f, mine ? palette.onAccent : ink, 0.75f);
        }
    }

    private void keyboard(Canvas canvas, int ink) {
        float glass = scene == PreviewScene.KEYBOARD_GLASS ? on : 0;
        float top = scene == PreviewScene.KEYBOARD_BIGGER ? mix(64, 38, on) : 56;
        fill(canvas, 0, top, WIDTH, HEIGHT + 10, 8, palette.surfaceVariant, 1 - 0.45f * glass);
        // The toolbar.
        for (int i = 0; i < 5; i++) {
            boolean leaves = i == 2 && scene == PreviewScene.KEYBOARD_FEWER_BUTTONS;
            paint.setColor(leaves ? palette.accent : ink);
            paint.setAlpha(Math.round((leaves ? 255 : 150) * (leaves ? 1 - on : 1)));
            canvas.drawCircle(14 + i * 18, top + 7, 2.8f, paint);
        }
        // Three rows of keys, then the space bar between two keys.
        float first = top + 14, step = (HEIGHT - 4 - first) / 4, height = step - 2.5f, alpha = 1 - 0.35f * glass;
        for (int row = 0; row < 3; row++) {
            int keys = row == 0 ? 10 : row == 1 ? 9 : 8;
            float side = 4 + (10 - keys) * 4.6f;
            for (int i = 0; i < keys; i++) {
                float left = side + i * 9.2f, y = first + row * step;
                fill(canvas, left, y, left + 7.4f, y + height, 1.8f, palette.surface, alpha);
            }
        }
        float y = first + 3 * step;
        fill(canvas, 4, y, 22, y + height, 1.8f, palette.surface, alpha);
        fill(canvas, 25, y, 75, y + height, 1.8f, palette.surface, alpha);
        fill(canvas, 78, y, 96, y + height, 1.8f, palette.accent, 1);
        float label = scene == PreviewScene.KEYBOARD_PLAIN_SPACE ? 1 - on : 1;
        fill(canvas, 40, y + height / 2 - 1.3f, 60, y + height / 2 + 1.3f, 1.3f, ink, 0.7f * label);
    }

    private void fill(Canvas canvas, float left, float top, float right, float bottom, float radius, int color, float alpha) {
        paint.setColor(color);
        paint.setAlpha(Math.round(255 * alpha));
        box.set(left, top, right, bottom);
        canvas.drawRoundRect(box, radius, radius, paint);
    }

    private static float mix(float from, float to, float amount) {
        return from + (to - from) * amount;
    }

    private static int mix(int from, int to, float amount) {
        int color = 0;
        for (int shift = 0; shift <= 24; shift += 8) {
            color |= Math.round(mix((float) (from >>> shift & 0xff), (float) (to >>> shift & 0xff), amount)) << shift;
        }
        return color;
    }
}
