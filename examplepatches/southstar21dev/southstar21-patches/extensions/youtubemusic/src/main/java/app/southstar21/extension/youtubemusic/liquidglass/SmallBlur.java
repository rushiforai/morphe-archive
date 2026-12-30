package app.southstar21.extension.youtubemusic.liquidglass;

/** Blurs and compares small pictures, as ARGB pixels: cheap enough for a background thread. */
final class SmallBlur {
    /** Two looks at a video count as the same picture up to this much difference of 255. */
    private static final int SAME = 5;

    private SmallBlur() {
    }

    /** Two box blurs each way: as good as an even one at this size. The pixels become opaque. */
    static void blur(int[] pixels, int w, int h, int radius) {
        int[] line = new int[Math.max(w, h)];
        for (int pass = 0; pass < 2; pass++) {
            for (int y = 0; y < h; y++) line(pixels, y * w, 1, w, radius, line);
            for (int x = 0; x < w; x++) line(pixels, x, w, h, radius, line);
        }
    }

    private static void line(int[] pixels, int start, int step, int length, int radius, int[] line) {
        for (int i = 0; i < length; i++) line[i] = pixels[start + i * step];
        int r = 0, g = 0, b = 0, count = 2 * radius + 1;
        for (int i = -radius; i <= radius; i++) {
            int c = line[Math.max(0, Math.min(length - 1, i))];
            r += c >> 16 & 0xFF;
            g += c >> 8 & 0xFF;
            b += c & 0xFF;
        }
        for (int i = 0; i < length; i++) {
            pixels[start + i * step] = 0xFF000000 | (r + count / 2) / count << 16 | (g + count / 2) / count << 8
                    | (b + count / 2) / count;
            int in = line[Math.min(length - 1, i + radius + 1)], out = line[Math.max(0, i - radius)];
            r += (in >> 16 & 0xFF) - (out >> 16 & 0xFF);
            g += (in >> 8 & 0xFF) - (out >> 8 & 0xFF);
            b += (in & 0xFF) - (out & 0xFF);
        }
    }

    /** Whether two pictures of the same size look different: over all of it, or in one part. */
    static boolean differ(int[] a, int[] b) {
        int parts = 32, size = Math.max(1, a.length / parts);
        for (int from = 0; from < a.length; from += size) {
            int to = Math.min(a.length, from + size);
            long sum = 0;
            for (int i = from; i < to; i++) {
                sum += Math.abs((a[i] >> 16 & 0xFF) - (b[i] >> 16 & 0xFF))
                        + Math.abs((a[i] >> 8 & 0xFF) - (b[i] >> 8 & 0xFF)) + Math.abs((a[i] & 0xFF) - (b[i] & 0xFF));
            }
            if (sum > 3L * SAME * (to - from)) return true;
        }
        return false;
    }
}
