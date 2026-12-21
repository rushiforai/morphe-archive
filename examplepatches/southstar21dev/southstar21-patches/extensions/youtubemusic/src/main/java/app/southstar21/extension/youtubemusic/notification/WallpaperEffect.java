package app.southstar21.extension.youtubemusic.notification;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;

import java.util.Random;

/**
 * An effect the album art wallpaper can draw over its picture: rain, snow or fireflies. Each is
 * a fixed set of particles, moved by the time since the last frame and drawn in one pass; they
 * wrap around the screen, so nothing is made per frame.
 */
abstract class WallpaperEffect {
    /** The effects, by stored value. */
    static final String[] NAMES = {"Off", "Rain", "Snow", "Fireflies"};
    static final int OFF = 0, RAIN = 1, SNOW = 2, FIREFLIES = 3;

    final int width, height;
    final float density;
    final Random random = new Random();

    WallpaperEffect(int width, int height, float density) {
        this.width = width;
        this.height = height;
        this.density = density;
    }

    /** The effect for its stored value, or null for none. */
    static WallpaperEffect create(int kind, int width, int height, float density) {
        if (width <= 0 || height <= 0) return null;
        switch (kind) {
            case RAIN:
                return new Rain(width, height, density);
            case SNOW:
                return new Snow(width, height, density);
            case FIREFLIES:
                return new Fireflies(width, height, density);
            default:
                return null;
        }
    }

    /** Moves everything on by {@code seconds}. */
    abstract void step(float seconds);

    abstract void draw(Canvas canvas);

    float between(float from, float to) {
        return from + random.nextFloat() * (to - from);
    }

    /** Streaks falling slightly slanted, nearer ones longer, faster and brighter. */
    private static final class Rain extends WallpaperEffect {
        private static final int COUNT = 140;
        /** The slant: sideways per unit fallen. */
        private static final float WIND = 0.12f;
        private final float[] x = new float[COUNT], y = new float[COUNT], depth = new float[COUNT];
        private final float[] lines = new float[COUNT * 4];
        private final Paint far = new Paint(Paint.ANTI_ALIAS_FLAG), near = new Paint(Paint.ANTI_ALIAS_FLAG);

        Rain(int width, int height, float density) {
            super(width, height, density);
            for (int i = 0; i < COUNT; i++) {
                x[i] = between(-width * WIND, width);
                y[i] = between(0, height);
                depth[i] = between(0.3f, 1f);
            }
            far.setColor(Color.WHITE);
            far.setAlpha(60);
            far.setStrokeWidth(1f * density);
            far.setStrokeCap(Paint.Cap.ROUND);
            near.set(far);
            near.setAlpha(120);
            near.setStrokeWidth(1.5f * density);
        }

        @Override
        void step(float seconds) {
            for (int i = 0; i < COUNT; i++) {
                float fall = height * (0.9f + 0.9f * depth[i]) * seconds;
                y[i] += fall;
                x[i] += fall * WIND;
                if (y[i] > height + 60 * density) {
                    y[i] = between(-80 * density, 0);
                    x[i] = between(-width * WIND, width);
                    depth[i] = between(0.3f, 1f);
                }
            }
        }

        @Override
        void draw(Canvas canvas) {
            // Two passes: far drops thin and faint, near ones thicker.
            for (int pass = 0; pass < 2; pass++) {
                int n = 0;
                for (int i = 0; i < COUNT; i++) {
                    boolean isNear = depth[i] > 0.7f;
                    if (isNear != (pass == 1)) continue;
                    float length = (14 + 26 * depth[i]) * density;
                    lines[n++] = x[i];
                    lines[n++] = y[i];
                    lines[n++] = x[i] - length * WIND;
                    lines[n++] = y[i] - length;
                }
                if (n > 0) canvas.drawLines(lines, 0, n, pass == 1 ? near : far);
            }
        }
    }

    /** Flakes drifting down and swaying, bigger ones nearer and quicker. */
    private static final class Snow extends WallpaperEffect {
        private static final int COUNT = 90;
        private final float[] x = new float[COUNT], y = new float[COUNT], size = new float[COUNT];
        private final float[] phase = new float[COUNT];
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private float time;

        Snow(int width, int height, float density) {
            super(width, height, density);
            for (int i = 0; i < COUNT; i++) reset(i, between(0, height));
            paint.setColor(Color.WHITE);
        }

        private void reset(int i, float atY) {
            x[i] = between(0, width);
            y[i] = atY;
            size[i] = between(1.2f, 3.6f) * density;
            phase[i] = between(0, (float) (Math.PI * 2));
        }

        @Override
        void step(float seconds) {
            time += seconds;
            for (int i = 0; i < COUNT; i++) {
                float near = size[i] / (3.6f * density);
                y[i] += (28 + 62 * near) * density * seconds;
                x[i] += (float) Math.sin(time * 0.9f + phase[i]) * 14 * density * seconds;
                if (y[i] > height + size[i]) reset(i, -size[i]);
                if (x[i] < -size[i]) x[i] += width + size[i] * 2;
                else if (x[i] > width + size[i]) x[i] -= width + size[i] * 2;
            }
        }

        @Override
        void draw(Canvas canvas) {
            for (int i = 0; i < COUNT; i++) {
                float near = size[i] / (3.6f * density);
                paint.setAlpha(Math.round(110 + 120 * near));
                canvas.drawCircle(x[i], y[i], size[i], paint);
            }
        }
    }

    /** Soft warm lights wandering slowly and glowing up and down. */
    private static final class Fireflies extends WallpaperEffect {
        private static final int COUNT = 26;
        private final float[] x = new float[COUNT], y = new float[COUNT], heading = new float[COUNT];
        private final float[] speed = new float[COUNT], phase = new float[COUNT], rate = new float[COUNT];
        private final Bitmap glow;
        private final Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG);
        private float time;

        Fireflies(int width, int height, float density) {
            super(width, height, density);
            for (int i = 0; i < COUNT; i++) {
                x[i] = between(0, width);
                y[i] = between(height * 0.15f, height);
                heading[i] = between(0, (float) (Math.PI * 2));
                speed[i] = between(8, 22) * density;
                phase[i] = between(0, (float) (Math.PI * 2));
                rate[i] = between(0.6f, 1.6f);
            }
            // One glow, drawn for every firefly: a bright core fading out.
            int side = Math.max(8, Math.round(22 * density));
            glow = Bitmap.createBitmap(side, side, Bitmap.Config.ARGB_8888);
            Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            glowPaint.setShader(new RadialGradient(side / 2f, side / 2f, side / 2f,
                    new int[]{0xFFFFF6C2, 0x99FFD54A, 0x00FFC107}, new float[]{0f, 0.25f, 1f}, Shader.TileMode.CLAMP));
            new Canvas(glow).drawCircle(side / 2f, side / 2f, side / 2f, glowPaint);
        }

        @Override
        void step(float seconds) {
            time += seconds;
            for (int i = 0; i < COUNT; i++) {
                heading[i] += between(-1.5f, 1.5f) * seconds;
                x[i] += (float) Math.cos(heading[i]) * speed[i] * seconds;
                y[i] += (float) Math.sin(heading[i]) * speed[i] * seconds;
                // Turned back at the edges, gently.
                if (x[i] < 0 || x[i] > width || y[i] < height * 0.1f || y[i] > height) {
                    heading[i] = (float) Math.atan2(height * 0.55f - y[i], width / 2f - x[i]) + between(-0.6f, 0.6f);
                }
            }
        }

        @Override
        void draw(Canvas canvas) {
            float half = glow.getWidth() / 2f;
            for (int i = 0; i < COUNT; i++) {
                float pulse = 0.5f + 0.5f * (float) Math.sin(time * rate[i] * 2f + phase[i]);
                paint.setAlpha(Math.round(40 + 215 * pulse * pulse));
                canvas.drawBitmap(glow, x[i] - half, y[i] - half, paint);
            }
        }
    }
}
