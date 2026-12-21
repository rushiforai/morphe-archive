package cv.nguoiquanli.nqlpatches.extension.soundcloud.lyrics;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.RenderEffect;
import android.graphics.Shader;
import android.os.Build;
import android.view.View;
import android.widget.ImageView;

public final class LyricsBlurHelper {

    /** Applies or updates live blur for 0f..1f transition progress. */
    public static void applyArtworkBlur(View artworkView, ImageView fallbackOverlay, float progress) {
        float clamped = Math.max(0f, Math.min(1f, progress));
        if (Build.VERSION.SDK_INT >= 31 && artworkView != null) {
            if (clamped <= 0.01f) {
                Api31Blur.clear(artworkView);
            } else {
                float radius = 1f + clamped * 44f;
                Api31Blur.apply(artworkView, radius);
            }
            if (fallbackOverlay != null) fallbackOverlay.setVisibility(View.GONE);
            return;
        }

        // API < 31 fallback: blurred snapshot overlay with animated alpha
        if (fallbackOverlay == null || artworkView == null) return;
        if (clamped <= 0.01f) {
            fallbackOverlay.setAlpha(0f);
            fallbackOverlay.setVisibility(View.GONE);
            return;
        }
        if (fallbackOverlay.getDrawable() == null && artworkView.getWidth() > 0 && artworkView.getHeight() > 0) {
            Bitmap blurred = captureAndBlur(artworkView, 8, 6);
            if (blurred != null) {
                fallbackOverlay.setImageBitmap(blurred);
            }
        }
        if (fallbackOverlay.getDrawable() != null) {
            fallbackOverlay.setVisibility(View.VISIBLE);
            fallbackOverlay.setAlpha(clamped);
        }
    }

    public static void resetOverlay(View artworkView, ImageView fallbackOverlay) {
        if (Build.VERSION.SDK_INT >= 31 && artworkView != null) {
            Api31Blur.clear(artworkView);
        }
        if (fallbackOverlay != null) {
            fallbackOverlay.setAlpha(0f);
            fallbackOverlay.setVisibility(View.GONE);
            fallbackOverlay.setImageDrawable(null);
        }
    }

    private static Bitmap captureAndBlur(View view, int downscale, int radius) {
        try {
            int w = Math.max(1, view.getWidth() / downscale);
            int h = Math.max(1, view.getHeight() / downscale);
            Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            Canvas c = new Canvas(bmp);
            c.scale(1f / downscale, 1f / downscale);
            view.draw(c);
            fastBoxBlur(bmp, radius);
            fastBoxBlur(bmp, radius);
            return bmp;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void fastBoxBlur(Bitmap bmp, int radius) {
        int w = bmp.getWidth();
        int h = bmp.getHeight();
        int[] pix = new int[w * h];
        bmp.getPixels(pix, 0, w, 0, 0, w, h);
        int[] tmp = new int[w * h];
        int div = radius * 2 + 1;

        for (int y = 0; y < h; y++) {
            int row = y * w;
            int rSum = 0, gSum = 0, bSum = 0;
            for (int i = -radius; i <= radius; i++) {
                int p = pix[row + clamp(i, 0, w - 1)];
                rSum += (p >> 16) & 0xFF;
                gSum += (p >> 8) & 0xFF;
                bSum += p & 0xFF;
            }
            for (int x = 0; x < w; x++) {
                tmp[row + x] = 0xFF000000 | ((rSum / div) << 16) | ((gSum / div) << 8) | (bSum / div);
                int pAdd = pix[row + clamp(x + radius + 1, 0, w - 1)];
                int pRem = pix[row + clamp(x - radius, 0, w - 1)];
                rSum += ((pAdd >> 16) & 0xFF) - ((pRem >> 16) & 0xFF);
                gSum += ((pAdd >> 8) & 0xFF) - ((pRem >> 8) & 0xFF);
                bSum += (pAdd & 0xFF) - (pRem & 0xFF);
            }
        }

        for (int x = 0; x < w; x++) {
            int rSum = 0, gSum = 0, bSum = 0;
            for (int i = -radius; i <= radius; i++) {
                int p = tmp[clamp(i, 0, h - 1) * w + x];
                rSum += (p >> 16) & 0xFF;
                gSum += (p >> 8) & 0xFF;
                bSum += p & 0xFF;
            }
            for (int y = 0; y < h; y++) {
                pix[y * w + x] = 0xFF000000 | ((rSum / div) << 16) | ((gSum / div) << 8) | (bSum / div);
                int pAdd = tmp[clamp(y + radius + 1, 0, h - 1) * w + x];
                int pRem = tmp[clamp(y - radius, 0, h - 1) * w + x];
                rSum += ((pAdd >> 16) & 0xFF) - ((pRem >> 16) & 0xFF);
                gSum += ((pAdd >> 8) & 0xFF) - ((pRem >> 8) & 0xFF);
                bSum += (pAdd & 0xFF) - (pRem & 0xFF);
            }
        }
        bmp.setPixels(pix, 0, w, 0, 0, w, h);
    }

    private static int clamp(int v, int min, int max) {
        return v < min ? min : (v > max ? max : v);
    }

    private static final class Api31Blur {
        static void apply(View v, float radius) {
            v.setRenderEffect(RenderEffect.createBlurEffect(radius, radius, Shader.TileMode.CLAMP));
        }

        static void clear(View v) {
            v.setRenderEffect(null);
        }
    }

    private LyricsBlurHelper() {}
}
