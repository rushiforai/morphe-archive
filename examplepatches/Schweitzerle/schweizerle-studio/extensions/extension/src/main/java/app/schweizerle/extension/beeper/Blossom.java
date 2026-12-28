package app.schweizerle.extension.beeper;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PathMeasure;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;

import java.util.Random;

import static app.schweizerle.extension.beeper.RowGlass.alpha;
import static app.schweizerle.extension.beeper.RowGlass.blend;

/**
 * A cherry tree beside the inbox. One bough reaches through the header, a second one hangs down at
 * the edge of the list, and what falls gathers at its foot. All sizes are in dp.
 */
final class Blossom {
    private static final Paint BARK = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint LIGHT = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
    private static final Paint PICTURE = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private static final Paint SHADOW = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private static final Rect CELL = new Rect();
    private static final RectF UNIT = new RectF(-.5f, -.5f, .5f, .5f);
    private static final int SEED = 41, FALLEN = 64, STEPS = 26;

    static {
        SHADOW.setColorFilter(new PorterDuffColorFilter(Color.BLACK, PorterDuff.Mode.SRC_IN));
        BARK.setStyle(Paint.Style.STROKE);
        BARK.setStrokeCap(Paint.Cap.ROUND);
    }

    private final Canvas c;
    private final boolean dark;
    private final int base;
    private final Random random = new Random(SEED);
    private final float[] at = new float[2], way = new float[2];
    private float amount;

    private Blossom(Canvas c, int base) {
        this.c = c;
        this.base = base;
        dark = SchemeColors.isDark(base);
    }

    static void draw(Canvas c, InboxFinish.Look look, float width, float height, float above, float below) {
        Blossom tree = new Blossom(c, look.base);
        if (below > 0) {
            tree.amount = below;
            tree.fallen(width, look.ground);
            tree.hanging(width, look.split, Math.min(look.ground - look.split, 460));
        }
        if (above > 0) {
            tree.amount = above;
            tree.bough(width, look.split);
        }
    }

    /** Comes in from the right below the buttons and rises towards the middle of the header. */
    private void bough(float w, float split) {
        glow(w * .80f, split - 14, 190, 110, .26f);
        Path main = new Path();
        main.moveTo(w + 12, split + 2);
        main.cubicTo(w * .90f, split - 9, w * .82f, split - 1, w * .70f, split - 12);
        main.cubicTo(w * .62f, split - 20, w * .56f, split - 15, w * .47f, split - 24);
        branch(main, 4.6f, 1f);
        Path twig = new Path();
        twig.moveTo(w * .73f, split - 9);
        twig.cubicTo(w * .70f, split - 20, w * .66f, split - 32, w * .59f, split - 41);
        branch(twig, 1.9f, .7f);
        cluster(w * .945f, split - 4, 11.5f, 4);
        cluster(w * .80f, split - 5, 11, 4);
        cluster(w * .675f, split - 16, 10, 3);
        flower(w * .590f, split - 41, 8, 30, .92f);
        flower(w * .550f, split - 17, 8, 12, .95f);
        bud(w * .470f, split - 24, 200);
        bud(w * .640f, split - 34, 150);
    }

    /** Hangs down beside the times, thin enough to read them. */
    private void hanging(float w, float top, float length) {
        glow(w + 6, top + length * .30f, 96, length * .62f, .20f);
        Path path = new Path();
        path.moveTo(w + 14, top - 6);
        path.cubicTo(w - 2, top + length * .16f, w + 3, top + length * .34f, w - 7, top + length * .52f);
        path.cubicTo(w - 12, top + length * .64f, w - 4, top + length * .76f, w - 11, top + length * .90f);
        branch(path, 3.4f, .7f);
        PathMeasure measure = new PathMeasure(path, false);
        for (int i = 0; i < 7; i++) {
            float t = .14f + .118f * i + .03f * random.nextFloat();
            measure.getPosTan(measure.getLength() * t, at, way);
            float size = 11.5f - 5.5f * t, side = i % 2 == 0 ? -1 : .55f;
            flower(at[0] + side * size * .55f, at[1], size, 360 * random.nextFloat(), .95f - .25f * t);
        }
        measure.getPosTan(measure.getLength(), at, way);
        bud(at[0], at[1], 170);
    }

    /** A drift of petals in both corners that thins out towards the middle and upwards. */
    private void fallen(float w, float ground) {
        glow(w * .5f, ground + 20, w * .78f, 120, .22f);
        for (int i = 0; i < FALLEN; i++) {
            float side = random.nextFloat(), far = side * side * .62f;
            float x = random.nextInt(5) < 3 ? w * (1.02f - far) : w * (far - .02f);
            float middle = 1 - Math.abs(2 * x / w - 1), high = 78 * (1 - .72f * middle);
            // Every other one lies further down, where Beeper's bar floats above them.
            float up = i % 2 == 0 ? high * random.nextFloat() * random.nextFloat() : -InboxFinish.DOCK * random.nextFloat();
            float near = 1 - Math.max(0, up) / 90;
            petal(x, ground - up, (8 + 7 * random.nextFloat()) * (.62f + .38f * near), 360 * random.nextFloat(), i % 4, .42f + .52f * near);
        }
    }

    private void cluster(float x, float y, float size, int flowers) {
        float turn = 360 * random.nextFloat();
        blur(x - size * .9f, y + size * .75f, size * 1.7f, turn, 1, .34f);
        for (int i = flowers - 1; i > 0; i--) {
            double angle = Math.toRadians(turn + i * 360f / (flowers - 1));
            float far = size * .86f, small = size * (.64f + .12f * random.nextFloat());
            flower(x + far * (float) Math.cos(angle), y + far * .74f * (float) Math.sin(angle), small, 72 * random.nextFloat(), .90f);
        }
        flower(x, y, size, turn, 1);
    }

    /** Wood that gets thinner on its way, with a line of light along its upper side. */
    private void branch(Path path, float from, float to) {
        PathMeasure measure = new PathMeasure(path, false);
        float length = measure.getLength();
        int wood = blend(base, dark ? 0xff94686a : 0xff7a5250, .80f), light = blend(wood, dark ? 0xffffd3dc : 0xffffffff, .42f);
        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i < STEPS; i++) {
                float start = length * i / STEPS, t = (i + .5f) / STEPS, thick = from + (to - from) * t;
                measure.getPosTan(start, at, way);
                float x = at[0], y = at[1];
                measure.getPosTan(start + length / STEPS, at, way);
                BARK.setColor(alpha(pass == 0 ? wood : light, amount * (pass == 0 ? 1.3f : .8f)));
                BARK.setStrokeWidth(pass == 0 ? thick : thick * .22f);
                float off = pass == 0 ? 0 : -thick * .24f;
                c.drawLine(x, y + off, at[0], at[1] + off, BARK);
            }
        }
    }

    private void glow(float x, float y, float rx, float ry, float level) {
        int pink = dark ? 0xffff9dbd : 0xffe4749d;
        RadialGradient light = new RadialGradient(0, 0, 1, new int[]{alpha(pink, level * amount), alpha(pink, level * amount * .4f), alpha(pink, 0)},
                new float[]{0, .45f, 1}, Shader.TileMode.CLAMP);
        Matrix flat = new Matrix();
        flat.setScale(rx, ry);
        flat.postTranslate(x, y);
        light.setLocalMatrix(flat);
        LIGHT.setColor(Color.BLACK);
        LIGHT.setShader(light);
        c.drawRect(x - rx, y - ry, x + rx, y + ry, LIGHT);
        LIGHT.setShader(null);
    }

    /** Five petals around golden stamens. */
    private void flower(float x, float y, float size, float turn, float level) {
        c.save();
        c.translate(x, y);
        c.rotate(turn);
        for (int i = 0; i < 5; i++) {
            c.save();
            c.rotate(72 * i);
            c.translate(0, -size * .43f);
            sprite(0, size * .06f, size * 1.42f, size, 0, i % 4, false, SHADOW, .22f * level);
            sprite(0, 0, size * 1.42f, size, 0, i % 4, false, PICTURE, level);
            c.restore();
        }
        for (int i = 0; i < 9; i++) {
            float far = size * (i % 2 == 0 ? .27f : .19f);
            c.save();
            c.rotate(40 * i);
            LIGHT.setColor(alpha(dark ? 0xffd77a9a : 0xffb04a72, .7f * level * amount));
            c.drawRect(-.22f, -far, .22f, 0, LIGHT);
            LIGHT.setColor(alpha(0xffffd479, level * amount));
            c.drawCircle(0, -far, size * .035f, LIGHT);
            c.restore();
        }
        c.restore();
    }

    /** Two petals that are still closed. */
    private void bud(float x, float y, float turn) {
        petal(x, y, 7.5f, turn, 0, 1);
        petal(x + 1.6f, y + .8f, 6.5f, turn + 24, 2, .9f);
    }

    private void petal(float x, float y, float size, float turn, int variant, float level) {
        sprite(x + .5f, y + 1.7f, size, size, turn, variant, true, SHADOW, .42f * level);
        sprite(x, y, size, size, turn, variant, false, PICTURE, level);
    }

    private void blur(float x, float y, float size, float turn, int variant, float level) {
        sprite(x, y, size, size, turn, variant, true, PICTURE, level);
    }

    private void sprite(float x, float y, float w, float h, float turn, int variant, boolean soft, Paint paint, float level) {
        int left = variant * Sprites.CELL, top = soft ? Sprites.CELL : 0;
        if (soft) {
            w *= Sprites.ROOM;
            h *= Sprites.ROOM;
        }
        CELL.set(left, top, left + Sprites.CELL, top + Sprites.CELL);
        paint.setAlpha(Math.round(255 * Math.min(1, level * amount * 1.25f)));
        c.save();
        c.translate(x, y);
        c.rotate(turn);
        c.scale(w, h);
        c.drawBitmap(Sprites.sheet(InboxFinish.SAKURA, !dark), CELL, UNIT, paint);
        c.restore();
    }
}
