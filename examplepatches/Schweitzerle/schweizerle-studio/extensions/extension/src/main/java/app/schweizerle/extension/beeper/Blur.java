package app.schweizerle.extension.beeper;

import android.graphics.Bitmap;
import android.graphics.Color;

/** Softens small pictures. A large blur starts from fewer pixels, so its cost stays the same. */
final class Blur {
    static final int FULL_SIDE_PX = 720, SMALL_SIDE_PX = 48;
    private static final int RADIUS_PX = 4, PASSES = 3;

    private Blur() {
    }

    /** Side of the picture that gives this amount of blur once it is stretched over the screen. */
    static int side(float amount) {
        return Math.round(FULL_SIDE_PX / (1f + amount * (FULL_SIDE_PX / (float) SMALL_SIDE_PX - 1f)));
    }

    /** A square, blurred copy. */
    static Bitmap soften(Bitmap picture, float amount) {
        int crop = Math.min(picture.getWidth(), picture.getHeight());
        Bitmap square = Bitmap.createBitmap(picture, (picture.getWidth() - crop) / 2,
                (picture.getHeight() - crop) / 2, crop, crop);
        int side = side(amount);
        Bitmap soft = Bitmap.createScaledBitmap(square, side, side, true).copy(Bitmap.Config.ARGB_8888, true);
        box(soft, Math.round(RADIUS_PX * Math.min(1f, amount * 4f)));
        return soft;
    }

    /** The same for a sample that already has few pixels. */
    static void sample(Bitmap sample, float amount) {
        box(sample, Math.round(RADIUS_PX * amount));
    }

    static int[] pixels(Bitmap bitmap) {
        int[] pixels = new int[bitmap.getWidth() * bitmap.getHeight()];
        bitmap.getPixels(pixels, 0, bitmap.getWidth(), 0, 0, bitmap.getWidth(), bitmap.getHeight());
        return pixels;
    }

    /** Box blur, repeated, which approximates a Gaussian blur. Edges are clamped. */
    private static void box(Bitmap bitmap, int radius) {
        if (radius <= 0) return;
        int width = bitmap.getWidth(), height = bitmap.getHeight();
        int[] source = pixels(bitmap);
        int[] target = new int[source.length];
        for (int pass = 0; pass < PASSES; pass++) {
            lines(source, target, width, height, 1, width, radius);
            lines(target, source, height, width, width, 1, radius);
        }
        bitmap.setPixels(source, 0, width, 0, 0, width, height);
    }

    /** Blurs along lines of {@code length} pixels spaced {@code step} apart in the array. */
    private static void lines(int[] source, int[] target, int length, int lines, int step, int lineStep, int radius) {
        int window = 2 * radius + 1;
        for (int line = 0; line < lines; line++) {
            int start = line * lineStep;
            for (int i = 0; i < length; i++) {
                int red = 0, green = 0, blue = 0;
                for (int k = -radius; k <= radius; k++) {
                    int pixel = source[start + Math.max(0, Math.min(length - 1, i + k)) * step];
                    red += Color.red(pixel);
                    green += Color.green(pixel);
                    blue += Color.blue(pixel);
                }
                target[start + i * step] = Color.rgb(red / window, green / window, blue / window);
            }
        }
    }
}
