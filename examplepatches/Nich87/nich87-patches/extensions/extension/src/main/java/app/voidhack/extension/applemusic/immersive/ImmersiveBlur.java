package app.voidhack.extension.applemusic.immersive;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.os.Build;

final class ImmersiveBlur {
    private static final int SIZE = 40;
    private final byte[] coverLuma, atmosphereLuma;
    final Bitmap cover, atmosphere;
    final int tone;
    final float brightness;

    private ImmersiveBlur(Bitmap cover, Bitmap atmosphere, int tone, float brightness, byte[] coverLuma, byte[] atmosphereLuma) {
        this.coverLuma = coverLuma;
        this.atmosphereLuma = atmosphereLuma;
        this.cover = cover;
        this.atmosphere = atmosphere;
        this.tone = tone;
        this.brightness = brightness;
    }

    // All image reads, including the GPU readback and the owned display copy, run on the worker.
    static ImmersiveBlur prepare(Bitmap source, int displayLimit) {
        if (source.isRecycled() || Thread.currentThread().isInterrupted()) return null;
        float ratio = Math.min(1f, displayLimit / (float) Math.max(source.getWidth(), source.getHeight()));
        int width = Math.max(1, Math.round(source.getWidth() * ratio));
        int height = Math.max(1, Math.round(source.getHeight() * ratio));
        Bitmap readable = source;
        Bitmap cover;
        Paint filter = new Paint(Paint.FILTER_BITMAP_FLAG);
        try {
            // Software Canvas cannot draw a HARDWARE bitmap. Release the GPU readback
            // as soon as the independently owned display bitmap has been produced.
            if (Build.VERSION.SDK_INT >= 26 && source.getConfig() == Bitmap.Config.HARDWARE)
                readable = source.copy(Bitmap.Config.ARGB_8888, false);
            if (readable == null || Thread.currentThread().isInterrupted()) return null;
            cover = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            new Canvas(cover).drawBitmap(readable, null, new Rect(0, 0, width, height), filter);
        } finally {
            if (readable != null && readable != source) readable.recycle();
        }
        if (Thread.currentThread().isInterrupted()) return null;
        int size = SIZE;
        Bitmap atmosphere = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        new Canvas(atmosphere).drawBitmap(cover, null, new Rect(0, 0, size, size), filter);
        int[] pixels = new int[size * size], scratch = new int[size * size];
        atmosphere.getPixels(pixels, 0, size, 0, 0, size, size);
        byte[] coverLuma = new byte[pixels.length];
        byte[] atmosphereLuma = new byte[pixels.length];
        for (int i = 0; i < pixels.length; i++) coverLuma[i] = (byte) luma(pixels[i]);
        for (int pass = 0; pass < 3; pass++) {
            if (Thread.currentThread().isInterrupted()) return null;
            blurAndTranspose(pixels, scratch, size);
            blurAndTranspose(scratch, pixels, size);
        }
        int red = 0, green = 0, blue = 0;
        for (int i = 0; i < pixels.length; i++) {
            int r = Color.red(pixels[i]), g = Color.green(pixels[i]), b = Color.blue(pixels[i]);
            red += r; green += g; blue += b;
            float luma = .213f * r + .715f * g + .072f * b;
            pixels[i] = Color.rgb(saturate(r, luma), saturate(g, luma), saturate(b, luma));
            atmosphereLuma[i] = (byte) luma(pixels[i]);
        }
        atmosphere.setPixels(pixels, 0, size, 0, 0, size, size);
        cover.prepareToDraw();
        atmosphere.prepareToDraw();
        int n = pixels.length;
        int tone = Color.rgb(ImmersivePolicy.ambientChannel(red / (float) n),
                ImmersivePolicy.ambientChannel(green / (float) n), ImmersivePolicy.ambientChannel(blue / (float) n));
        float brightness = (.213f * red + .715f * green + .072f * blue) / (255f * n);
        return new ImmersiveBlur(cover, atmosphere, tone, brightness, coverLuma, atmosphereLuma);
    }

    private static int luma(int color) {
        return Math.round(.213f * Color.red(color) + .715f * Color.green(color) + .072f * Color.blue(color));
    }

    float regionBrightness(boolean ambient, float left, float top, float right, float bottom) {
        return ImmersivePolicy.regionMean(ambient ? atmosphereLuma : coverLuma, SIZE, left, top, right, bottom);
    }

    private static int saturate(int channel, float gray) {
        return Math.min(255, Math.max(0, Math.round(gray + 1.28f * (channel - gray))));
    }

    private static void blurAndTranspose(int[] in, int[] out, int size) {
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                int r = 0, g = 0, b = 0;
                for (int dx = -4; dx <= 4; dx++) {
                    int color = in[y * size + Math.max(0, Math.min(size - 1, x + dx))];
                    r += Color.red(color); g += Color.green(color); b += Color.blue(color);
                }
                out[x * size + y] = Color.rgb(r / 9, g / 9, b / 9);
            }
        }
    }
}
