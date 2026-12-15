package app.morphe.extension.tiktok.navigation;

import android.graphics.Bitmap;

/** Prepared once per native artwork change, never during a pill drag. */
public final class CreateTabArtwork {
    private CreateTabArtwork() { }
    public static Bitmap inverted(Bitmap source) {
        int width = source.getWidth(), height = source.getHeight();
        int[] pixels = new int[width * height];
        source.getPixels(pixels, 0, width, 0, 0, width, height);
        for (int i = 0; i < pixels.length; i++) {
            int c = pixels[i], r = c >> 16 & 255, g = c >> 8 & 255, b = c & 255;
            // Preserve TikTok's cyan/pink rails and transparent antialiased edges.
            int chroma = Math.max(r, Math.max(g, b)) - Math.min(r, Math.min(g, b));
            if (chroma <= 16) pixels[i] = c & 0xff000000 | (255-r) << 16 | (255-g) << 8 | 255-b;
        }
        return Bitmap.createBitmap(pixels, width, height, Bitmap.Config.ARGB_8888);
    }
}
