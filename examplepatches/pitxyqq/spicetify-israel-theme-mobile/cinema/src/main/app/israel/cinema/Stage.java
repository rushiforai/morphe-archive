package app.israel.cinema;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;
import android.view.View;

/**
 * The backdrop behind Spotify's pages: the palette's light, the playing artwork blurred into it, and
 * the Star of David turning. It's laid out on the whole window, so two views that each draw it line up.
 */
final class Stage extends Drawable {
    private static final long CROSSFADE_MS = 1600;

    private final Palette palette;
    private final Settings settings;
    private final View host;
    private final boolean withStar;
    private final int[] location = new int[2];
    private final Paint fill = new Paint();
    private final Paint image = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG);
    private final Paint art = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final Matrix matrix = new Matrix();
    private final RectF target = new RectF();
    private Shader top;
    private Shader bottom;
    private Shader tint;
    private int width;
    private int height;
    private Bitmap star;
    private Bitmap artwork;
    private Bitmap previous;
    private long artworkAt;

    private float angle;
    private float starOpacity;
    private float starScale = 1;

    /** {@code withStar}: false for the copy behind the edges, which only continues the light. */
    Stage(View host, Palette palette, Settings settings, boolean withStar) {
        this.host = host;
        this.palette = palette;
        this.settings = settings;
        this.withStar = withStar;
        starOpacity = settings.starOpacity;
        ColorMatrix saturation = new ColorMatrix();
        saturation.setSaturation(1.1f);
        art.setColorFilter(new ColorMatrixColorFilter(saturation));
    }

    void setArtwork(Bitmap next) {
        if (next == artwork) return;
        previous = artwork;
        artwork = next;
        artworkAt = SystemClock.uptimeMillis();
        invalidateSelf();
    }

    boolean fading() {
        return SystemClock.uptimeMillis() - artworkAt < CROSSFADE_MS;
    }

    void setStar(float angle, float opacity, float scale) {
        this.angle = angle;
        starOpacity = opacity;
        starScale = scale;
    }

    private void measure() {
        View root = host.getRootView();
        int w = Math.max(1, root.getWidth());
        int h = Math.max(1, root.getHeight());
        host.getLocationInWindow(location);
        if (w == width && h == height) return;
        width = w;
        height = h;
        top = light(0.5f, 0, 1.2f, 0.6f, Palette.alpha(palette.deep, 0.95f));
        bottom = light(0.5f, 1.08f, 1.0f, 0.45f, Palette.alpha(palette.accent, 0.2f));
        tint = new LinearGradient(0, 0, 0, h,
                new int[] {Palette.alpha(palette.ink, 0.30f), Palette.alpha(palette.ink, 0.45f), Palette.alpha(palette.ink, 0.8f)},
                new float[] {0, 0.55f, 1}, Shader.TileMode.CLAMP);
        if (!withStar) return;
        // Until the new one is ready the old star, if any, is scaled to fit.
        int size = Math.min(Star.backdropSize(width, height), 1200);
        Star.paint(host, () -> Star.backdrop(size, palette), painted -> {
            star = painted;
            invalidateSelf();
        });
    }

    private Shader light(float x, float y, float rx, float ry, int color) {
        RadialGradient gradient = new RadialGradient(0, 0, 1, color, color & 0xFFFFFF, Shader.TileMode.CLAMP);
        Matrix place = new Matrix();
        place.setScale(rx * width, ry * height);
        place.postTranslate(x * width, y * height);
        gradient.setLocalMatrix(place);
        return gradient;
    }

    @Override
    public void draw(Canvas canvas) {
        measure();
        canvas.save();
        canvas.clipRect(getBounds());
        canvas.translate(-location[0], -location[1]);
        canvas.drawColor(palette.ink);
        paint(canvas, top);
        paint(canvas, bottom);
        if (settings.ambient) drawArtwork(canvas);
        paint(canvas, tint);
        if (withStar && settings.star) drawStar(canvas);
        canvas.restore();
    }

    private void paint(Canvas canvas, Shader shader) {
        fill.setShader(shader);
        canvas.drawRect(0, 0, width, height, fill);
    }

    private void drawArtwork(Canvas canvas) {
        float in = Math.min(1, (SystemClock.uptimeMillis() - artworkAt) / (float) CROSSFADE_MS);
        // Lower than on desktop, where opaque panels cover most of it: here it would drown the palette.
        float peak = settings.hardHit ? 0.32f : 0.28f;
        if (in >= 1) previous = null;
        if (previous != null) cover(canvas, previous, peak * (1 - in));
        if (artwork != null) cover(canvas, artwork, peak * in);
    }

    private void cover(Canvas canvas, Bitmap bitmap, float alpha) {
        float side = Math.max(width, height) * 1.12f;
        target.set((width - side) / 2, (height - side) / 2, (width + side) / 2, (height + side) / 2);
        art.setAlpha(Math.round(alpha * 255));
        canvas.drawBitmap(bitmap, null, target, art);
    }

    private void drawStar(Canvas canvas) {
        if (star == null) return;
        image.setAlpha(Math.round(Math.max(0, Math.min(1, starOpacity)) * 255));
        Star.draw(canvas, star, matrix, image, width, height, settings.starSize * starScale, angle);
    }

    /** A small, heavily blurred copy of the artwork; scaled up over the screen it reads as light. */
    static Bitmap soften(Bitmap source) {
        Bitmap readable = source.getConfig() == Bitmap.Config.HARDWARE
                ? source.copy(Bitmap.Config.ARGB_8888, false) : source;
        if (readable == null) return null;
        int n = 64;
        Bitmap small = Bitmap.createScaledBitmap(readable, n, n, true);
        int[] pixels = new int[n * n];
        small.getPixels(pixels, 0, n, 0, 0, n, n);
        int[] scratch = new int[pixels.length];
        for (int pass = 0; pass < 3; pass++) {
            blur(pixels, scratch, n, 1, n);
            blur(scratch, pixels, n, n, 1);
        }
        return Bitmap.createBitmap(pixels, n, n, Bitmap.Config.ARGB_8888);
    }

    private static void blur(int[] in, int[] out, int n, int step, int line) {
        int radius = 6;
        for (int l = 0; l < n; l++) {
            for (int i = 0; i < n; i++) {
                int red = 0;
                int green = 0;
                int blue = 0;
                for (int k = -radius; k <= radius; k++) {
                    int pixel = in[l * line + Math.max(0, Math.min(n - 1, i + k)) * step];
                    red += pixel >> 16 & 255;
                    green += pixel >> 8 & 255;
                    blue += pixel & 255;
                }
                int count = radius * 2 + 1;
                out[l * line + i * step] = 0xFF000000 | red / count << 16 | green / count << 8 | blue / count;
            }
        }
    }

    @Override protected void onBoundsChange(Rect bounds) { invalidateSelf(); }
    @Override public void setAlpha(int alpha) {}
    @Override public void setColorFilter(ColorFilter filter) {}
    @Override public int getOpacity() { return PixelFormat.OPAQUE; }
}
