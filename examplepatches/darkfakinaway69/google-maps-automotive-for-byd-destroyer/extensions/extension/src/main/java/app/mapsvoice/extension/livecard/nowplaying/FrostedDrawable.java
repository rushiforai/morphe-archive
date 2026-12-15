package app.mapsvoice.extension.livecard.nowplaying;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;

/**
 * The cover layout's background, like Google's own media card in Maps: the song's picture as frosted glass. The picture
 * is shrunk and blurred until only soft patches of its colours are left (they still sit where they are in the
 * picture), a little richer in colour, and darkened just enough for the card's white text. Drawn filling the card
 * like a cropped photo (never stretched), with filtering, so the patches blend into smooth gradients.
 */
final class FrostedDrawable extends Drawable {
    /** The blurred picture's size: small enough that nothing but colour is left, large enough for its gradients. */
    private static final int SIZE = 40;
    /** Its colours a little richer than the picture's, as frosted glass shows them. */
    private static final float SATURATION = 1.35f;
    /** At most this bright on average (0..1), so white text stays easy to read on it. */
    private static final float MAX_LIGHT = 0.36f;

    private final Bitmap frost;
    private final Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
    private final Rect src = new Rect();

    private FrostedDrawable(Bitmap frost, float light) {
        this.frost = frost;
        ColorMatrix m = new ColorMatrix();
        m.setSaturation(SATURATION);
        float dim = light > MAX_LIGHT ? MAX_LIGHT / light : 1f;
        ColorMatrix scale = new ColorMatrix();
        scale.setScale(dim, dim, dim, 1f);
        m.postConcat(scale);
        paint.setColorFilter(new ColorMatrixColorFilter(m));
    }

    /** The frosted picture of [art], or null (no picture, or it can't be read). */
    static FrostedDrawable of(Bitmap art) {
        if (art == null || art.getWidth() <= 0 || art.getHeight() <= 0) return null;
        try {
            Bitmap readable = art.getConfig() == Bitmap.Config.HARDWARE ? art.copy(Bitmap.Config.ARGB_8888, false) : art;
            if (readable == null) return null;
            Bitmap small = Bitmap.createScaledBitmap(readable, SIZE, SIZE, true);
            if (small.getConfig() == Bitmap.Config.HARDWARE) small = small.copy(Bitmap.Config.ARGB_8888, false);
            int n = SIZE;
            int[] px = new int[n * n], tmp = new int[n * n];
            small.getPixels(px, 0, n, 0, 0, n, n);
            // Three box blurs each way (together close to a Gaussian blur), wide enough to melt shapes into colour.
            for (int pass = 0; pass < 3; pass++) {
                blur(px, tmp, n, 5, true);
                blur(tmp, px, n, 5, false);
            }
            float light = 0;
            for (int c : px) {
                light += (0.2126f * ((c >> 16) & 0xFF) + 0.7152f * ((c >> 8) & 0xFF) + 0.0722f * (c & 0xFF)) / 255f;
            }
            light /= px.length;
            for (int i = 0; i < px.length; i++) px[i] |= 0xFF000000;   // opaque: it is the card's background
            return new FrostedDrawable(Bitmap.createBitmap(px, n, n, Bitmap.Config.ARGB_8888), light);
        } catch (Throwable t) {
            return null;
        }
    }

    /** One box blur pass of radius [r] across ([across]) or down an [n] x [n] picture, its edges held. */
    private static void blur(int[] in, int[] out, int n, int r, boolean across) {
        int d = 2 * r + 1;
        for (int line = 0; line < n; line++) {
            for (int i = 0; i < n; i++) {
                int red = 0, green = 0, blue = 0;
                for (int k = -r; k <= r; k++) {
                    int j = Math.max(0, Math.min(n - 1, i + k));
                    int c = across ? in[line * n + j] : in[j * n + line];
                    red += (c >> 16) & 0xFF;
                    green += (c >> 8) & 0xFF;
                    blue += c & 0xFF;
                }
                int c = 0xFF000000 | ((red / d) << 16) | ((green / d) << 8) | (blue / d);
                if (across) out[line * n + i] = c;
                else out[i * n + line] = c;
            }
        }
    }

    @Override
    public void draw(Canvas canvas) {
        Rect b = getBounds();
        if (b.isEmpty()) return;
        // Cropped to the card's shape, like a photo filling it (the middle of the picture).
        float fw = frost.getWidth(), fh = frost.getHeight();
        float scale = Math.max(b.width() / fw, b.height() / fh);
        float w = b.width() / scale, h = b.height() / scale;
        int l = Math.round((fw - w) / 2f), t = Math.round((fh - h) / 2f);
        src.set(l, t, Math.round(l + w), Math.round(t + h));
        canvas.drawBitmap(frost, src, b, paint);
    }

    @Override
    public void setAlpha(int alpha) {
        if (paint.getAlpha() == alpha) return;
        paint.setAlpha(alpha);
        invalidateSelf();
    }

    @Override
    public void setColorFilter(ColorFilter colorFilter) {
        // Keeps its own colours (its richer, darkened look).
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
