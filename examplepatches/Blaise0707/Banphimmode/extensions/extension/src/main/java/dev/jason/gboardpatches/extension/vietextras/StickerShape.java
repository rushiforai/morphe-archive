package dev.jason.gboardpatches.extension.vietextras;

import java.util.Arrays;

/** Rounded corners and white edges for stickers. Pure Java, so it can be tested off the device. */
final class StickerShape {
    /** From here on a pixel belongs to the sticker, and not to a shadow or a soft edge. */
    private static final int SOLID = 128;
    /** Radius of a corner, as a part of the shorter side. */
    private static final float ROUNDNESS = 0.14f;
    /** How much of a rectangle has to be there to count as one. */
    private static final float SOLID_SHARE = 0.98f;
    private static final int WHITE = 0xFFFFFFFF;

    private StickerShape() {
    }

    /** Adds a white edge. Pixels are not premultiplied, with {@code radius} free ones around. */
    static void outline(int[] pixels, int width, int height, float radius) {
        int reach = (int) Math.ceil(radius + 1);
        int far = reach + 1;
        // Distance to the nearest solid pixel, first within the column, then over the columns.
        int[] vertical = new int[width * height];
        for (int x = 0; x < width; x++) {
            int distance = far;
            for (int y = 0; y < height; y++) {
                distance = isSolid(pixels[y * width + x]) ? 0 : Math.min(far, distance + 1);
                vertical[y * width + x] = distance;
            }
            distance = far;
            for (int y = height - 1; y >= 0; y--) {
                distance = isSolid(pixels[y * width + x]) ? 0 : Math.min(far, distance + 1);
                int i = y * width + x;
                if (distance < vertical[i]) vertical[i] = distance;
            }
        }
        int limit = far * far;
        int[] row = new int[width];
        for (int y = 0; y < height; y++) {
            int start = y * width;
            Arrays.fill(row, limit);
            for (int x = 0; x < width; x++) {
                int v = vertical[start + x];
                if (v >= far) continue;
                int from = Math.max(0, x - reach);
                int to = Math.min(width - 1, x + reach);
                for (int i = from; i <= to; i++) {
                    int d = (i - x) * (i - x) + v * v;
                    if (d < row[i]) row[i] = d;
                }
            }
            for (int x = 0; x < width; x++) {
                if (row[x] >= limit) continue;
                float cover = radius + 0.5f - (float) Math.sqrt(row[x]);
                if (cover <= 0) continue;
                // Right beside the sticker is its own smooth edge, further out only a shadow or a
                // glow, which would make the white gray.
                pixels[start + x] = row[x] <= 2 ? over(pixels[start + x], 1f, WHITE, cover)
                        : over(WHITE, cover, pixels[start + x], 1f);
            }
        }
    }

    /**
     * Rounds the corners of a rectangle, such as a photo. Pictures that are cut out have no corners
     * to round and stay as they are. True if something changed.
     */
    static boolean round(int[] pixels, int width, int height) {
        int left = width;
        int top = height;
        int right = -1;
        int bottom = -1;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (pixels[y * width + x] >>> 24 <= 8) continue;
                if (x < left) left = x;
                if (x > right) right = x;
                if (y < top) top = y;
                bottom = y;
            }
        }
        // The outermost lines may be half transparent, so the rectangle is checked further in.
        int inset = Math.max(1, width / 256);
        float radius = ROUNDNESS * (Math.min(right - left, bottom - top) + 1);
        if (radius < 2 * inset + 1) return false;
        int corner = (int) Math.ceil(radius);
        int seen = 0;
        int solid = 0;
        for (int x = left + corner; x <= right - corner; x++) {
            seen += 2;
            if (isSolid(pixels[(top + inset) * width + x])) solid++;
            if (isSolid(pixels[(bottom - inset) * width + x])) solid++;
        }
        for (int y = top + corner; y <= bottom - corner; y++) {
            seen += 2;
            if (isSolid(pixels[y * width + left + inset])) solid++;
            if (isSolid(pixels[y * width + right - inset])) solid++;
        }
        for (int dy = 0; dy < corner; dy++) {
            for (int dx = 0; dx < corner; dx++) {
                if (fromArc(dx, dy, radius) > -inset - 1) continue;
                seen += 4;
                if (isSolid(pixels[(top + dy) * width + left + dx])) solid++;
                if (isSolid(pixels[(top + dy) * width + right - dx])) solid++;
                if (isSolid(pixels[(bottom - dy) * width + left + dx])) solid++;
                if (isSolid(pixels[(bottom - dy) * width + right - dx])) solid++;
            }
        }
        if (solid < seen * SOLID_SHARE) return false;
        for (int dy = 0; dy < corner; dy++) {
            for (int dx = 0; dx < corner; dx++) {
                float keep = 0.5f - fromArc(dx, dy, radius);
                if (keep >= 1) continue;
                keep = Math.max(0, keep);
                fade(pixels, (top + dy) * width + left + dx, keep);
                fade(pixels, (top + dy) * width + right - dx, keep);
                fade(pixels, (bottom - dy) * width + left + dx, keep);
                fade(pixels, (bottom - dy) * width + right - dx, keep);
            }
        }
        return true;
    }

    /** How far this pixel, counted from the corner, lies outside of the rounded one. */
    private static float fromArc(int dx, int dy, float radius) {
        float x = radius - dx - 0.5f;
        float y = radius - dy - 0.5f;
        return x <= 0 || y <= 0 ? -radius : (float) Math.hypot(x, y) - radius;
    }

    private static void fade(int[] pixels, int i, float keep) {
        pixels[i] = pixels[i] & 0xFFFFFF | Math.round((pixels[i] >>> 24) * keep) << 24;
    }

    private static boolean isSolid(int color) {
        return color >>> 24 >= SOLID;
    }

    /** One color in front of another, each covering only a part of the pixel. */
    private static int over(int front, float frontCover, int back, float backCover) {
        float a = (front >>> 24) / 255f * Math.min(1f, frontCover);
        float b = (back >>> 24) / 255f * Math.min(1f, backCover) * (1 - a);
        float alpha = a + b;
        if (alpha <= 0) return 0;
        int result = Math.round(alpha * 255);
        for (int shift = 16; shift >= 0; shift -= 8) {
            int channel = Math.round(((front >> shift & 255) * a + (back >> shift & 255) * b) / alpha);
            result = result << 8 | Math.min(255, channel);
        }
        return result;
    }
}
