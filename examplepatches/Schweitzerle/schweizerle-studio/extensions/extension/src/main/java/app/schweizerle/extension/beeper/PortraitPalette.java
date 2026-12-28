package app.schweizerle.extension.beeper;

/** Small, fixed-cost palette extractor. Works on a downsampled grid of opaque sRGB pixels. */
final class PortraitPalette {
    private PortraitPalette() {}

    // Nearby colours vote together. A single vivid pixel cannot outvote a large coloured region.
    private static int distance(int a, int b) {
        int r = (a >> 16 & 255) - (b >> 16 & 255);
        int g = (a >> 8 & 255) - (b >> 8 & 255);
        int v = (a & 255) - (b & 255);
        return r*r + g*g + v*v;
    }

    static int[] extract(int[] pixels) {
        float[] weights = new float[pixels.length];
        int lead = 0;
        float high = 0;
        for (int i = 0; i < pixels.length; i++) {
            int p = pixels[i];
            if (p >>> 24 < 128) continue;
            int r = p >> 16 & 255, g = p >> 8 & 255, b = p & 255;
            int chroma = Math.max(r, Math.max(g,b)) - Math.min(r, Math.min(g,b));
            int support = 0;
            for (int other : pixels) {
                if (other >>> 24 >= 128 && distance(p,other) < 70*70) support++;
            }
            weights[i] = (14 + chroma) * (float)Math.sqrt(support);
            if (weights[i] > high) {
                high = weights[i];
                lead = p;
            }
        }
        if (high == 0) return null;
        int other = lead;
        high = 0;
        for (int i = 0; i < pixels.length; i++) {
            float score = weights[i]*Math.min(1f,distance(lead,pixels[i])/(165f*165f));
            if (score > high) {
                high = score;
                other = pixels[i];
            }
        }
        return new int[]{lead | 0xff000000, other | 0xff000000};
    }
}
